package com.example.meshchat


import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.GeneralSecurityException
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Keeps keys in the app's private settings, encrypted with an AES key that never leaves the Android Keystore.
 *
 * Use: `CryptoManager(KeyManager(AndroidSecretStore(applicationContext)))`
 *
 * Not tested on a phone yet.
 */
class AndroidSecretStore(context: Context) : SecretStore {

    private val settings = context.getSharedPreferences("meshchat_keys", Context.MODE_PRIVATE)

    override fun load(name: String): ByteArray? {
        val saved = settings.getString(name, null) ?: return null
        val bytes = Base64.decode(saved, Base64.NO_WRAP)
        if (bytes.size <= NONCE_SIZE) throw GeneralSecurityException("A saved key is damaged")
        val cipher = Cipher.getInstance(AES)
        cipher.init(Cipher.DECRYPT_MODE, storageKey(), GCMParameterSpec(128, bytes, 0, NONCE_SIZE))
        cipher.updateAAD(name.toByteArray())
        return cipher.doFinal(bytes, NONCE_SIZE, bytes.size - NONCE_SIZE)
    }

    override fun save(name: String, value: ByteArray) {
        val cipher = Cipher.getInstance(AES)
        cipher.init(Cipher.ENCRYPT_MODE, storageKey()) // the Keystore picks a new nonce every time
        cipher.updateAAD(name.toByteArray())
        val saved = Base64.encodeToString(cipher.iv + cipher.doFinal(value), Base64.NO_WRAP)
        if (!settings.edit().putString(name, saved).commit()) throw GeneralSecurityException("Could not save a key")
    }

    @Synchronized
    private fun storageKey(): SecretKey {
        val keystore = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        (keystore.getKey(ALIAS, null) as SecretKey?)?.let { return it }
        val use = KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE).run {
            init(
                KeyGenParameterSpec.Builder(ALIAS, use)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .build()
            )
            generateKey()
        }
    }

    private companion object {
        const val KEYSTORE = "AndroidKeyStore"
        const val ALIAS = "meshchat_storage"
        const val AES = "AES/GCM/NoPadding"
        const val NONCE_SIZE = 12
    }
}
