package com.wanfengyyds.muxue.cinema

import android.content.res.ColorStateList
import com.wanfengyyds.muxue.R
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import com.wanfengyyds.muxue.pages.fragment1.capture.DemoRoute
import com.wanfengyyds.muxue.pages.fragment1.capture.Exchange
import com.wanfengyyds.muxue.pages.fragment1.capture.PlaylistViewer
import com.wanfengyyds.muxue.catalog.Challenge
import com.wanfengyyds.muxue.catalog.Training
import com.wanfengyyds.muxue.databinding.ActivityCinemaBinding
import com.wanfengyyds.muxue.pages.fragment1.capture.CaptureSession
import com.wanfengyyds.muxue.pages.fragment1.capture.VideoLesson
import com.wanfengyyds.muxue.ui.NeoActivity

class HlsActivity : NeoActivity(), PlaylistViewer {
    private var captured: String? = null
    private var replayPath: String? = null
    private lateinit var offer: TextView
    private var member = false
    private val fullPlayback get() = member
    private var completed = false
    private val previewLimit = 6000
    private val gold = Color.rgb(255, 204, 50)
    private val muted = Color.rgb(177, 174, 181)
    private val lesson by lazy {
        val files = applicationContext.assets
        fun playlist(name: String) = files.open("hls/$name").bufferedReader().use { it.readText() }
        VideoLesson(playlist("master.m3u8"), playlist("preview.m3u8"), playlist("full.m3u8")) {
            files.open("hls/$it").use { stream -> stream.readBytes() }
        }
    }
    private lateinit var video: VideoView
    private lateinit var shade: LinearLayout
    private lateinit var progress: ProgressBar
    private lateinit var access: TextView
    private val chapterTags = mutableListOf<TextView>()
    private lateinit var status: TextView
    private lateinit var stage: FrameLayout
    private var address: String? = null
    private var ended = false
    private var position = 0
    private var playing = true
    private var prepared = false
    private val chapters = mutableListOf<TextView>()
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private fun LinearLayout.label(title: String, size: Int = 14, tint: Int = Color.WHITE,
                                   click: (() -> Unit)? = null) = TextView(context).also { label ->
        label.text = title
        label.textSize = size.toFloat()
        label.setTextColor(tint)
        label.setPadding(dp(10), dp(10), dp(10), dp(10))
        if (size >= 17) label.setTypeface(null, Typeface.BOLD)
        if (click != null) {
            label.gravity = Gravity.CENTER
            label.minHeight = dp(44)
            label.setOnClickListener { click() }
        }
        addView(label)
    }

