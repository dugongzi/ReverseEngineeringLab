package com.wanfengyyds.muxue.pages.fragment1.capture

import android.annotation.SuppressLint
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.view.Window
import android.content.ClipData
import android.content.ClipboardManager
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import androidx.core.widget.doAfterTextChanged
import com.wanfengyyds.muxue.databinding.CaptureRecordBinding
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

interface PlaylistViewer {
    fun openPlaylist(record: Exchange)
}

class CaptureOverlay(private val activity: AppCompatActivity, private val route: DemoRoute = DemoRoute.PLAIN) : DefaultLifecycleObserver {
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
        val filters = listOf(ui.allRecords, ui.success, ui.errors, ui.media)
        val tabs = listOf(ui.overview, ui.request, ui.response, ui.body)
        var filter = 0
        var tab = 0
        var selected: Exchange? = null
        var frozen: List<Exchange>? = null
        var visible = emptyList<Exchange>()

        fun Exchange.mime() = responseHeaders.substringAfter("Content-Type: ", "")
            .substringBefore(';').substringBefore('\r')
        fun Exchange.kind() = when (mime()) {
            "application/vnd.apple.mpegurl" -> "M3U8"
            "video/mp2t" -> "TS"
            else -> mime().substringAfter('/').uppercase(Locale.ROOT)
        }
        fun Exchange.bytesLabel() = if (size < 1024) "$size B"
            else String.format(Locale.ROOT, "%.1f KiB", size / 1024.0)

