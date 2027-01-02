package com.wanfengyyds.muxue.pages.fragment1.envguard

import android.content.Context
import android.content.pm.ApplicationInfo
import android.os.Debug
import java.io.File

/** Runtime environment probes. Each check is a separate method so it can be hooked individually. */
object EnvGuard {
    @JvmStatic
    fun isDebuggable(context: Context): Boolean =
        (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0

    @JvmStatic
    fun isDebuggerAttached(): Boolean = Debug.isDebuggerConnected() || Debug.waitingForDebugger()

    @JvmStatic
    fun tracerPid(): Int = runCatching {
        File("/proc/self/status").readLines()
            .firstOrNull { it.startsWith("TracerPid:") }
            ?.substringAfter(':')?.trim()?.toIntOrNull() ?: 0
    }.getOrDefault(0)

    @JvmStatic
    fun hasFrida(): Boolean {
        val markers = listOf("frida", "gum-js-loop", "gmain", "linjector", "gadget")
        val inMaps = runCatching {
            File("/proc/self/maps").bufferedReader().useLines { lines ->
                lines.any { line -> markers.any { marker -> line.contains(marker, ignoreCase = true) } }
            }
        }.getOrDefault(false)
        if (inMaps) return true
        val taskDir = File("/proc/self/task")
        val names = taskDir.listFiles() ?: return false
        return names.any { dir ->
            runCatching {
                File(dir, "comm").readText().trim().let { name ->
                    markers.any { marker -> name.equals(marker, ignoreCase = true) }
                }
            }.getOrDefault(false)
        }
    }

    @JvmStatic
    fun hasXposed(): Boolean {
        val fromClass = runCatching {
            Class.forName("de.robv.android.xposed.XposedBridge")
            true
        }.getOrDefault(false)
        if (fromClass) return true
        return Throwable().stackTrace.any { it.className.startsWith("de.robv.android.xposed.") }
    }

    /** All probes must pass for the environment to be considered clean. */
    @JvmStatic
    fun isClean(context: Context): Boolean =
        !isDebuggable(context) && !isDebuggerAttached() && tracerPid() == 0 && !hasFrida() && !hasXposed()
}
