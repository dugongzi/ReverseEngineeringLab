package com.wanfengyyds.muxue.pages.fragment1.capture


data class Exchange(
    val method: String, val route: String, val status: String,
    val responseHeaders: String, val body: String, val size: Int,
    val durationMs: Long, val time: Long = System.currentTimeMillis()
) {
    val summary get() = status.take(3) + "  $method  $route"
}
