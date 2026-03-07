package com.example.meshchat


import java.security.KeyPairGenerator
import java.util.*

class CryptoManager {

    private val deviceId = UUID.randomUUID().toString()

    fun getDeviceId(): String = deviceId

    // Stub encryption/decryption
    fun encrypt(data: ByteArray): ByteArray = data
    fun decrypt(data: ByteArray): ByteArray = data
}
