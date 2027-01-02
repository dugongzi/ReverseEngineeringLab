package com.wanfengyyds.muxue.pages.fragment1.capture

import java.security.GeneralSecurityException
import java.io.Closeable
import java.io.IOException
import java.net.BindException
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import kotlin.concurrent.thread

enum class DemoRoute(val path: String) {
    HLS_MASTER("/hls/master.m3u8"), HLS("/hls/full.m3u8"), PLAIN("/api/demo"), AES("/api/aes"), CINEMA("/api/cinema/member")
}

class LocalHttpServer : Closeable {
    @Volatile var video: VideoLesson? = null
    private val account = CinemaProfile(CinemaProfile.NAME, CinemaProfile.ID, false, 0L)

    fun readMembership(response: String): CinemaProfile {
        require(response.substringBefore('\n') == "HTTP/1.1 200 OK")
        return encryptedResponse.readMembership(response.substringAfter('\n'))
    }

    private val encryptedResponse by lazy { EncryptedResponse() }
    @Volatile private var stopped = false
    @Volatile private var listener: ServerSocket? = null
    @Volatile private var client: Socket? = null

    fun start(ready: (String) -> Unit, request: (Exchange) -> Unit, failed: () -> Unit) {
        thread(name = "local-http") {
            try {
                val server = try { bind(18080) } catch (_: BindException) { bind(0) }
                server.use {
                    listener = server
                    if (stopped) return@thread
                    ready("http://127.0.0.1:" + server.localPort + "/")
                    while (!stopped) {
                        val socket = server.accept()
                        try {
                            socket.use {
                                client = socket
                                if (!stopped) respond(socket, request)
                            }
                        } catch (_: IOException) {
                            // Ignore idle or disconnected browser sockets.
                        } finally {
                            client = null
                        }
                    }
                }
            } catch (_: IOException) {
                if (!stopped) failed()
            }
        }
    }

    // Only connect to this instance's loopback listener, never to a user-supplied URL.
    fun requestDemo(route: DemoRoute): String {
        val local = listener ?: throw IOException("Server not ready")
        if (stopped || local.isClosed) throw IOException("Server stopped")
        return Socket().use { socket ->
            socket.connect(InetSocketAddress(local.inetAddress, local.localPort), 2000)
            socket.soTimeout = 5000
            val host = "127.0.0.1:" + local.localPort
            val request = "GET ${route.path} HTTP/1.1\r\nHost: $host\r\nConnection: close\r\n\r\n"
            socket.getOutputStream().write(request.toByteArray())
            val reader = socket.getInputStream().bufferedReader()
            val status = reader.readLine() ?: throw IOException("No response")
            while (true) {
                val line = reader.readLine() ?: throw IOException("Incomplete response")
                if (line.isEmpty()) break
            }
            val body = reader.readLine() ?: throw IOException("Empty response")
            "$status\n$body"
        }
    }

    private fun bind(port: Int): ServerSocket {
        val server = ServerSocket()
        try {
            server.bind(InetSocketAddress("127.0.0.1", port), 8)
            return server
        } catch (error: IOException) {
            server.close()
            throw error
        }
    }

    private fun respond(socket: Socket, report: (Exchange) -> Unit) {
        socket.soTimeout = 2000
        val input = socket.getInputStream().buffered()
        val header = StringBuilder()
        val deadline = System.nanoTime() + 2_000_000_000L
        while (!header.endsWith("\r\n\r\n")) {
            if (header.length >= 8192 || System.nanoTime() > deadline) return
            val byte = input.read()
            if (byte < 0) return
            header.append(byte.toChar())
        }
        val started = System.nanoTime()
        val parts = header.toString().substringBefore("\r\n").split(' ')
        if (parts.size != 3) return
        val method = if (parts[0] == "GET") "GET" else "OTHER"
        val path = parts[1].substringBefore('?')
        val lesson = video
        val media = if (method == "GET") lesson?.response(path) else null
        val (status, body) = when {
            media != null -> "200 OK" to media.summary
            method != "GET" -> "405 Method Not Allowed" to """{"error":"GET only"}"""
            path == "/" -> "200 OK" to """<!doctype html><meta charset="utf-8">
                <meta name="viewport" content="width=device-width, initial-scale=1">
                <link rel="icon" href="data:,"><title>本地 HTTP 测试</title>
                <body style="padding:24px;background:#edfffa;color:#302939;font:18px/2 sans-serif">
                <h2>本地服务已连接</h2><p>以下请求只返回模拟数据。</p>
                <a href="/api/demo">查看 JSON 示例</a><br><a href="/missing">测试 404 响应</a></body>"""
            path == DemoRoute.AES.path || path == DemoRoute.CINEMA.path -> try {
                val payload = if (path == DemoRoute.CINEMA.path) encryptedResponse.membership(account)
                    else encryptedResponse.demo()
                "200 OK" to payload
            } catch (_: GeneralSecurityException) {
                "500 Internal Server Error" to """{"error":"encryption unavailable"}"""
            }
            path == DemoRoute.PLAIN.path -> "200 OK" to """{"ok":true,"source":"local","message":"hello"}"""
            else -> "404 Not Found" to """{"error":"not found"}"""
        }
        val type = when {
            media != null -> media.type
            path == "/" && method == "GET" -> "text/html"
            else -> "application/json"
        }
        val bytes = media?.data ?: body.toByteArray()
        val size = bytes.size
        val allow = if (method == "GET") "" else "Allow: GET\r\n"
        val headers = "HTTP/1.1 $status\r\nContent-Type: ${if (media == null) "$type; charset=utf-8" else type}\r\n" +
            "Content-Length: $size\r\n" + allow + "Cache-Control: no-store\r\nConnection: close\r\n\r\n"
        socket.getOutputStream().apply {
            write(headers.toByteArray())
            write(bytes)
            flush()
        }
        if (media != null) lesson?.delivered(path)
        val route = if (media != null || path in listOf("/", DemoRoute.PLAIN.path, DemoRoute.AES.path, DemoRoute.CINEMA.path, "/missing")) path else "other"
        // Store only negotiation headers. Never retain query strings, cookies or credentials.
        val requestHeaders = header.lineSequence().drop(1).takeWhile { it.isNotBlank() }
            .filter { it.substringBefore(':').lowercase() in setOf(
                "accept", "accept-encoding", "range", "connection", "content-length", "content-type"
            ) }.joinToString("\n")
        report(Exchange(method, route, status, headers.trimEnd(), body, size,
            (System.nanoTime() - started) / 1_000_000, requestHeaders = requestHeaders))
    }

    override fun close() {
        stopped = true
        runCatching { listener?.close() }
        runCatching { client?.close() }
    }
}
