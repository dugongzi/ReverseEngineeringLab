package com.wanfengyyds.muxue.update

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.wanfengyyds.muxue.BuildConfig
import java.util.concurrent.Executors

sealed class UpdateState {
    object Idle : UpdateState()
    object Checking : UpdateState()
    class Notice(val text: String) : UpdateState()
    class Available(val release: Release, val refreshing: Boolean = false, val retryFailed: Boolean = false) : UpdateState()
    class Feedback(val text: String) : UpdateState()
}

class UpdateModel : ViewModel() {
    private val worker = Executors.newSingleThreadExecutor()
    val state = MutableLiveData<UpdateState>(UpdateState.Idle)
    private var started = false
    @Volatile private var manual = false

    fun startup() {
        if (started) return
        started = true
        state.value = UpdateState.Checking
        worker.execute {
            val text = if (UpdateApi.configured) runCatching { UpdateApi.notice() }.getOrNull() else null
            state.postValue(UpdateState.Notice(text?.takeIf { it.isNotBlank() }
                ?: "欢迎使用逆向靶场 PRO。点击「交流群」查看加入方式。"))
        }
    }

    fun check() {
        if (!UpdateApi.configured) {
            state.value = UpdateState.Feedback("尚未配置更新接口")
            return
        }
        if (state.value is UpdateState.Available) return
        manual = true
        if (state.value == UpdateState.Checking) return
        state.value = UpdateState.Checking
        worker.execute { query() }
    }

    fun acknowledgeNotice() {
        if (!UpdateApi.configured) {
            dismiss()
            return
        }
        state.value = UpdateState.Checking
        worker.execute { query() }
    }

    fun retryRequired() {
        val active = state.value as? UpdateState.Available ?: return
        if (!active.release.forced || active.refreshing) return
        manual = true
        state.value = UpdateState.Available(active.release, refreshing = true)
        worker.execute { query(active.release) }
    }

    private fun query(previous: Release? = null) {
        val result = try {
            val release = UpdateApi.latest()
            when {
                !release.newerThan(BuildConfig.VERSION_CODE, BuildConfig.VERSION_NAME) ->
                    UpdateState.Feedback("已是最新版本 " + BuildConfig.VERSION_NAME)
                !release.forced && !release.hasDownloadUrl() ->
                    UpdateState.Feedback("发现新版本，但下载地址缺失或无效")
                else -> UpdateState.Available(release)
            }
        } catch (_: Exception) {
            if (previous != null) UpdateState.Available(previous, retryFailed = true)
            else UpdateState.Feedback("检查更新失败，请稍后重试")
        }
        state.postValue(result)
    }

    fun consumeFeedback(): Boolean {
        val show = manual
        dismiss()
        return show
    }

    fun dismiss() {
        if ((state.value as? UpdateState.Available)?.release?.forced == true) return
        manual = false
        state.value = UpdateState.Idle
    }

    override fun onCleared() {
        worker.shutdownNow()
    }
}