        val adapter = object : BaseAdapter() {
            override fun getCount() = visible.size
            override fun getItem(position: Int) = visible[position]
            override fun getItemId(position: Int) = position.toLong()
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val row = if (convertView == null)
                    CaptureRecordBinding.inflate(activity.layoutInflater, parent, false)
                else CaptureRecordBinding.bind(convertView)
                val item = getItem(position)
                row.code.text = item.status.take(3) + "\n" + item.method
                row.code.setTextColor(activity.getColor(
                    if (item.status.startsWith("2")) R.color.md_secondary else R.color.md_error))
                row.path.text = item.route
                row.metrics.text = listOf(time.format(Date(item.time)), item.kind(),
                    item.bytesLabel(), "${item.durationMs} ms").joinToString("  ·  ")
                return row.root
            }
        }
        ui.records.adapter = adapter

        fun playlist() = selected?.takeIf {
            activity is PlaylistViewer && it.route == DemoRoute.HLS.path &&
                it.status == "200 OK" && it.body.startsWith("#EXTM3U")
        }

        fun render(state: CaptureState) {
            ui.panelTitle.text = if (selected == null) "本地 HTTP" else "请求详情"
            ui.freeze.isVisible = selected == null
            ui.freeze.text = if (frozen == null) "冻结" else "恢复"
            ui.clearRecords.isVisible = selected == null
            ui.sendDemo.isEnabled = playlist() != null || !state.sending
            ui.sendDemo.text = when {
                playlist() != null -> "播放此 M3U8"
                state.sending -> "发送中…"
                state.requestFailed && state.route == route -> "失败，点击重试"
                route == DemoRoute.HLS -> "重新请求视频索引"
                route == DemoRoute.CINEMA -> "刷新会员权益"
                route == DemoRoute.AES -> "请求 AES 密文"
                else -> "发送本地请求"
            }
            val item = selected
            ui.inspector.isVisible = item != null
            ui.backToList.isVisible = item != null
            ui.copy.isVisible = item != null
            ui.detailTabs.isVisible = item != null
            ui.filters.isVisible = item == null
            ui.query.isVisible = item == null
            ui.records.isVisible = item == null
            ui.noRecords.isVisible = false
            ui.sendDemo.isVisible = item == null || playlist() != null
            if (item != null) {
                tabs.forEachIndexed { i, button -> button.isSelected = i == tab }
                ui.endpoint.text = item.summary
                val url = if (item.route == "other") "未记录路径"
                    else state.address.orEmpty().trimEnd('/') + item.route
                val content = when (tab) {
                    0 -> "$url\n\n${item.status}\n${item.mime()}\n\n" +
                        "记录时间    ${time.format(Date(item.time))}\n" +
                        "服务处理    ${item.durationMs} ms\n响应大小    ${item.size} B"
                    1 -> "${item.method} ${item.route}\n\n" +
                        item.requestHeaders.ifBlank { "无可展示的请求头" } +
                        "\n\n仅保留部分请求头，已省略查询参数。"
                    2 -> item.responseHeaders
                    else -> if (item.kind() == "TS") "${item.body}\n二进制分片 · ${item.size} B（仅摘要）"
                        else item.body
                }
                if (ui.details.text.toString() != content) ui.details.text = content
                return
            }
            filters.forEachIndexed { i, button -> button.isSelected = filter == i }
            val source = frozen ?: state.records
            val query = ui.query.text.toString().trim()
            visible = source.filter { record ->
                val matches = when (filter) {
                    1 -> record.status.startsWith("2")
                    2 -> !record.status.startsWith("2")
                    3 -> record.kind() == "M3U8" || record.kind() == "TS"
                    else -> true
                }
                matches && (query.isEmpty() ||
                    "${record.summary} ${record.status} ${record.kind()} ${record.mime()}".contains(query, true))
            }
            ui.endpoint.text = "${state.address}   ·   ${visible.size}/${source.size} 条" +
                if (frozen != null) "  已冻结" else ""
            ui.noRecords.isVisible = visible.isEmpty()
            ui.noRecords.text = when {
                frozen != null && source.isEmpty() -> "列表已冻结，点击恢复查看最新请求"
                source.isEmpty() -> "暂无记录，等待本地请求"
                else -> "没有符合筛选条件的记录"
            }
            adapter.notifyDataSetChanged()
        }

        fun refresh() { CaptureSession.state.value?.let { render(it) } }
        filters.forEachIndexed { index, button ->
            button.setOnClickListener { filter = index; refresh() }
        }
        ui.query.doAfterTextChanged { refresh() }
        ui.query.setOnEditorActionListener { _, _, _ ->
            ViewCompat.getWindowInsetsController(ui.root)?.hide(WindowInsetsCompat.Type.ime())
            true
        }
        ui.freeze.setOnClickListener {
            frozen = if (frozen == null) CaptureSession.state.value?.records else null
            refresh()
        }
        tabs.forEachIndexed { index, button ->
            button.setOnClickListener {
                tab = index
                refresh()
                ui.inspector.scrollTo(0, 0)
            }
        }
        ui.copy.setOnClickListener {
            activity.getSystemService(ClipboardManager::class.java)
                ?.setPrimaryClip(ClipData.newPlainText(tabs[tab].text, ui.details.text.toString()))
            if (android.os.Build.VERSION.SDK_INT < 33)
                android.widget.Toast.makeText(activity, "已复制当前页", android.widget.Toast.LENGTH_SHORT).show()
        }
        ui.records.setOnItemClickListener { _, _, index, _ ->
            tab = 0
            ui.query.clearFocus()
            ViewCompat.getWindowInsetsController(ui.root)?.hide(WindowInsetsCompat.Type.ime())
            selected = visible.getOrNull(index)
            refresh()
            ui.inspector.scrollTo(0, 0)
        }
        ui.backToList.setOnClickListener { selected = null; refresh() }
        ui.clearRecords.setOnClickListener { frozen = null; selected = null; CaptureSession.clear() }
        ui.minimize.setOnClickListener { panel.dismiss() }
        ui.sendDemo.setOnClickListener {
            val record = playlist()
            if (record != null && activity is PlaylistViewer) {
                panel.dismiss()
                activity.openPlaylist(record)
            } else {
                selected = null
                frozen = null
                ui.query.text.clear()
                filter = 0
                CaptureSession.send(route)
            }
        }
        redraw = ::render
        refresh()
        panel.setOnKeyListener { _, key, event ->
            if (key != android.view.KeyEvent.KEYCODE_BACK || selected == null) false
            else {
                if (event.action == android.view.KeyEvent.ACTION_UP) ui.backToList.performClick()
                true
            }
        }
        panel.window?.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN)
        panel.show()
        panel.window?.setLayout((root.width - dp(24)).coerceIn(1, dp(520)),
            (root.height * 0.90f).roundToInt().coerceAtMost(dp(780)))
    }
}
