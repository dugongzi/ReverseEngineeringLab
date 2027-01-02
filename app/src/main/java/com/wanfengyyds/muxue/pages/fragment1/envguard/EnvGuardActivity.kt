package com.wanfengyyds.muxue.pages.fragment1.envguard

import android.os.Bundle
import android.widget.Toast
import com.wanfengyyds.muxue.R
import com.wanfengyyds.muxue.catalog.Challenge
import com.wanfengyyds.muxue.catalog.Training
import com.wanfengyyds.muxue.databinding.ActivityEnvGuardBinding
import com.wanfengyyds.muxue.ui.NeoActivity

class EnvGuardActivity : NeoActivity() {
    private lateinit var ui: ActivityEnvGuardBinding

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        ui = ActivityEnvGuardBinding.inflate(layoutInflater)
        setContentView(ui.root)
        ui.recheck.setOnClickListener { refresh() }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        val checks = listOf(
            getString(R.string.env_check_debugger) to EnvGuard.isDebuggerAttached(),
            getString(R.string.env_check_tracer) to (EnvGuard.tracerPid() != 0),
            getString(R.string.env_check_frida) to EnvGuard.hasFrida(),
            getString(R.string.env_check_xposed) to EnvGuard.hasXposed(),
            getString(R.string.env_check_debuggable) to EnvGuard.isDebuggable(this)
        )
        val clean = EnvGuard.isClean(this)
        ui.checks.text = checks.joinToString("\n") { (name, hit) ->
            (if (hit) "✗ " else "✓ ") + name + "　" + getString(if (hit) R.string.env_hit else R.string.env_ok)
        }
        ui.status.text = getString(if (clean) R.string.env_clean else R.string.env_dirty)
        ui.status.setTextColor(getColor(if (clean) R.color.md_secondary else R.color.md_error))
        if (clean) {
            Training(this).setDone(Challenge.ENV_GUARD, true)
            ui.recheck.text = getString(R.string.env_unlocked)
        } else {
            ui.recheck.text = getString(R.string.env_recheck)
            Toast.makeText(this, R.string.env_locked, Toast.LENGTH_SHORT).show()
        }
    }
}
