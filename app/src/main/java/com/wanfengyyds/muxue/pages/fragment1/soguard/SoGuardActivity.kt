package com.wanfengyyds.muxue.pages.fragment1.soguard

import android.os.Bundle
import android.widget.Toast
import com.wanfengyyds.muxue.R
import com.wanfengyyds.muxue.catalog.Challenge
import com.wanfengyyds.muxue.catalog.Training
import com.wanfengyyds.muxue.databinding.ActivitySoGuardBinding
import com.wanfengyyds.muxue.ui.NeoActivity

class SoGuardActivity : NeoActivity() {
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        val ui = ActivitySoGuardBinding.inflate(layoutInflater)
        setContentView(ui.root)
        ui.verify.setOnClickListener {
            val code = ui.codeInput.text.toString().trim()
            if (code.isEmpty()) {
                Toast.makeText(this, R.string.so_guard_empty, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val passed = try {
                NativeGuard.verify(code)
            } catch (e: UnsatisfiedLinkError) {
                ui.result.text = getString(R.string.so_guard_no_lib)
                return@setOnClickListener
            }
            ui.result.text = getString(if (passed) R.string.so_guard_pass else R.string.so_guard_fail)
            if (passed) {
                Training(this).setDone(Challenge.SO_GUARD, true)
                Toast.makeText(this, R.string.so_guard_pass, Toast.LENGTH_SHORT).show()
            }
        }
    }
}
