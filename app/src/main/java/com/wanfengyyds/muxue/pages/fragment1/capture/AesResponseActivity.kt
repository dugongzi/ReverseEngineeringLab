package com.wanfengyyds.muxue.pages.fragment1.capture

import android.os.Bundle
import androidx.core.view.isVisible
import com.wanfengyyds.muxue.R
import com.wanfengyyds.muxue.databinding.ActivityAesResponseBinding
import com.wanfengyyds.muxue.ui.NeoActivity

class AesResponseActivity : NeoActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val ui = ActivityAesResponseBinding.inflate(layoutInflater)
        setContentView(ui.root)
        val route = DemoRoute.AES
        ui.request.setOnClickListener { CaptureSession.send(route) }
        CaptureSession.state.observe(this) { state ->
            ui.endpoint.text = when {
                state.starting -> getString(R.string.capture_wait)
                state.address == null -> getString(R.string.aes_requires_service)
                else -> "GET " + state.address.trimEnd('/') + route.path
            }
            ui.request.isVisible = state.address != null
            ui.request.isEnabled = !state.sending
            ui.result.text = when {
                state.route != route -> getString(R.string.aes_response_empty)
                state.sending -> getString(R.string.capture_sending)
                state.requestFailed -> getString(R.string.capture_request_failed)
                else -> state.response ?: getString(R.string.aes_response_empty)
            }
        }
    }
}
