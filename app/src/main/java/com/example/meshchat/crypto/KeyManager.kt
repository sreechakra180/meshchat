package com.example.meshchat


import java.security.GeneralSecurityException
import java.security.KeyFactory
import java.security.KeyPair
import java.security.PublicKey
import java.security.spec.PKCS8EncodedKeySpec

/** A place for keys. On a phone this is [AndroidSecretStore]; in tests it is a simple map. */
interface SecretStore {
    fun load(name: String): ByteArray?
    fun save(name: String, value: ByteArray)
}

/** Holds this phone's key pair and the public keys of known people. */
class KeyManager(private val store: SecretStore) {

    val identity: KeyPair = loadIdentity() ?: CryptoManager.newKeyPair().also {
        store.save("identity.private", it.private.encoded)
        store.save("identity.public", it.public.encoded)
    }

    /** Share this with other people, for example as a QR code. */
    val publicKey: ByteArray get() = identity.public.encoded.clone()

    val deviceId: String = CryptoManager.deviceIdFor(identity.public.encoded)

    /** Saves the key of another phone. Fails if the key does not belong to [peerId]. */
    fun savePeerKey(peerId: String, publicKey: ByteArray) {
        if (CryptoManager.deviceIdFor(publicKey) != peerId) throw GeneralSecurityException("The key does not belong to this device ID")
        CryptoManager.decodeKey(publicKey)
        store.save("peer.$peerId", publicKey.clone())
    }

    fun peerKey(peerId: String): PublicKey {
        val saved = store.load("peer.$peerId") ?: throw GeneralSecurityException("No key for this device ID yet")
        return CryptoManager.decodeKey(saved)
    }

    private fun loadIdentity(): KeyPair? {
        val private = store.load("identity.private") ?: return null
        val public = store.load("identity.public") ?: return null
        return KeyPair(CryptoManager.decodeKey(public), KeyFactory.getInstance("EC").generatePrivate(PKCS8EncodedKeySpec(private)))
    }
}
