package com.wanfengyyds.muxue.pages.fragment1.capture

class VideoLesson(
    masterSource: String,
    previewSource: String,
    source: String,
    private val readSegment: (String) -> ByteArray
) {
    data class Response(val type: String, val summary: String,
                        val data: ByteArray = summary.toByteArray())

    private val index = source.replace("\r\n", "\n")
    private val segments = index.lineSequence().filter { it.endsWith(".ts") }.toList()
    private val master = Response("application/vnd.apple.mpegurl", masterSource)
    private val full = Response("application/vnd.apple.mpegurl", index)
    private val preview = Response(full.type, previewSource.replace("\r\n", "\n"))
    private val remaining = segments.toMutableSet().apply {
        removeAll(preview.summary.lines().toSet())
    }
    @Volatile var member = false
    @Volatile var completed = false
        private set

    // Only count successful deliveries outside the preview during this lesson.
    fun delivered(path: String) {
        if (member || !path.startsWith("/hls/")) return
        if (remaining.remove(path.removePrefix("/hls/")) && remaining.isEmpty()) completed = true
    }

    @Volatile private var replay: Response? = null

    fun replayPath(body: String): String? {
        if (body != (if (member) index else preview.summary)) return null
        // Serve the captured bytes beside the original so relative segment URIs still resolve.
        replay = Response(full.type, body)
        return "/hls/replay.m3u8"
    }

    fun response(path: String): Response? {
        if (!path.startsWith("/hls/")) return null
        val name = path.removePrefix("/hls/")
        return when {
            path == DemoRoute.HLS_MASTER.path -> master
            path == DemoRoute.HLS.path -> if (member) full else preview
            path == "/hls/replay.m3u8" -> replay
            name in segments -> Response("video/mp2t", "MPEG-TS · $name", readSegment(name))
            else -> null
        }
    }
}