    private fun TextView.goldButton() {
        background = GradientDrawable().apply {
            cornerRadius = dp(18).toFloat()
            setColor(gold)
        }
        setTextColor(Color.BLACK)
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun TextView.icon(id: Int, tint: Int) {
        val drawable = requireNotNull(context.getDrawable(id)).mutate()
        drawable.setTint(tint)
        setCompoundDrawablesWithIntrinsicBounds(drawable, null, null, null)
        compoundDrawablePadding = dp(6)
    }

    private fun refreshAccess() {
        offer.visibility = if (fullPlayback) View.GONE else View.VISIBLE
        access.text = if (fullPlayback) "完整版" else "免费试看 6 秒"
        progress.max = if (fullPlayback) 36000 else previewLimit
        chapterTags.forEachIndexed { index, tag ->
            tag.text = when {
                fullPlayback -> "播放"
                index == 0 -> "试看"
                else -> "VIP"
            }
        }
    }

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        val ui = ActivityCinemaBinding.inflate(layoutInflater)
        setContentView(ui.root)
        Training(this).visit(Challenge.HLS)
        member = state?.getBoolean("member") ?: false
        lesson.member = member
        position = state?.getInt("position") ?: 0
        playing = state?.getBoolean("playing") ?: true
        ended = state?.getBoolean("ended") ?: false
        state?.getString("playlist")?.let { body ->
            captured = body
            replayPath = lesson.replayPath(body)
        }
        val page = ui.content
        page.setPadding(dp(14), 0, dp(14), dp(16))
        val header = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        page.addView(header, -1, dp(56))
        header.addView(ImageButton(this).apply {
            setImageResource(R.drawable.cinema_back)
            setBackgroundColor(Color.TRANSPARENT)
            contentDescription = "返回"
            setOnClickListener { finish() }
        }, dp(44), dp(48))
        header.label("黄豆短剧", 18, gold).layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        access = header.label("", 12, gold).apply {
            background = rounded(0xff332919.toInt(), 14)
            setPadding(dp(10), dp(5), dp(10), dp(5))
        }
        stage = FrameLayout(this).apply { setBackgroundColor(Color.BLACK) }
        page.addView(stage, -1, dp(220))
        stage.addOnLayoutChangeListener { v, _, _, _, _, _, _, _, _ ->
            val height = (v.width * 9 / 16).coerceAtLeast(dp(190))
            if (v.layoutParams.height != height) v.post {
                v.layoutParams = v.layoutParams.apply { this.height = height }
            }
        }
        video = VideoView(this)
        stage.addView(video, FrameLayout.LayoutParams(-1, -1, Gravity.CENTER))
        shade = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(0x9909090c.toInt(), 0xef09090c.toInt()))
        }
        stage.addView(shade, -1, -1)
        // Keep the membership action visible while the chapter list scrolls.
        offer = ui.promotion.apply {
            text = "开通会员看完整版    ›"
            textSize = 17f
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            minHeight = dp(54)
            setTextColor(0xff301b08.toInt())
            icon(R.drawable.cinema_crown, currentTextColor)
            background = GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(0xffffe6a7.toInt(), 0xffffbc43.toInt())).apply {
                cornerRadius = dp(16).toFloat()
            }
            layoutParams = LinearLayout.LayoutParams(-1, -2).apply {
                setMargins(dp(14), dp(8), dp(14), dp(10))
            }
            setOnClickListener { membership() }
        }
        progress = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            progressTintList = ColorStateList.valueOf(gold)
            progressBackgroundTintList = ColorStateList.valueOf(0xff393941.toInt())
        }
        page.addView(progress, -1, dp(8))
        status = page.label("正在连接…", 13, gold) {
            if (prepared && !ended) {
                playing = !video.isPlaying
                if (playing) video.start() else {
                    position = video.currentPosition
                    video.pause()
                }
                updateProgress()
            }
        }
        status.layoutParams = LinearLayout.LayoutParams(-1, -2)
        val actions = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        page.addView(actions, -1, -2)
        actions.label("四季光影", 23).apply {
            setPadding(0, dp(8), 0, dp(8))
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        }
        val prefs = getSharedPreferences("hls_reactions", MODE_PRIVATE)
        for ((action, image) in listOf("点赞" to R.drawable.cinema_heart, "收藏" to R.drawable.cinema_star)) {
            val button = actions.label(action, 13).apply {
                gravity = Gravity.CENTER
                minHeight = dp(44)
                layoutParams = LinearLayout.LayoutParams(-2, -2).apply { marginStart = dp(6) }
            }
            fun render(active: Boolean) {
                button.background = rounded(if (active) 0xff372b18.toInt() else 0xff1d1d24.toInt(), 16)
                button.setTextColor(if (active) gold else Color.WHITE)
                button.icon(image, button.currentTextColor)
                button.isSelected = active
                button.contentDescription = if (active) "取消$action" else action
            }
            render(prefs.getBoolean(action, false))
            button.setOnClickListener {
                val active = !button.isSelected
                prefs.edit().putBoolean(action, active).apply()
                render(active)
            }
        }
        page.label("原创短片合集   ·   36 秒   ·   12.8 万次播放", 13, muted)
            .setPadding(0, dp(6), 0, dp(6))
        page.label("从雨夜的末班车到流星划过的山野，四段无对白的旅程。", 14, 0xffd2d1da.toInt())
            .setPadding(0, dp(4), 0, dp(12))
        val heading = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        page.addView(heading, -1, -2)
        heading.label("选章播放", 18).apply {
            setPadding(0, dp(14), 0, dp(12))
            layoutParams = LinearLayout.LayoutParams(0, -2, 1f)
        }
        heading.label("全 4 章", 13, muted)
        Film.values().forEachIndexed { i, film ->
            val row = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
            row.background = rounded(0xff19191f.toInt(), 14)
            row.setPadding(dp(8), dp(8), dp(8), dp(8))
            page.addView(row, LinearLayout.LayoutParams(-1, -2).apply { bottomMargin = dp(9) })
            row.addView(ImageView(this).apply {
                background = rounded(Color.BLACK, 9)
                clipToOutline = true
                setImageResource(film.wide)
                scaleType = ImageView.ScaleType.CENTER_CROP
            }, dp(108), dp(62))
            val info = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
            row.addView(info, LinearLayout.LayoutParams(0, -2, 1f))
            chapters += info.label("0${i + 1}    ${film.title}", 16)
            chapters.last().setPadding(dp(12), dp(4), 0, dp(4))
            info.label(film.genre + "   ·   9 秒", 12, muted).setPadding(dp(12), dp(2), 0, dp(4))
            chapterTags += row.label("", 12, gold).apply {
                background = rounded(0xff332919.toInt(), 8)
                setPadding(dp(8), dp(5), dp(8), dp(5))
            }
            row.setOnClickListener {
                when {
                    address == null -> CaptureSession.start()
                    fullPlayback -> play(i * 9000)
                    i == 0 -> play(0)
                    else -> membership(i * 9000)
                }
            }
        }
        refreshAccess()
        page.label("黄豆短剧  ·  更多原创短片   ›", 15, gold) {
            startActivity(android.content.Intent(this, CinemaActivity::class.java))
        }
        video.setOnPreparedListener {
            prepared = true
            shade.visibility = View.GONE
            if (position > 0) video.seekTo(position)
            if (playing && lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.RESUMED)) video.start()
            updateProgress()
        }
        video.setOnCompletionListener {
            ended = true
            showEnd()
        }
        video.setOnErrorListener { _, _, _ ->
            prepared = false
            message("播放失败", "重新加载") { play(0) }
            true
        }
        CaptureSession.state.observe(this) { session ->
            if (!completed && lesson.completed) {
                Training(this).setDone(Challenge.HLS, true)
                completed = true
            }
            if (session.address != address || session.address == null) {
                address = session.address
                when {
                    session.starting -> message("正在连接…")
                    address == null -> {
                        video.stopPlayback()
                        prepared = false
                        message("本地 HTTP 服务未启动", "启动服务") { CaptureSession.start() }
                    }
                    else -> {
                        CaptureSession.attachVideo(lesson)
                        if (ended) showEnd() else play(position, playing)
                    }
                }
            }
        }
    }

    private fun play(start: Int, autoplay: Boolean = true) {
        val base = address ?: return
        ended = false
        position = start
        playing = autoplay
        prepared = false
        progress.progress = start
        message("正在加载…")
        val path = replayPath ?: DemoRoute.HLS_MASTER.path
        video.setVideoURI(Uri.parse(base.trimEnd('/') + path))
    }

    private fun message(title: String, action: String? = null, click: () -> Unit = {}) {
        video.removeCallbacks(tick)
        status.visibility = View.INVISIBLE
        shade.visibility = View.VISIBLE
        shade.removeAllViews()
        shade.label(title, 18)
        if (action != null) shade.label(action, 15, gold, click).apply {
            goldButton()
            setPadding(dp(24), dp(10), dp(24), dp(10))
        }
    }

    private fun membership(start: Int = 0) {
        AlertDialog.Builder(this)
            .setTitle("黄豆短剧 · 黄金会员")
            .setMessage("畅看《四季光影》完整版，自由选章。\n本次体验免费，仅在当前页面有效，不涉及真实支付。")
            .setPositiveButton("立即开通") { _, _ ->
                member = true
                lesson.member = true
                captured = null
                replayPath = null
                refreshAccess()
                ended = false
                position = start
                playing = true
                if (address == null) CaptureSession.start() else play(start)
            }
            .setNegativeButton("暂不开通", null)
            .show()
    }

    private fun showEnd() {
        progress.progress = progress.max
        if (fullPlayback) {
            message("全片播放完毕", "重新播放") { play(0) }
        } else {
            message("6 秒试看已结束", "立即开通会员") { membership() }
            shade.label("重新试看", 14, muted) { play(0) }
        }
        status.visibility = View.VISIBLE
        status.text = if (fullPlayback) "已播完  ·  00:36" else "试看结束  ·  00:06"
    }

    private val tick = Runnable { updateProgress() }

    private fun updateProgress() {
        video.removeCallbacks(tick)
        if (!prepared || ended) return
        val elapsed = video.currentPosition.coerceAtLeast(0)
        if (!fullPlayback && elapsed >= previewLimit) {
            ended = true
            video.pause()
            showEnd()
            return
        }
        progress.progress = elapsed
        val seconds = elapsed / 1000
        val control = if (playing) "Ⅱ  暂停" else "▶  播放"
        val mode = if (fullPlayback) "完整版   /   00:36" else "试看   /   00:06"
        status.visibility = View.VISIBLE
        status.text = "$control      00:${seconds.toString().padStart(2, '0')}    $mode"
        chapters.forEachIndexed { i, label -> label.setTextColor(if (seconds / 9 == i) gold else Color.WHITE) }
        if (playing) video.postDelayed(tick, if (!fullPlayback) (previewLimit - elapsed).coerceIn(16, 200).toLong() else 200L)
    }

    override fun openPlaylist(record: Exchange) {
        val path = lesson.replayPath(record.body)
        if (path == null) {
            Toast.makeText(this, "播放权限已变化，请重新请求视频索引", Toast.LENGTH_SHORT).show()
            return
        }
        replayPath = path
        refreshAccess()
        captured = record.body
        play(0)
    }

    override fun onResume() {
        super.onResume()
        if (prepared && !ended) {
            if (playing) video.start()
            updateProgress()
        }
    }

    override fun onPause() {
        if (prepared && !ended) {
            position = video.currentPosition.coerceAtLeast(0)
            video.pause()
        }
        video.removeCallbacks(tick)
        super.onPause()
    }

    override fun onSaveInstanceState(out: Bundle) {
        out.putInt("position", position)
        out.putBoolean("playing", playing)
        out.putBoolean("ended", ended)
        out.putBoolean("member", member)
        out.putString("playlist", captured)
        super.onSaveInstanceState(out)
    }

    override fun onDestroy() {
        video.removeCallbacks(tick)
        video.stopPlayback()
        CaptureSession.detachVideo(lesson)
        super.onDestroy()
    }
}
