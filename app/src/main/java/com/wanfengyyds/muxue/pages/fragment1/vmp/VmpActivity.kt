package com.wanfengyyds.muxue.pages.fragment1.vmp

import android.os.Bundle
import android.widget.Toast
import com.wanfengyyds.muxue.R
import com.wanfengyyds.muxue.catalog.Challenge
import com.wanfengyyds.muxue.catalog.Training
import com.wanfengyyds.muxue.databinding.ActivityVmpBinding
import com.wanfengyyds.muxue.ui.NeoActivity

class VmpActivity : NeoActivity() {
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        val ui = ActivityVmpBinding.inflate(layoutInflater)
        setContentView(ui.root)
        ui.verify.setOnClickListener {
            val code = ui.codeInput.text.toString().trim()
            if (code.isEmpty()) {
                Toast.makeText(this, R.string.vmp_empty, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val passed = VmpVm.verify(code)
            ui.result.text = getString(if (passed) R.string.vmp_pass else R.string.vmp_fail)
            if (passed) {
                Training(this).setDone(Challenge.VMP, true)
                Toast.makeText(this, R.string.vmp_pass, Toast.LENGTH_SHORT).show()
            }
        }
    }
}
