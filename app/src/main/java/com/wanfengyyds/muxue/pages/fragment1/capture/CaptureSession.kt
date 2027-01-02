package com.wanfengyyds.muxue.pages.fragment1.capture

import android.os.Handler
import android.os.Looper
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import java.io.IOException
import kotlin.concurrent.thread

data class Exchange(
    val method: String, val route: String, val status: String,
    val responseHeaders: String, val body: String, val size: Int,
    val durationMs: Long, val time: Long = System.currentTimeMillis(),
    val requestHeaders: String = ""
) {
    val summary get() = status.take(3) + "  $method  $route"
}

data class CaptureState(
    val starting: Boolean = false,
    val address: String? = null,
    val failed: Boolean = false,
    val count: Int = 0,
    val records: List<Exchange> = emptyList(),
    val route: DemoRoute = DemoRoute.PLAIN,
    val sending: Boolean = false,
    val response: String? = null,
    val requestFailed: Boolean = false,
    val cinemaMember: CinemaProfile? = null
)

// All mutations happen on the main thread. Never retain an Activity or write traffic to disk.
object CaptureSession {
    private val main = Handler(Looper.getMainLooper())
    private val mutable = MutableLiveData(CaptureState())
    val state: LiveData<CaptureState> = mutable
    private var current: CaptureState
        get() = requireNotNull(mutable.value)
        set(value) { mutable.value = value }
    private var server: LocalHttpServer? = null

    private var initialized = false

    fun startOnce() {
        if (initialized) return
        initialized = true
        start()
    }

    fun endSession() {
        initialized = false
        stop()
    }

    fun start() {
        if (server != null) return
        val instance = LocalHttpServer()
        server = instance
        current = CaptureState(starting = true)
        fun publish(action: () -> Unit) {
            main.post { if (instance === server) action() }
        }
        instance.start(
            ready = { address -> publish {
                current = CaptureState(address = address)
            } },
            request = { record -> publish {
                current = current.copy(count = current.count + 1,
                    records = listOf(record) + current.records.take(99))
            } },
            failed = { publish {
                stop()
                current = CaptureState(failed = true)
            } }
        )
    }

    fun send(route: DemoRoute = DemoRoute.PLAIN) {
        val instance = server ?: return
        if (current.address == null || current.sending) return
        val cinema = route == DemoRoute.CINEMA
        current = current.copy(route = route, sending = true, response = null, requestFailed = false,
            cinemaMember = if (cinema) null else current.cinemaMember)
        thread(name = "local-demo-client") {
            val result = try { instance.requestDemo(route) } catch (_: IOException) { null }
            val member = if (cinema && result != null) {
                runCatching { instance.readMembership(result) }.getOrNull()
            } else null
            main.post {
                if (server === instance) current = current.copy(
                    sending = false, response = result, requestFailed = result == null || (cinema && member == null),
                    cinemaMember = if (cinema) member else current.cinemaMember)
            }
        }
    }

    fun attachVideo(lesson: VideoLesson) {
        server?.video = lesson
    }

    fun detachVideo(lesson: VideoLesson) {
        server?.let { if (it.video === lesson) it.video = null }
    }

    fun clear() {
        current = current.copy(count = 0, records = emptyList(), response = null, requestFailed = false)
    }

    fun stop() {
        val old = server
        server = null
        old?.close()
        current = CaptureState()
    }
}
