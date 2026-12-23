package com.example.meshchat


import java.io.ByteArrayOutputStream
import java.io.DataOutputStream
import java.security.AlgorithmParameters
import java.security.GeneralSecurityException
import java.security.KeyFactory
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.MessageDigest
import java.security.PrivateKey
import java.security.PublicKey
import java.security.SecureRandom
import java.security.interfaces.ECPublicKey
import java.security.spec.ECFieldFp
import java.security.spec.ECGenParameterSpec
import java.security.spec.ECParameterSpec
import java.security.spec.X509EncodedKeySpec
import javax.crypto.Cipher
import javax.crypto.KeyAgreement
import javax.crypto.Mac
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * End-to-end encryption for messages between two phones.
 *
 * Every message gets its own AES-256-GCM key. The key comes from two P-256 key agreements:
 *  - a new one-time key with the receiver's key: only the receiver can read the message
 *  - the sender's key with the receiver's key: the receiver knows who wrote it
 *
 * Relays can change only [MeshMessage.ttl], [MeshMessage.hops] and [MeshMessage.status].
 * Every other change makes [open] fail with a [GeneralSecurityException].
 *
 * Limits: if someone steals the receiver's private key, they can read old messages too.
 * Relays still see who writes to whom, when, and how long the message is.
 * [open] accepts the same packet twice. The caller must ignore a messageId that it already has.
 */
class CryptoManager(private val keys: KeyManager) {

    private val random = SecureRandom()

    fun getDeviceId(): String = keys.deviceId

    /** Returns a copy of [message] with an encrypted payload. */
    fun seal(message: MeshMessage): MeshMessage {
        if (message.senderId != keys.deviceId) throw GeneralSecurityException("Only the sender can seal a message")
        val receiver = keys.peerKey(message.destinationId)
        val oneTime = newKeyPair()
        val oneTimeKey = oneTime.public.encoded
        val nonce = ByteArray(NONCE_SIZE).also(random::nextBytes)
        val key = messageKey(
            agree(oneTime.private, receiver), agree(keys.identity.private, receiver),
            oneTimeKey, keys.publicKey, receiver.encoded
        )
        val text = aes(Cipher.ENCRYPT_MODE, key, nonce, message.header()).doFinal(message.payload)
        return message.copy(payload = byteArrayOf(VERSION) + oneTimeKey + nonce + text)
    }

    /** Checks the sender and returns a copy of [message] with the original payload. */
    fun open(message: MeshMessage): MeshMessage {
        if (message.destinationId != keys.deviceId) throw GeneralSecurityException("This message is for another device")
        val packet = message.payload
        if (packet.size < 1 + KEY_SIZE + NONCE_SIZE + TAG_BITS / 8) throw GeneralSecurityException("The packet is too short")
        if (packet[0] != VERSION) throw GeneralSecurityException("Unknown packet version")
        val nonceStart = 1 + KEY_SIZE
        val textStart = nonceStart + NONCE_SIZE
        val oneTimeKey = packet.copyOfRange(1, nonceStart)
        val sender = keys.peerKey(message.senderId)
        val key = messageKey(
            agree(keys.identity.private, decodeKey(oneTimeKey)), agree(keys.identity.private, sender),
            oneTimeKey, sender.encoded, keys.publicKey
        )
        val cipher = aes(Cipher.DECRYPT_MODE, key, packet.copyOfRange(nonceStart, textStart), message.header())
        return message.copy(payload = cipher.doFinal(packet, textStart, packet.size - textStart))
    }

    /** Both people compare this number, for example by reading it aloud. The same number means: no one is in between. */
    fun safetyNumber(peerId: String): String {
        val both = listOf(keys.publicKey, keys.peerKey(peerId).encoded).sortedBy { hex(it) }
        val hash = sha256("MeshChat safety number".toByteArray(), both[0], both[1])
        return (0 until 6).joinToString(" ") { group ->
            val value = (0 until 5).fold(0L) { sum, i -> (sum shl 8) or (hash[group * 5 + i].toLong() and 0xff) }
            (value % 100_000).toString().padStart(5, '0')
        }
    }

