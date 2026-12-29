package com.wanfengyyds.muxue.cinema

import android.app.Dialog
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import com.wanfengyyds.muxue.pages.fragment1.capture.CinemaProfile
import android.view.Gravity
import android.view.View
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.view.Window
import android.widget.*
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import com.wanfengyyds.muxue.R
import com.wanfengyyds.muxue.catalog.Challenge
import com.wanfengyyds.muxue.catalog.Training
import com.wanfengyyds.muxue.databinding.ActivityCinemaBinding
import com.wanfengyyds.muxue.pages.fragment1.capture.CaptureSession
import com.wanfengyyds.muxue.pages.fragment1.capture.CaptureState
import com.wanfengyyds.muxue.pages.fragment1.capture.DemoRoute
import com.wanfengyyds.muxue.ui.NeoActivity

class CinemaActivity : NeoActivity() {
    private lateinit var ui: ActivityCinemaBinding
    private val prefs by lazy { getSharedPreferences("cinema", MODE_PRIVATE) }
    private val gold = Color.rgb(255, 204, 50)
    private val grey = Color.rgb(170, 169, 181)
    private val black = Color.rgb(19, 17, 16)
    private val popularity = listOf(13.01, 36.0, 9.18, 18.6)
    private val films = Film.values().toList()
    private val tabs = listOf("首页", "剧场", "片库", "游戏", "科技", "我的")
    private val filters = listOf("精选推荐", "免费专区", "VIP专区", "我的收藏", "观看历史", "我的点赞", "排行榜", "漫剧", "新剧")
    private var channel = 0
    private var hidePromo = false
    private var tab = 1
    private var filter = 0
    private var query = ""
    private var film: Film? = null
    private var player: Dialog? = null
    private var profileData: CinemaProfile? = null
    private val member: Boolean? get() = profileData?.isVip
    private var status = ""
    private fun dp(n: Int) = (n * resources.displayMetrics.density).toInt()
    private val page get() = ui.content

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ui = ActivityCinemaBinding.inflate(layoutInflater)
        setContentView(ui.root)
        Training(this).visit(Challenge.CINEMA)
        tab = savedInstanceState?.getInt("tab") ?: 1
        channel = savedInstanceState?.getInt("channel") ?: 0
        filter = savedInstanceState?.getInt("filter") ?: 0
        query = savedInstanceState?.getString("query").orEmpty()
        film = films.find { it.name == savedInstanceState?.getString("film") }
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (film != null) { film = null; drawPage() }
                else finish()
            }
        })
        var awaitingStart = CaptureSession.state.value?.starting == true
        if (!awaitingStart && CaptureSession.state.value?.address != null) refresh()
        CaptureSession.state.observe(this) { state ->
            sync(state)
            if (awaitingStart && !state.starting) {
                awaitingStart = false
                if (state.address != null && !state.sending) refresh()
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("tab", tab)
        outState.putInt("channel", channel)
        outState.putInt("filter", filter)
        outState.putString("query", query)
        outState.putString("film", film?.name)
        super.onSaveInstanceState(outState)
    }

    private fun refresh() {
        if (CaptureSession.state.value?.sending == true) return
        if (CaptureSession.state.value?.address != null) CaptureSession.send(DemoRoute.CINEMA)
        else toast("会员服务离线，可观看免费影片")
    }

    private fun sync(state: CaptureState) {
        val label = when {
            state.address == null -> "服务离线"
            state.sending && state.route == DemoRoute.CINEMA -> "同步中…"
            state.cinemaMember?.isVip == true -> "黄金会员"
            state.cinemaMember != null -> "普通用户"
            else -> "权益未同步"
        }
        if (status == label && profileData == state.cinemaMember) return
        status = label
        profileData = state.cinemaMember
        if (film?.canWatch(member) == false) player?.dismiss()
        drawPage()
    }

    private fun toast(message: String) = Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

    private fun box(vararg colors: Int, radius: Int = 12) =
        GradientDrawable(GradientDrawable.Orientation.TL_BR, colors).apply { cornerRadius = dp(radius).toFloat() }

    private fun View.pad(x: Int, y: Int) = setPadding(dp(x), dp(y), dp(x), dp(y))

    private fun LinearLayout.row() = LinearLayout(this@CinemaActivity).also {
        it.gravity = Gravity.CENTER_VERTICAL
        it.orientation = LinearLayout.HORIZONTAL
        addView(it, -1, WRAP_CONTENT)
    }

    private fun LinearLayout.label(value: String, size: Int = 14, tint: Int = Color.WHITE,
                                   bold: Boolean = false, weight: Float = 0f,
                                   action: (() -> Unit)? = null) = TextView(this@CinemaActivity).also {
        it.text = value
        it.textSize = size.toFloat()
        it.setTextColor(tint)
        it.gravity = if (weight > 0) Gravity.CENTER else Gravity.CENTER_VERTICAL
        if (bold) it.setTypeface(Typeface.DEFAULT, Typeface.BOLD)
        it.pad(0, 8)
        if (action != null) {
            it.minHeight = dp(44)
            it.setOnClickListener { action() }
        }
        addView(it, LinearLayout.LayoutParams(if (weight > 0) 0 else WRAP_CONTENT, WRAP_CONTENT, weight))
    }

    private fun TextView.icon(id: Int, top: Boolean = false) {
        val image = getDrawable(id)!!.mutate()
        image.setTint(currentTextColor)
        compoundDrawablePadding = dp(5)
        setCompoundDrawablesRelativeWithIntrinsicBounds(if (top) null else image, if (top) image else null, null, null)
    }

    private fun drawPage() {
        page.removeAllViews()
        ui.navigation.removeAllViews()
        ui.navigation.visibility = if (film == null) View.VISIBLE else View.GONE
        page.background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(if (tab == 5) 0xFF211409.toInt() else 0xFF10162B.toInt(), 0xFF080809.toInt(), 0xFF080809.toInt(), 0xFF080809.toInt()))
        ui.promotion.visibility = if (film == null && tab == 1 && member != true) View.VISIBLE else View.GONE
        ui.promotion.text = "畅享VIP影片、金币影片享优惠　　开通VIP  ›"
        ui.promotion.setOnClickListener { membership() }
        val selected = film
        if (selected != null) detail(selected)
        else {
            val icons = listOf(R.drawable.cinema_home, R.drawable.cinema_play, R.drawable.cinema_library,
                R.drawable.cinema_game, R.drawable.cinema_ai, R.drawable.cinema_person)
            tabs.forEachIndexed { i, title ->
                ui.navigation.label(title, 12, if (tab == i) gold else grey, tab == i, 1f) {
                    when (i) {
                        3, 4 -> unavailable(title)
                        else -> navigate(i)
                    }
                }.icon(icons[i], true)
            }
            if (tab == 5) profile() else library()
        }
        ui.scroll.scrollTo(0, 0)
    }

    private fun header(title: String) {
        val line = page.row()
        line.label("", tint = Color.WHITE) { onBackPressedDispatcher.onBackPressed() }.apply {
            icon(R.drawable.cinema_back)
            minWidth = dp(34)
            contentDescription = "返回"
        }
        line.label(title, 21, gold, true, 1f).gravity = Gravity.CENTER_VERTICAL

    }

    private fun search() {
        val field = EditText(this).apply { hint = "搜索短剧、演员或题材"; setText(query); setSingleLine() }
        AlertDialog.Builder(this).setTitle("搜索片库").setView(field)
            .setPositiveButton("搜索") { _, _ -> tab = 2; channel = 0; filter = 0; query = field.text.toString().trim(); drawPage() }
            .setNegativeButton("取消", null).show()
    }

    private fun saved(item: Film) = prefs.getBoolean("fav:" + item.name, false)
    private fun viewed(item: Film) = prefs.getLong("seen:" + item.name, 0)

    private fun navigate(target: Int, section: Int = 0) {
        film = null
        tab = target
        channel = 0
        filter = section
        query = ""
        drawPage()
    }

    private fun unavailable(label: String) = toast("$label · 演示入口，暂未开放")

    private fun membership() {
        AlertDialog.Builder(this).setTitle("会员中心 · $status")
            .setMessage("畅享精彩权益\n本页为模拟影视服务，不提供真实支付。")
            .setPositiveButton("刷新权益") { _, _ -> refresh() }
            .setNeutralButton("VIP专区") { _, _ -> navigate(2, 2) }
            .setNegativeButton("返回", null).show()
    }

    private fun bean(size: Int) = ImageView(this).apply {
        setImageResource(R.drawable.cinema_bean)
        layoutParams = LinearLayout.LayoutParams(dp(size), dp(size))
    }

    private fun TextView.goldIcon(res: Int, top: Boolean = false) {
        icon(res, top)
        compoundDrawablesRelative.filterNotNull().forEach { it.setTint(gold) }
    }

    private fun library() {
        val top = page.row()
        top.addView(bean(31))
        top.label("黄豆短剧", 16, gold, true).apply {
            typeface = Typeface.DEFAULT_BOLD
            pad(4, 0)
        }
        top.label("搜索短剧、演员或题材", 12, grey, weight = 1f) { search() }.apply {
            setSingleLine()
            ellipsize = android.text.TextUtils.TruncateAt.END
            gravity = Gravity.CENTER_VERTICAL
            icon(R.drawable.cinema_search)
            pad(10, 4)
            background = box(0xFF1C2630.toInt(), 0xFF282431.toInt(), radius = 24)
        }
        top.label("领金币", 9, gold, true) { unavailable("金币钱包") }.apply {
            gravity = Gravity.CENTER
            pad(6, 0)
            icon(R.drawable.cinema_gift, true)
        }
        val channels = page.row()
        listOf("找剧", "短剧", "漫剧", "VIP专区", "专属视频").forEachIndexed { index, name ->
            val active = channel == index
            channels.label(name, if (active) 17 else 15, if (active) gold else grey,
                active, if (index < 3) 1f else 1.6f) {
                channel = index
                filter = listOf(0, 1, 7, 2, 2)[index]
                query = ""
                drawPage()
            }.apply {
                if (active) {
                    val bar = box(gold, gold, radius = 3)
                    bar.setBounds(0, 0, dp(20), dp(4))
                    setCompoundDrawables(null, null, null, bar)
                    compoundDrawablePadding = dp(5)
                }
            }
        }
        channels.label("▾", 16, grey) { navigate(2) }
        val quick = page.row()
        val icons = listOf(R.drawable.cinema_play, R.drawable.cinema_library,
            R.drawable.cinema_star, R.drawable.cinema_heart)
        val colors = listOf(0xFF62DDFF, 0xFFFA71D9, 0xFFFF7942, 0xFFFF9BCC)
        listOf("黄豆原创", "新剧", "排行榜", "心愿榜").forEachIndexed { index, name ->
            quick.label(name, 13, Color.WHITE, true, if (index == 0) 1.3f else 1f) {
                navigate(2, listOf(0, 8, 6, 3)[index])
            }.apply {
                icon(icons[index])
                compoundDrawablesRelative[0]?.setTint(colors[index].toInt())
            }
        }
        val items = films.filter {
            when (filter) {
                1 -> !it.exclusive
                2 -> it.exclusive
                3 -> saved(it)
                4 -> viewed(it) != 0L
                5 -> prefs.getBoolean("like:" + it.name, false)
                7 -> it == Film.STARS || it == Film.FIELD
                else -> it.title.contains(query) || it.genre.contains(query)
            }
        }.let { when (filter) {
            4 -> it.sortedByDescending(::viewed)
            6 -> it.sortedByDescending { item -> popularity[item.ordinal] }
            8 -> it.reversed()
            else -> it
        } }
        if (tab == 1 && filter == 0 && query.isEmpty()) {
            page.addView(picture(R.drawable.cinema_promo).apply { setOnClickListener { navigate(2, 2) } }, -1, WRAP_CONTENT)
        } else if (tab == 0 && filter == 0) hero(Film.TIDE)
        page.label(when {
            query.isNotEmpty() -> "搜索结果 · " + query
            filter == 0 -> "精选推荐"
            else -> filters[filter]
        }, 18, bold = true).pad(0, 14)
        if (items.isEmpty()) page.label("暂无影片", tint = grey)
        items.chunked(2).forEach { pair ->
            val row = page.row()
            pair.forEach { item ->
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    pad(4, 4)
                    setOnClickListener { open(item) }
                }
                row.addView(card, LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f))
                val frame = FrameLayout(this)
                card.addView(frame, -1, WRAP_CONTENT)
                frame.addView(picture(item.cover), -1, WRAP_CONTENT)
                val badge = TextView(this).apply {
                    text = if (item.exclusive) "热播" else "原创"
                    textSize = 11f
                    setTextColor(Color.WHITE)
                    background = if (item.exclusive) box(0xFFFF1452.toInt(), 0xFFB9003D.toInt(), radius = 5) else box(0xB0202536.toInt(), 0xB0202536.toInt())
                    pad(8, 3)
                }
                frame.addView(badge, FrameLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT, Gravity.START).apply {
                    setMargins(0, 0, 0, 0)
                })
                val meta = LinearLayout(this).apply {
                    pad(6, 2)
                    background = box(0x66000000, 0xCC000000.toInt(), radius = 5)
                }
                meta.label("♨ " + popularity[item.ordinal] + "w", 10, bold = true)
                meta.label(if (!item.exclusive) "免费" else if (member == true) "已解锁" else "VIP专享",
                    10, gold, true, 1f).gravity = Gravity.END
                frame.addView(meta, FrameLayout.LayoutParams(-1, WRAP_CONTENT, Gravity.BOTTOM))
                card.label(item.title, 15, bold = true)
                val tags = card.row()
                item.genre.split(" · ").forEach { tag ->
                    tags.label(tag, 11, grey).apply {
                        pad(6, 2)
                        background = box(0xFF242426.toInt(), 0xFF242426.toInt(), radius = 4)
                        (layoutParams as LinearLayout.LayoutParams).marginEnd = dp(5)
                    }
                }
            }
            if (pair.size == 1) row.addView(Space(this), LinearLayout.LayoutParams(0, 1, 1f))
        }
    }

    private fun picture(resource: Int) = ImageView(this).apply {
        adjustViewBounds = true
        scaleType = ImageView.ScaleType.FIT_XY
        setImageResource(resource)
        background = box(black, black)
        clipToOutline = true
    }

    private fun open(item: Film) {
        film = item
        drawPage()
    }

    private fun hero(item: Film) {
        val frame = FrameLayout(this)
        page.addView(frame, LinearLayout.LayoutParams(-1, WRAP_CONTENT).apply { topMargin = dp(14) })
        frame.addView(picture(item.wide), -1, WRAP_CONTENT)
        val caption = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            pad(16, 10)
            background = GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(Color.TRANSPARENT, 0xEB080911.toInt())).apply {
                cornerRadius = dp(12).toFloat()
            }
        }
        caption.label(item.title, 24, bold = true)
        caption.label(item.description, 13, 0xFFECE4DB.toInt()).pad(0, 2)
        frame.addView(caption, FrameLayout.LayoutParams(-1, WRAP_CONTENT, Gravity.BOTTOM))
        frame.setOnClickListener { if (film == null) open(item) else watch(item) }
    }

    private fun profile() {
        val tools = page.row()
        tools.gravity = Gravity.END
        tools.label("", tint = Color.WHITE) { unavailable("消息") }.apply {
            icon(R.drawable.cinema_message)
            contentDescription = "消息"
            minWidth = dp(44)
        }
        tools.label("", tint = Color.WHITE) {
            AlertDialog.Builder(this).setTitle("设置")
                .setItems(arrayOf("刷新权益", "清空观看历史", "退出影院")) { _, which ->
                    when (which) {
                        0 -> refresh()
                        1 -> {
                            val editor = prefs.edit()
                            films.forEach { editor.remove("seen:" + it.name) }
                            editor.apply()
                            toast("观看历史已清空")
                        }
                        2 -> finish()
                    }
                }.show()
        }.apply { icon(R.drawable.cinema_settings); contentDescription = "设置"; minWidth = dp(36) }
        val user = page.row()
        user.pad(0, 10)
        user.addView(bean(62).apply {
            pad(9, 9)
            background = box(Color.BLACK, Color.BLACK, radius = 32).apply { setStroke(dp(1), Color.WHITE) }
        })
        val info = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; pad(14, 0) }
        user.addView(info, LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f))
        val accountId = profileData?.id ?: CinemaProfile.ID
        info.label(profileData?.name ?: CinemaProfile.NAME, 20, bold = true)
        user.label(status, 11, gold) { refresh() }.apply {
            pad(8, 4)
            contentDescription = "$status，刷新权益"
        }
        info.label("ID：$accountId   ⧉", 13, grey) {
            getSystemService(android.content.ClipboardManager::class.java)?.setPrimaryClip(
                android.content.ClipData.newPlainText("ID", accountId))
            toast("ID 已复制")
        }.apply { minHeight = dp(25); pad(0, 0) }

        val offers = page.row()
        offers.isBaselineAligned = false
        fun offer(name: String, desc: String, cta: String, image: Int, shade: Int, action: () -> Unit) {
            val tile = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = box(shade, 0xFF151419.toInt(), radius = 7).apply {
                    setStroke(dp(1), 0x665D513C)
                }
                pad(7, 5)
                setOnClickListener { action() }
            }
            offers.addView(tile, LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f).apply {
                setMargins(dp(2), dp(6), dp(2), dp(8))
            })
            tile.label(name, 12, 0xFFFFEAB6.toInt(), true).apply {
                pad(0, 0)
                val art = getDrawable(image)!!.mutate()
                art.setTint(gold)
                art.setBounds(0, 0, dp(18), dp(18))
                setCompoundDrawables(null, null, art, null)
            }
            tile.label(desc, 10, 0xFFE1CCAA.toInt()).pad(0, 4)
            tile.label(cta + "  ›", 10, gold).pad(0, 0)
        }
        offer("会员中心", if (member == true) status else "畅享精彩权益",
            if (member == true) "刷新权益" else "立即开通", R.drawable.cinema_crown, 0xFF483019.toInt()) { membership() }
        offer("金币钱包", "0", "充值享更多优惠", R.drawable.cinema_coin, 0xFF17322B.toInt()) { unavailable("金币钱包") }
        offer("邀请好友", "邀请好友一起看剧", "领金币奖励", R.drawable.cinema_gift, 0xFF49202B.toInt()) { unavailable("邀请好友") }

        if (!hidePromo) {
            val banner = FrameLayout(this)
            page.addView(banner, LinearLayout.LayoutParams(-1, WRAP_CONTENT).apply { topMargin = dp(8) })
            banner.addView(picture(R.drawable.cinema_offer).apply { setOnClickListener { membership() } }, -1, WRAP_CONTENT)
            banner.addView(TextView(this).apply {
                text = "×"
                textSize = 20f
                gravity = Gravity.CENTER
                contentDescription = "关闭活动"
                setTextColor(Color.WHITE)
                setOnClickListener { hidePromo = true; drawPage() }
            }, FrameLayout.LayoutParams(dp(32), dp(32), Gravity.END))
        }

        fun group(): LinearLayout = page.row().apply {
            background = box(0xFF211F1B.toInt(), 0xFF19191C.toInt(), radius = 8).apply {
                setStroke(dp(1), 0xFF303033.toInt())
            }
            (layoutParams as LinearLayout.LayoutParams).topMargin = dp(12)
            pad(4, 5)
        }
        val links = group()
        fun shortcut(title: String, icon: Int, index: Int) {
            links.label(title, 12, 0xFFDDDBD8.toInt(), weight = 1f) {
                if (index < 0) toast("暂无购买记录") else navigate(2, index)
            }.goldIcon(icon, true)
        }
        shortcut("观看历史", R.drawable.cinema_history, 4)
        shortcut("我的收藏", R.drawable.cinema_star, 3)
        shortcut("我的点赞", R.drawable.cinema_heart, 5)
        shortcut("我的购买", R.drawable.cinema_bag, -1)
        val social = group()
        listOf("品牌官网", "官方TG", "官方推推").forEachIndexed { i, title ->
            social.label(title, 12, weight = 1f) { unavailable(title) }
                .goldIcon(listOf(R.drawable.cinema_home, R.drawable.cinema_plane, R.drawable.cinema_message)[i])
        }
        val menu = listOf("帮助客服" to R.drawable.cinema_support, "黄豆游戏" to R.drawable.cinema_game,
            "账号凭证" to R.drawable.cinema_person, "填写邀请码" to R.drawable.cinema_gift,
            "填写兑换码" to R.drawable.cinema_ticket)
        menu.forEach { (title, image) ->
            val line = group()
            line.pad(16, 4)
            line.label(title, 14, 0xFFDEDEE1.toInt(), weight = 1f).apply {
                gravity = Gravity.CENTER_VERTICAL
                goldIcon(image)
                compoundDrawablePadding = dp(12)
            }
            line.label("›", 19, grey)
            line.setOnClickListener {
                if (title == "账号凭证") membership() else unavailable(title)
            }
        }
    }

    private fun detail(item: Film) {
        header("影片详情")
        hero(item)
        page.label(item.genre + "   /   原创短片   /   9 秒", 14, grey).pad(0, 16)
        val actions = page.row()
        val allowed = item.canWatch(member)
        actions.label(if (allowed) "立即播放" else "会员专享", 16, black, true, 1f) { watch(item) }.apply {
            background = box(gold, 0xFFFFE9BE.toInt(), radius = 24)
            icon(if (allowed) R.drawable.cinema_play else R.drawable.cinema_crown)
        }
        actions.label(if (saved(item)) "已收藏" else "收藏", 14, gold) {
            prefs.edit().putBoolean("fav:" + item.name, !saved(item)).apply()
            drawPage()
        }.apply { pad(14, 6); icon(R.drawable.cinema_star) }
        val likeKey = "like:" + item.name
        page.label(if (prefs.getBoolean(likeKey, false)) "已点赞" else "点赞", 14, gold) {
            prefs.edit().putBoolean(likeKey, !prefs.getBoolean(likeKey, false)).apply()
            drawPage()
        }.icon(R.drawable.cinema_heart)
        page.label("更多影片", 18, bold = true).pad(0, 16)
        films.filter { it != item }.forEach { next ->
            page.label(next.title + "　·　" + next.genre, 15, grey) { open(next) }
        }
    }

    private fun watch(item: Film) {
        if (!item.canWatch(member)) {
            AlertDialog.Builder(this).setTitle("黄金会员专享")
                .setMessage("当前账号 · $status\n请在个人主页刷新会员权益。")
                .setPositiveButton("个人主页") { _, _ -> navigate(5) }
                .setNegativeButton("返回", null).show()
            return
        }
        prefs.edit().putLong("seen:" + item.name, System.currentTimeMillis()).apply()
        val popup = Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
        val frame = FrameLayout(this)
        val video = VideoView(this)
        frame.addView(video, FrameLayout.LayoutParams(-1, -1, Gravity.CENTER))
        val close = TextView(this).apply {
            text = "‹  返回    " + item.title
            setTextColor(Color.WHITE)
            pad(20, 16)
            setOnClickListener { popup.dismiss() }
        }
        frame.addView(close, FrameLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT, Gravity.TOP))
        popup.setContentView(frame)
        popup.setOnDismissListener { video.stopPlayback(); player = null }
        player = popup
        popup.show()
        video.setMediaController(MediaController(this).also { it.setAnchorView(video) })
        video.setOnPreparedListener {
            if (item.exclusive && item.canWatch(member)) Training(this).setDone(Challenge.CINEMA, true)
        }
        video.setVideoURI(Uri.parse("android.resource://" + packageName + "/" + item.clip))
        video.setOnCompletionListener { popup.dismiss() }
        video.start()
    }

    override fun onStop() {
        player?.dismiss()
        super.onStop()
    }
}
