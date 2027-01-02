package com.wanfengyyds.muxue.pages.fragment1.signatureguard

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.wanfengyyds.muxue.BuildConfig

/** Compares the installed APK's signing certificate with the fingerprint baked in at build time. */
object SignatureGuard {
    @JvmStatic
    fun currentSha256(context: Context): String {
        return try {
            val pm = context.packageManager
            val cert = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val info = pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNING_CERTIFICATES)
                info.signingInfo?.apkContentsSigners?.firstOrNull()
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(context.packageName, PackageManager.GET_SIGNATURES).signatures?.firstOrNull()
            } ?: return ""
            val md = java.security.MessageDigest.getInstance("SHA-256")
            md.digest(cert.toByteArray()).joinToString(":") { "%02X".format(it) }
        } catch (e: Exception) {
            ""
        }
    }

    @JvmStatic
    fun isSignatureValid(context: Context): Boolean {
        val expected = BuildConfig.SIGNATURE_SHA256
        if (expected.isEmpty()) return true
        return currentSha256(context).equals(expected, ignoreCase = true)
    }
}
