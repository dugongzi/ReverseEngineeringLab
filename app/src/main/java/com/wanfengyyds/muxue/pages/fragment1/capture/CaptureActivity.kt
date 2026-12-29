package com.wanfengyyds.muxue.pages.fragment1.capture

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import java.io.IOException
import kotlin.concurrent.thread
import com.wanfengyyds.muxue.R
import com.wanfengyyds.muxue.databinding.ActivityCaptureBinding
import com.wanfengyyds.muxue.ui.NeoActivity

class CaptureActivity : NeoActivity() {
    private lateinit var ui: ActivityCaptureBinding
    private var server: LocalHttpServer? = null

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        ui = ActivityCaptureBinding.inflate(layoutInflater)
        setContentView(ui.root)
        ui.toggleServer.setOnClickListener {
            if (server == null) startLocal() else stopLocal()
        }
        ui.sendLocal.setOnClickListener {
            val current = server ?: return@setOnClickListener
            ui.sendLocal.isEnabled = false
            ui.localResponse.setText(R.string.capture_sending)
            thread(name = "local-demo-client") {
                val result = try {
                    current.requestDemo()
                } catch (_: IOException) {
                    getString(R.string.capture_request_failed)
                }
                runOnUiThread {
                    if (server === current) {
                        ui.localResponse.text = result
                        ui.sendLocal.isEnabled = true
                    }
                }
            }
        }
        ui.copy.setOnClickListener {
            getSystemService(ClipboardManager::class.java)?.setPrimaryClip(
                ClipData.newPlainText("HTTP", ui.serverAddress.text)
            )
            if (android.os.Build.VERSION.SDK_INT < 33) {
                Toast.makeText(this, R.string.capture_copied, Toast.LENGTH_SHORT).show()
            }
        }
        ui.browser.setOnClickListener {
            try {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(ui.serverAddress.text.toString())))
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(this, R.string.capture_no_browser, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun startLocal() {
        val current = LocalHttpServer()
        server = current
        ui.toggleServer.setText(R.string.capture_stop)
        ui.serverAddress.setText(R.string.capture_wait)
        val recent = java.util.ArrayDeque<String>()
        var count = 0
        fun update(action: () -> Unit) {
            runOnUiThread { if (server === current) action() }
        }
        current.start(
            ready = { address -> update {
                ui.serverAddress.text = address
                ui.serverTools.visibility = View.VISIBLE
                ui.requestCount.text = getString(R.string.capture_count, 0)
                ui.sendLocal.isEnabled = true
                ui.localResponse.text = ""
                ui.requestLog.text = ""
            } },
            request = { line -> update {
                recent.addFirst(line.summary)
                if (recent.size > 5) recent.removeLast()
                count++
                ui.requestCount.text = getString(R.string.capture_count, count)
                ui.requestLog.text = recent.joinToString("\n")
            } },
            failed = { update {
                stopLocal()
                ui.serverAddress.setText(R.string.capture_failed)
            } }
        )
    }

    private fun stopLocal() {
        val current = server
        server = null
        current?.close()
        ui.serverTools.visibility = View.GONE
        ui.toggleServer.setText(R.string.capture_start)
        ui.serverAddress.setText(R.string.capture_idle)
    }

    override fun onDestroy() {
        server?.close()
        server = null
        super.onDestroy()
    }
}
