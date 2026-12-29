package com.wanfengyyds.muxue.pages.fragment1.capture

import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.spec.GCMParameterSpec
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class EncryptedResponseTest {
    @Test fun repeatedPayloadsUseFreshIvsAndRoundTrip() {
        val key = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()
        val server = EncryptedResponse(key)
        val payload = "local response".toByteArray()
        val (iv, data) = server.encrypt(payload)
        val (nextIv, nextData) = server.encrypt(payload)
        assertFalse(iv.contentEquals(nextIv))
        assertFalse(data.contentEquals(nextData))
        val reader = Cipher.getInstance("AES/GCM/NoPadding")
        reader.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
        assertArrayEquals(payload, reader.doFinal(data))
    }
}
