package com.wanfengyyds.muxue.update

import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.view.Window
import com.wanfengyyds.muxue.ui.sizePrompt
import android.view.View
import com.wanfengyyds.muxue.R
import com.wanfengyyds.muxue.databinding.DialogNoticeBinding
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModelProvider
import com.wanfengyyds.muxue.BuildConfig
import com.wanfengyyds.muxue.databinding.DialogReleaseBinding

class UpdatePrompt(private val host: FragmentActivity) : DefaultLifecycleObserver {
    private val model = ViewModelProvider(host)[UpdateModel::class.java]
    private var dialog: Dialog? = null
    private var displayed: UpdateState? = null

    companion object {
        private const val COMMUNITY_URL = "https://www.yuque.com/ababa-haoqq/hake3e/ts43ti2b0a0n52cw?singleDoc"
        private const val TOOLKIT_URL = "https://www.yuque.com/ababa-haoqq/hake3e/ts43ti2b0a0n52cw?singleDoc#"

        @JvmStatic fun check(host: FragmentActivity) {
            if (UpdateApi.configured) Toast.makeText(host, "正在检查更新…", Toast.LENGTH_SHORT).show()
            ViewModelProvider(host)[UpdateModel::class.java].check()
        }
    }

    init {
        host.lifecycle.addObserver(this)
        model.state.observe(host) { render(it) }
        model.startup()
    }

    override fun onResume(owner: LifecycleOwner) {
        model.state.value?.let { render(it) }
    }

    override fun onDestroy(owner: LifecycleOwner) {
        dialog?.dismiss()
        dialog = null
    }

    private fun render(state: UpdateState) {
        if (!host.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED) ||
            host.isFinishing || displayed === state) return
        displayed = state
        dialog?.dismiss()
        dialog = null
        when (state) {
            is UpdateState.Feedback -> if (model.consumeFeedback()) {
                Toast.makeText(host, state.text, Toast.LENGTH_SHORT).show()
            }
            is UpdateState.Notice -> showNotice(state.text)
            is UpdateState.Available -> showRelease(state)
            else -> Unit
        }
    }

    private fun showNotice(text: String) {
        val ui = DialogNoticeBinding.inflate(host.layoutInflater)
        ui.message.text = text
        val popup = present(ui.root, cancelable = false)
        ui.acknowledge.setOnClickListener {
            popup.dismiss()
            dialog = null
            model.acknowledgeNotice()
        }
        ui.community.setOnClickListener { openLink(COMMUNITY_URL) }
        ui.toolkit.setOnClickListener { openLink(TOOLKIT_URL) }
    }

    private fun showRelease(state: UpdateState.Available) {
        val release = state.release
        val ui = DialogReleaseBinding.inflate(host.layoutInflater)
        ui.heading.setText(if (release.forced) R.string.release_required else R.string.release_title)
        ui.current.text = BuildConfig.VERSION_NAME
        ui.latest.text = release.displayName
        ui.message.text = release.notes.ifBlank { host.getString(R.string.release_empty) }
        ui.requiredHint.isVisible = release.forced
        val canDownload = release.hasDownloadUrl()
        val popup = present(ui.root, cancelable = !release.forced)
        if (release.forced) {
            ui.later.setText(R.string.release_exit)
            ui.later.setOnClickListener { host.finishAffinity() }
            if (!canDownload) {
                ui.requiredHint.setText(if (state.retryFailed) R.string.release_retry_failed else R.string.release_missing_url)
                ui.confirm.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, 0, 0)
                ui.confirm.setText(if (state.refreshing) R.string.release_checking else R.string.release_retry)
                ui.confirm.isEnabled = !state.refreshing
                ui.confirm.setOnClickListener { model.retryRequired() }
                popup.sizePrompt(host)
                return
            }
        } else {
            popup.setOnCancelListener { model.dismiss() }
            ui.later.setOnClickListener { popup.cancel() }
        }
        ui.confirm.setOnClickListener {
            if (openLink(release.url) && !release.forced) popup.cancel()
        }
    }

    private fun openLink(url: String): Boolean = try {
        host.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        true
    } catch (_: RuntimeException) {
        Toast.makeText(host, "无法打开链接", Toast.LENGTH_SHORT).show()
        false
    }

    private fun present(content: View, cancelable: Boolean): Dialog {
        val popup = Dialog(host)
        dialog = popup
        popup.requestWindowFeature(Window.FEATURE_NO_TITLE)
        popup.setContentView(content)
        popup.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        popup.setCancelable(cancelable)
        popup.setCanceledOnTouchOutside(cancelable)
        popup.show()
        popup.sizePrompt(host)
        return popup
    }
}
