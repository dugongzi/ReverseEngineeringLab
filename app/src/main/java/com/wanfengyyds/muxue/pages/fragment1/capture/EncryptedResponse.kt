package com.wanfengyyds.muxue.pages.fragment1.capture

import android.util.Base64
import org.json.JSONObject
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

/** The key belongs to one local server instance and never enters the HTTP response. */
internal class EncryptedResponse(
    private val key: SecretKey = KeyGenerator.getInstance("AES").apply { init(256) }.generateKey()
) {
    fun encrypt(plaintext: ByteArray): Pair<ByteArray, ByteArray> {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key)
        return cipher.iv to cipher.doFinal(plaintext)
    }

    fun demo() = seal("""{"ok":true,"source":"local","message":"hello"}""")

    fun membership(profile: CinemaProfile): String {
        val payload = JSONObject()
            .put("name", profile.name)
            .put("id", profile.id)
            .put("isvip", profile.isVip)
            .put("vip_end_time", profile.vipEndTime)
            .toString()
        val (iv, data) = encrypt(payload.toByteArray())
        require(iv.size == IV_BYTES)
        val encoded = Base64.encodeToString(iv + data, Base64.NO_WRAP)
        return JSONObject().put("data", encoded).toString()
    }

    fun readMembership(body: String): CinemaProfile {
        val packet = Base64.decode(JSONObject(body).getString("data"), Base64.NO_WRAP)
        require(packet.size > IV_BYTES + TAG_BITS / 8)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_BITS, packet, 0, IV_BYTES))
        val plaintext = cipher.doFinal(packet, IV_BYTES, packet.size - IV_BYTES)
        val profile = JSONObject(String(plaintext, Charsets.UTF_8))
        require(profile.getString("id") == CinemaProfile.ID)
        return CinemaProfile(profile.getString("name"), profile.getString("id"),
            profile.get("isvip") as Boolean, profile.optLong("vip_end_time", 0L))
    }

    private companion object {
        const val IV_BYTES = 12
        const val TAG_BITS = 128
    }

    private fun seal(payload: String): String {
        val (iv, encrypted) = encrypt(payload.toByteArray())
        val nonce = Base64.encodeToString(iv, Base64.NO_WRAP)
        val data = Base64.encodeToString(encrypted, Base64.NO_WRAP)
        return """{"alg":"AES-256-GCM","iv":"$nonce","ciphertext":"$data"}"""
    }
}
