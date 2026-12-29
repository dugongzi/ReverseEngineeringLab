package com.wanfengyyds.muxue.pages.fragment1.capture

import android.annotation.SuppressLint
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.view.Window
import android.widget.ArrayAdapter
import android.widget.FrameLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.wanfengyyds.muxue.R
import com.wanfengyyds.muxue.databinding.CapturePanelBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

class CaptureOverlay(private val activity: AppCompatActivity) : DefaultLifecycleObserver {
    companion object {
        private var right = true
        private var heightFraction = 0.62f
    }

    private val root = requireNotNull(activity.findViewById<FrameLayout>(android.R.id.content))
    private fun dp(value: Int) = (value * activity.resources.displayMetrics.density).roundToInt()
    private val ball = TextView(activity).apply {
        gravity = Gravity.CENTER
        textSize = 12f
        setTextColor(activity.getColor(R.color.md_onSurface))
        setBackgroundResource(R.drawable.capture_ball)
        elevation = dp(6).toFloat()
        isVisible = false
        isFocusable = true
        setOnClickListener { showPanel() }
    }
    private var dialog: Dialog? = null
    private var redraw: ((CaptureState) -> Unit)? = null

    init {
        activity.lifecycle.addObserver(this)
        CaptureSession.state.observe(activity) { state ->
            if (state.address == null) {
                ball.isVisible = false
                dialog?.dismiss()
            } else {
                if (ball.parent == null) {
                    root.addView(ball, FrameLayout.LayoutParams(dp(56), dp(56)))
                    installDrag()
                    root.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> position() }
                }
                val newlyShown = !ball.isVisible
                ball.isVisible = true
                ball.text = "HTTP\n" + state.count
                ball.contentDescription = "本地请求记录，共 " + state.count + " 条，点击查看"
                if (newlyShown) ball.post { position() }
                redraw?.invoke(state)
            }
        }
    }

    override fun onDestroy(owner: LifecycleOwner) {
        if (activity.isTaskRoot && activity.isFinishing) CaptureSession.stop()
    }

    override fun onStop(owner: LifecycleOwner) {
        dialog?.dismiss()
    }

    private fun position(x: Float? = null, y: Float? = null) {
        val insets = ViewCompat.getRootWindowInsets(root)?.getInsets(
            WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
        val left = (insets?.left ?: 0) + dp(6)
        val top = (insets?.top ?: 0) + dp(6)
        val end = (root.width - ball.width - (insets?.right ?: 0) - dp(6)).coerceAtLeast(left)
        val bottom = (root.height - ball.height - (insets?.bottom ?: 0) - dp(84)).coerceAtLeast(top)
        ball.x = x?.coerceIn(left.toFloat(), end.toFloat()) ?: (if (right) end else left).toFloat()
        ball.y = y?.coerceIn(top.toFloat(), bottom.toFloat()) ?: top + heightFraction * (bottom - top)
        if (y != null && bottom > top) heightFraction = (ball.y - top) / (bottom - top)
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun installDrag() {
        val slop = ViewConfiguration.get(activity).scaledTouchSlop
        var downX = 0f
        var downY = 0f
        var startX = 0f
        var startY = 0f
        var dragging = false
        ball.setOnTouchListener { v, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.rawX
                    downY = event.rawY
                    startX = v.x
                    startY = v.y
                    dragging = false
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = event.rawX - downX
                    val dy = event.rawY - downY
                    if (abs(dx) > slop || abs(dy) > slop) dragging = true
                    if (dragging) position(startX + dx, startY + dy)
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    if (dragging) right = v.x + v.width / 2f >= root.width / 2f
                    else if (event.actionMasked == MotionEvent.ACTION_UP) v.performClick()
                    position()
                }
            }
            true
        }
    }

    private fun showPanel() {
        if (dialog != null || activity.isFinishing || CaptureSession.state.value?.address == null) return
        val ui = CapturePanelBinding.inflate(activity.layoutInflater)
        val panel = Dialog(activity)
        panel.requestWindowFeature(Window.FEATURE_NO_TITLE)
        panel.setContentView(ui.root)
        panel.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog = panel
        panel.setOnDismissListener {
            redraw = null
            dialog = null
        }
        val time = SimpleDateFormat("HH:mm:ss", Locale.ROOT)
        val adapter = ArrayAdapter<String>(activity, R.layout.capture_record)
        ui.records.adapter = adapter
        val filters = listOf(ui.allRecords, ui.success, ui.errors)
        var filter = 0
        var selected: Exchange? = null
        var visible = emptyList<Exchange>()

        fun render(state: CaptureState) {
            ui.panelTitle.text = "本地 HTTP · " + state.count
            ui.endpoint.text = state.address
            ui.sendDemo.isEnabled = !state.sending
            ui.sendDemo.text = when {
                state.sending -> "发送中…"
                state.requestFailed -> "失败，点击重试"
                else -> "发送本地请求"
            }
            val item = selected
            ui.inspector.isVisible = item != null
            ui.backToList.isVisible = item != null
            ui.filters.isVisible = item == null
            ui.records.isVisible = item == null
            ui.noRecords.isVisible = false
            if (item != null) {
                ui.details.text = "请求  " + time.format(Date(item.time)) + "\n" +
                    item.method + " " + item.route + "\n\n" +
                    "服务处理 " + item.durationMs + " ms · 响应体 " + item.size + " B\n\n" +
                    "响应头\n" + item.responseHeaders + "\n\n响应体\n" + item.body
                return
            }
            filters.forEachIndexed { index, button -> button.isSelected = filter == index }
            visible = state.records.filter {
                when (filter) {
                    1 -> it.status.startsWith("2")
                    2 -> !it.status.startsWith("2")
                    else -> true
                }
            }
            ui.noRecords.isVisible = visible.isEmpty()
            ui.noRecords.text = if (state.records.isEmpty()) "暂无记录\n点击下方按钮发送本地请求" else "没有符合筛选条件的记录"
            adapter.setNotifyOnChange(false)
            adapter.clear()
            adapter.addAll(visible.map {
                it.summary + "\n" + time.format(Date(it.time)) + "   ·   " + it.durationMs + " ms   ·   " + it.size + " B"
            })
            adapter.notifyDataSetChanged()
        }

        fun refresh() { CaptureSession.state.value?.let { render(it) } }
        filters.forEachIndexed { index, button ->
            button.setOnClickListener { filter = index; refresh() }
        }
        ui.records.setOnItemClickListener { _, _, index, _ ->
            selected = visible.getOrNull(index)
            refresh()
            ui.inspector.scrollTo(0, 0)
        }
        ui.backToList.setOnClickListener { selected = null; refresh() }
        ui.clearRecords.setOnClickListener { selected = null; CaptureSession.clear() }
        ui.minimize.setOnClickListener { panel.dismiss() }
        ui.stopService.setOnClickListener { CaptureSession.stop() }
        ui.sendDemo.setOnClickListener { selected = null; filter = 0; CaptureSession.send() }
        redraw = ::render
        refresh()
        panel.show()
        panel.window?.setLayout((root.width - dp(24)).coerceIn(1, dp(520)),
            (root.height * 0.80f).roundToInt().coerceAtMost(dp(680)))
    }
}
