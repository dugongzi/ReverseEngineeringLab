package com.wanfengyyds.muxue.pages.fragment1.capture

import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.TimeUnit
import org.junit.Assert.*
import org.junit.Test

class VideoLessonTest {
    @Test fun playbackOverLoopback() {
        val folder = File("src/main/assets/hls")
        val lesson = VideoLesson(folder.resolve("master.m3u8").readText(),
            folder.resolve("preview.m3u8").readText(), folder.resolve("full.m3u8").readText()) { folder.resolve(it).readBytes() }
        val ready = ArrayBlockingQueue<String>(1)
        val records = ArrayBlockingQueue<Exchange>(20)
        LocalHttpServer().use { server ->
            server.video = lesson
            server.start({ ready.offer(it) }, { records.offer(it) }, { ready.offer("failed") })
            val base = requireNotNull(ready.poll(5, TimeUnit.SECONDS))
            fun fetch(name: String, expected: Int): Exchange {
                val conn = URL("${base}hls/$name").openConnection() as HttpURLConnection
                conn.readTimeout = 3000
                conn.setRequestProperty("Accept", "*/*")
                conn.setRequestProperty("X-Demo-Private", "omit-this")
                try {
                    assertEquals(expected, conn.responseCode)
                    val bytes = (if (expected == 200) conn.inputStream else conn.errorStream).use { it.readBytes() }
                    val record = requireNotNull(records.poll(3, TimeUnit.SECONDS))
                    assertEquals(if (expected == 404) "other" else "/hls/$name", record.route)
                    assertEquals(bytes.size, record.size)
                    assertTrue(record.requestHeaders.contains("Accept: */*", ignoreCase = true))
                    assertFalse(record.requestHeaders.contains("omit-this"))
                    return record
                } finally {
                    conn.disconnect()
                }
            }
            val master = fetch(DemoRoute.HLS_MASTER.path.removePrefix("/hls/"), 200)
            assertTrue(master.body.contains("#EXT-X-STREAM-INF:"))
            assertFalse(master.body.contains("#EXTINF:"))
            assertNull(lesson.replayPath(master.body))
            val media = master.body.lines().single { it.endsWith(".m3u8") }
            val record = fetch(media, 200)
            assertEquals(DemoRoute.HLS.path, record.route)
            assertTrue(record.body.startsWith("#EXTM3U"))
            assertNull(lesson.response("/hls/replay.m3u8"))
            assertNull(lesson.replayPath("unrelated"))
            val path = requireNotNull(lesson.replayPath(record.body))
            val replay = fetch(path.substringAfterLast('/'), 200)
            assertEquals(record.body, replay.body)
            val segments = replay.body.lines().filter { it.endsWith(".ts") }
            assertEquals(listOf("part0.ts", "part1.ts"), segments)
            assertTrue(record.body.trimEnd().endsWith("#EXT-X-ENDLIST"))
            assertNull(lesson.replayPath(folder.resolve("full.m3u8").readText()))
            assertFalse(lesson.completed)
            segments.forEach { assertTrue(fetch(it, 200).body.startsWith("MPEG-TS")) }
            fetch("part2.ts", 200)
            assertFalse(lesson.completed)
            (3..11).forEach { fetch("part$it.ts", 200) }
            assertTrue(lesson.completed)
            server.video = null
            fetch("full.m3u8", 404)
        }
    }

    @Test fun memberPlaylistContainsAllSegmentsWithoutTrainingCredit() {
        val folder = File("src/main/assets/hls")
        val lesson = VideoLesson(folder.resolve("master.m3u8").readText(),
            folder.resolve("preview.m3u8").readText(), folder.resolve("full.m3u8").readText()) { folder.resolve(it).readBytes() }
        fun get(name: String) = requireNotNull(lesson.response("/hls/$name"))
        assertNull(lesson.response("/hls/../part1.ts"))
        lesson.member = true
        val files = get("full.m3u8").summary.lines().filter { it.endsWith(".ts") }
        assertEquals(12, files.size)
        files.forEach {
            assertEquals(0x47, get(it).data.first().toInt())
            lesson.delivered("/hls/$it")
        }
        assertFalse(lesson.completed)
    }
}
