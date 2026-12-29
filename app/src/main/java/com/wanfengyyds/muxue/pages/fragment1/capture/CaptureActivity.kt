package com.wanfengyyds.muxue.pages.fragment1.capture

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import com.wanfengyyds.muxue.R
import com.wanfengyyds.muxue.databinding.ActivityCaptureBinding
import com.wanfengyyds.muxue.ui.NeoActivity

class CaptureActivity : NeoActivity() {
    private lateinit var ui: ActivityCaptureBinding


    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        ui = ActivityCaptureBinding.inflate(layoutInflater)
        setContentView(ui.root)
        CaptureOverlay(this)
        CaptureSession.state.observe(this) { state ->
            val running = state.starting || state.address != null
            ui.toggleServer.setText(if (running) R.string.capture_stop else R.string.capture_start)
            ui.serverAddress.text = when {
                state.starting -> getString(R.string.capture_wait)
                state.failed -> getString(R.string.capture_failed)
                else -> state.address ?: getString(R.string.capture_idle)
            }
            ui.serverTools.visibility = if (state.address == null) View.GONE else View.VISIBLE
            ui.sendLocal.isEnabled = !state.sending
            ui.localResponse.text = when {
                state.route != DemoRoute.PLAIN -> ""
                state.sending -> getString(R.string.capture_sending)
                state.requestFailed -> getString(R.string.capture_request_failed)
                else -> state.response.orEmpty()
            }
            ui.requestCount.text = getString(R.string.capture_count, state.count)
            ui.requestLog.text = state.records.take(5).joinToString("\n") { it.summary }
        }
        ui.toggleServer.setOnClickListener {
            val state = CaptureSession.state.value ?: return@setOnClickListener
            if (state.starting || state.address != null) CaptureSession.stop() else CaptureSession.start()
        }
        ui.sendLocal.setOnClickListener { CaptureSession.send() }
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
}
