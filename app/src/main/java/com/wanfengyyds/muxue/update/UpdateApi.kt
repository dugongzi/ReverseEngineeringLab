package com.wanfengyyds.muxue.update

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.wanfengyyds.muxue.BuildConfig
import java.net.URI
import javax.net.ssl.HttpsURLConnection

data class Release(val version: String, val notes: String, val url: String, val forced: Boolean) {
    val displayName: String
        get() = if (version.contains('.')) version else {
            val code = version.toInt()
            listOf(code / 100, code / 10 % 10, code % 10).joinToString(".")
        }

    fun hasDownloadUrl(): Boolean {
        val uri = runCatching { URI(url) }.getOrNull() ?: return false
        return uri.scheme in setOf("https", "http") && !uri.host.isNullOrBlank() && uri.userInfo == null
    }

    fun newerThan(code: Int, name: String): Boolean {
        if (version.all { it.isDigit() }) return version.toLong() > code
        val remote = version.split('.').map(String::toLong)
        val local = name.split('.').map(String::toLong)
        for (i in 0 until maxOf(remote.size, local.size)) {
            val a = remote.getOrNull(i) ?: 0L
            val b = local.getOrNull(i) ?: 0L
            if (a != b) return a > b
        }
        return false
    }
}

object UpdateApi {
    val configured get() = BuildConfig.API_URL.isNotBlank() &&
        BuildConfig.APP_ID.matches(Regex("[0-9]+"))

    private fun fetch(id: String): String {
        val base = URI(BuildConfig.API_URL)
        require(base.scheme == "https" && base.host != null && base.query == null && base.fragment == null)
        val url = URI("$base?id=$id&app=" + BuildConfig.APP_ID).toURL()
        val connection = url.openConnection() as HttpsURLConnection
        try {
            connection.connectTimeout = 15000
            connection.readTimeout = 15000
            connection.useCaches = false
            connection.instanceFollowRedirects = false
            connection.setRequestProperty("Accept", "application/json")
            require(connection.responseCode == 200)
            return connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private fun message(json: String): JsonObject {
        val root = JsonParser.parseString(json).asJsonObject
        require(root.get("code")?.asString == "200")
        return requireNotNull(root.getAsJsonObject("msg"))
    }

    private fun JsonObject.field(key: String) =
        get(key)?.takeIf { it.isJsonPrimitive }?.asString?.trim().orEmpty()

    fun notice(json: String = fetch("notice")) = message(json).field("app_gg")

    fun latest(json: String = fetch("ini")): Release {
        val msg = message(json)
        val version = msg.field("version")
        require(version.matches(Regex("[0-9]+(\\.[0-9]+)*")))
        if (!version.contains('.')) require(version.toInt() > 0)
        val url = msg.field("app_update_url")
        return Release(version, msg.field("app_update_show"), url,
            msg.field("app_update_must").lowercase() in setOf("y", "yes", "1", "true"))
    }
}
