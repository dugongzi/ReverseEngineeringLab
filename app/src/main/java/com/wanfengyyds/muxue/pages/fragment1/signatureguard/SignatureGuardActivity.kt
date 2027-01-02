package com.wanfengyyds.muxue.pages.fragment1.signatureguard

import android.os.Bundle
import android.widget.Toast
import com.wanfengyyds.muxue.BuildConfig
import com.wanfengyyds.muxue.R
import com.wanfengyyds.muxue.catalog.Challenge
import com.wanfengyyds.muxue.catalog.Training
import com.wanfengyyds.muxue.databinding.ActivitySignatureGuardBinding
import com.wanfengyyds.muxue.ui.NeoActivity

class SignatureGuardActivity : NeoActivity() {
    private lateinit var ui: ActivitySignatureGuardBinding

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        ui = ActivitySignatureGuardBinding.inflate(layoutInflater)
        setContentView(ui.root)
        ui.recheck.setOnClickListener { refresh() }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        val current = SignatureGuard.currentSha256(this)
        val expected = BuildConfig.SIGNATURE_SHA256
        val valid = SignatureGuard.isSignatureValid(this)
        ui.current.text = current.ifEmpty { getString(R.string.sign_unknown) }
        ui.expected.text = expected.ifEmpty { getString(R.string.sign_not_configured) }
        ui.status.text = getString(if (valid) R.string.sign_pass else R.string.sign_fail)
        ui.status.setTextColor(getColor(if (valid) R.color.md_secondary else R.color.md_error))
        if (valid) {
            Training(this).setDone(Challenge.SIGNATURE, true)
        } else {
            Toast.makeText(this, R.string.sign_locked, Toast.LENGTH_SHORT).show()
        }
    }
}