    /** The parts of a message that relays may read but not change. Each part has its length in front. */
    private fun MeshMessage.header(): ByteArray {
        val bytes = ByteArrayOutputStream()
        val out = DataOutputStream(bytes)
        fun put(text: String) = text.toByteArray().let { out.writeInt(it.size); out.write(it) }
        out.writeByte(VERSION.toInt())
        put(messageId); put(senderId); put(destinationId); put(type.name)
        out.writeLong(timestamp)
        out.writeBoolean(fileMetadata != null)
        fileMetadata?.let {
            put(it.fileName); put(it.fileType)
            out.writeLong(it.fileSize); out.writeInt(it.chunks); out.writeInt(it.chunkIndex)
        }
        return bytes.toByteArray()
    }

    private fun messageKey(first: ByteArray, second: ByteArray, oneTimeKey: ByteArray, sender: ByteArray, receiver: ByteArray) =
        hkdf(first + second, ByteArray(32), "MeshChat message v1".toByteArray() + oneTimeKey + sender + receiver)

    private fun aes(mode: Int, key: ByteArray, nonce: ByteArray, header: ByteArray): Cipher =
        Cipher.getInstance("AES/GCM/NoPadding").apply {
            init(mode, SecretKeySpec(key, "AES"), GCMParameterSpec(TAG_BITS, nonce))
            updateAAD(header)
        }

    companion object {
        private const val VERSION: Byte = 1
        private const val KEY_SIZE = 91 // an encoded P-256 public key
        private const val NONCE_SIZE = 12
        private const val TAG_BITS = 128

        private val curve: ECParameterSpec by lazy {
            AlgorithmParameters.getInstance("EC").run {
                init(ECGenParameterSpec("secp256r1"))
                getParameterSpec(ECParameterSpec::class.java)
            }
        }

        fun newKeyPair(): KeyPair =
            KeyPairGenerator.getInstance("EC").apply { initialize(ECGenParameterSpec("secp256r1")) }.generateKeyPair()

        /** A device ID is a fingerprint of its public key, so nobody can use the ID with another key. */
        fun deviceIdFor(publicKey: ByteArray): String = hex(sha256(publicKey).copyOf(16))

        /** Reads a public key and checks that it is a real point on P-256. */
        fun decodeKey(encoded: ByteArray): PublicKey {
            val key = KeyFactory.getInstance("EC").generatePublic(X509EncodedKeySpec(encoded)) as ECPublicKey
            val prime = (curve.curve.field as ECFieldFp).p
            val x = key.w.affineX
            val y = key.w.affineY
            val valid = key.params.curve == curve.curve && key.params.generator == curve.generator &&
                x != null && y != null && x.signum() >= 0 && y.signum() >= 0 && x < prime && y < prime &&
                y.multiply(y).subtract(x.pow(3)).subtract(curve.curve.a.multiply(x)).subtract(curve.curve.b).mod(prime).signum() == 0
            if (!valid || !key.encoded.contentEquals(encoded)) throw GeneralSecurityException("Invalid public key")
            return key
        }

        private fun agree(own: PrivateKey, other: PublicKey): ByteArray =
            KeyAgreement.getInstance("ECDH").run { init(own); doPhase(other, true); generateSecret() }

        /** HKDF-SHA256 (RFC 5869) with 32 bytes of output. */
        internal fun hkdf(secret: ByteArray, salt: ByteArray, info: ByteArray): ByteArray {
            fun hmac(key: ByteArray, data: ByteArray) =
                Mac.getInstance("HmacSHA256").run { init(SecretKeySpec(key, "HmacSHA256")); doFinal(data) }
            return hmac(hmac(salt, secret), info + 1.toByte())
        }

        private fun sha256(vararg parts: ByteArray): ByteArray =
            MessageDigest.getInstance("SHA-256").run { parts.forEach(::update); digest() }

        private fun hex(bytes: ByteArray) = bytes.joinToString("") { "%02x".format(it) }
    }
}
