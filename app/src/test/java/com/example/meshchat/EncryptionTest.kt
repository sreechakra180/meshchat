package com.example.meshchat

import org.junit.Assert.*
import org.junit.Test
import java.security.GeneralSecurityException

/** Runs on a normal computer: no phone and no emulator needed. */
class EncryptionTest {

    private class MemoryStore : SecretStore {
        val values = HashMap<String, ByteArray>()
        override fun load(name: String): ByteArray? = values[name]
        override fun save(name: String, value: ByteArray) { values[name] = value }
    }

    private class Phone(val store: MemoryStore = MemoryStore()) {
        val keys = KeyManager(store)
        val crypto = CryptoManager(keys)
        val id = crypto.getDeviceId()
        fun meets(other: Phone) = keys.savePeerKey(other.id, other.keys.publicKey)
        fun write(text: String, to: String) = MeshMessage(
            senderId = id, destinationId = to, payload = text.toByteArray(), timestamp = 1000L, ttl = 5, hops = 0
        )
    }

    private val alice = Phone()
    private val bob = Phone()
    private val eve = Phone()

    init {
        for (a in listOf(alice, bob, eve)) for (b in listOf(alice, bob, eve)) if (a !== b) a.meets(b)
    }

    private fun assertRejected(action: () -> Unit) {
        assertThrows(GeneralSecurityException::class.java) { action() }
    }

    @Test fun `only the receiver can read a message`() {
        for (text in listOf("Hello Bob", "", "नमस्ते 👋", "x".repeat(100_000))) {
            val sealed = alice.crypto.seal(alice.write(text, bob.id))
            assertEquals(text, String(bob.crypto.open(sealed).payload))
            assertRejected { eve.crypto.open(sealed) }
        }
    }

    @Test fun `a relay sees no text and equal messages look different`() {
        val message = alice.write("Meet at the north gate", bob.id)
        val first = alice.crypto.seal(message).payload
        val second = alice.crypto.seal(message).payload
        assertFalse(String(first, Charsets.ISO_8859_1).contains("north"))
        assertFalse(first.contentEquals(second))
    }

    @Test fun `any changed byte is noticed`() {
        val sealed = alice.crypto.seal(alice.write("Pay 10", bob.id))
        for (i in sealed.payload.indices) {
            val changed = sealed.payload.clone().also { it[i] = (it[i].toInt() xor 1).toByte() }
            assertRejected { bob.crypto.open(sealed.copy(payload = changed)) }
        }
    }

    @Test fun `short or empty packets are rejected`() {
        val sealed = alice.crypto.seal(alice.write("Hi", bob.id))
        for (size in 0 until sealed.payload.size) {
            assertRejected { bob.crypto.open(sealed.copy(payload = sealed.payload.copyOf(size))) }
        }
    }

    @Test fun `the message details are protected but relays can count hops`() {
        val sealed = alice.crypto.seal(alice.write("Hi", bob.id))
        assertEquals("Hi", String(bob.crypto.open(sealed.copy(ttl = 2, hops = 3)).payload))
        assertRejected { bob.crypto.open(sealed.copy(messageId = "another-id")) }
        assertRejected { bob.crypto.open(sealed.copy(timestamp = 2000L)) }
        assertRejected { bob.crypto.open(sealed.copy(type = MeshMessage.MessageType.CONTROL)) }
        assertRejected { bob.crypto.open(sealed.copy(fileMetadata = MeshMessage.FileMetadata("a.exe", 1, "exe", 1, 0))) }
    }

    @Test fun `the details of a file cannot be changed`() {
        val details = MeshMessage.FileMetadata("photo.jpg", 2000, "image/jpeg", 2, 0)
        val sealed = alice.crypto.seal(alice.write("part one", bob.id).copy(type = MeshMessage.MessageType.FILE, fileMetadata = details))
        assertEquals("part one", String(bob.crypto.open(sealed).payload))
        val changes = listOf(
            details.copy(fileName = "photo.exe"), details.copy(fileType = "text/html"), details.copy(fileSize = 1),
            details.copy(chunks = 1), details.copy(chunkIndex = 1), null
        )
        for (changed in changes) assertRejected { bob.crypto.open(sealed.copy(fileMetadata = changed)) }
    }

    @Test fun `nobody can write in the name of another person`() {
        val fake = eve.crypto.seal(eve.write("I am Alice", bob.id)).copy(senderId = alice.id)
        assertRejected { bob.crypto.open(fake) }
    }

    @Test fun `an attacker with a changed app cannot write as Alice`() {
        val store = MemoryStore() // shows Alice's public key, but only has Eve's private key
        store.save("identity.public", alice.keys.publicKey)
        store.save("identity.private", eve.keys.identity.private.encoded)
        val attacker = Phone(store).also { it.meets(bob) }
        assertEquals(alice.id, attacker.id)
        assertRejected { bob.crypto.open(attacker.crypto.seal(attacker.write("I am Alice", bob.id))) }
    }

    @Test fun `a phone cannot seal a message for another sender`() {
        assertRejected { eve.crypto.seal(alice.write("Hi", bob.id)) }
    }

    @Test fun `a key must belong to its device id`() {
        val phone = Phone()
        assertRejected { phone.keys.savePeerKey(alice.id, eve.keys.publicKey) }
        assertRejected { phone.keys.savePeerKey(alice.id, ByteArray(20)) }
        assertRejected { phone.crypto.seal(phone.write("Hi", alice.id)) } // no key yet
    }

    @Test fun `a key on another curve or off the curve is rejected`() {
        val other = java.security.KeyPairGenerator.getInstance("EC")
            .apply { initialize(java.security.spec.ECGenParameterSpec("secp384r1")) }.generateKeyPair().public.encoded
        assertRejected { alice.keys.savePeerKey(CryptoManager.deviceIdFor(other), other) }
        val off = bob.keys.publicKey.also { it[it.size - 1] = (it[it.size - 1].toInt() xor 1).toByte() }
        assertRejected { alice.keys.savePeerKey(CryptoManager.deviceIdFor(off), off) }
    }

    @Test fun `the identity and the known people survive a restart`() {
        val sealed = bob.crypto.seal(bob.write("Still there?", alice.id))
        val restarted = Phone(alice.store)
        assertEquals(alice.id, restarted.id)
        assertEquals("Still there?", String(restarted.crypto.open(sealed).payload))
    }

    @Test fun `both people see the same safety number`() {
        val number = alice.crypto.safetyNumber(bob.id)
        assertEquals(number, bob.crypto.safetyNumber(alice.id))
        assertNotEquals(number, alice.crypto.safetyNumber(eve.id))
        assertTrue(number, number.matches(Regex("(\\d{5} ){5}\\d{5}")))
    }

    @Test fun `the key derivation matches the official test case`() { // RFC 5869, case 1
        fun hex(s: String) = s.chunked(2).map { it.toInt(16).toByte() }.toByteArray()
        val key = CryptoManager.hkdf(hex("0b".repeat(22)), hex("000102030405060708090a0b0c"), hex("f0f1f2f3f4f5f6f7f8f9"))
        assertArrayEquals(hex("3cb25f25faacd57a90434f64d0362f2a2d2d0a90cf1a5a4c5db02d56ecc4c5bf"), key)
    }
}
