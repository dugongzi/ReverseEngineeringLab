package com.wanfengyyds.muxue.catalog

import android.app.Activity
import com.wanfengyyds.muxue.R
import com.wanfengyyds.muxue.pages.fragment1.capture.CaptureActivity

data class TopicTool(val title: String, val icon: Int, val destination: Class<out Activity>)

data class Topic(
    val id: String,
    val title: String,
    val description: String,
    val icon: Int,
    val color: Int,
    val challenges: List<Challenge>,
    val tools: List<TopicTool> = emptyList(),
    val showTargets: Boolean = false,
    val guide: Int? = null
)

object TopicRepository {
    val all = listOf(
        Topic("member", "会员专题", "会员状态、等级与权益", R.drawable.sticker_crown, R.color.neo_pink,
            listOf(Challenge.VIP, Challenge.VIP_ADVANCED, Challenge.VIP_TYPE)),
        Topic("network", "抓包专题", "网络请求与响应", R.drawable.sticker_wave, R.color.md_sky,
            listOf(Challenge.AES_RESPONSE, Challenge.CINEMA, Challenge.HLS, Challenge.NETWORK, Challenge.VIP_TYPE),
            listOf(TopicTool("本地 HTTP 服务", R.drawable.sticker_wave, CaptureActivity::class.java)),
            showTargets = true, guide = R.string.capture_guide),
        Topic("crypto", "加密专题", "加密、消息认证与摘要", R.drawable.sticker_lock, R.color.md_primaryContainer,
            listOf(Challenge.AES, Challenge.HMAC, Challenge.HASH)),
        Topic("system", "系统专题", "截屏与版本更新", R.drawable.sticker_update, R.color.md_peach,
            listOf(Challenge.SCREENSHOT, Challenge.UPDATE)),
        Topic("device", "设备专题", "通讯录、定位与设备标识", R.drawable.sticker_chip, R.color.md_secondaryContainer,
            listOf(Challenge.CONTACTS, Challenge.GPS, Challenge.DEVICE)),
        Topic("protect", "加固对抗", "SO 校验、环境检测、代码虚拟化与签名校验", R.drawable.sticker_native, R.color.md_primaryContainer,
            listOf(Challenge.SO_GUARD, Challenge.ENV_GUARD, Challenge.VMP, Challenge.SIGNATURE))
    )

    fun topicsFor(item: Challenge) = all.filter { item in it.challenges }

    fun matches(item: Challenge, query: String): Boolean =
        item.title.contains(query, true) || item.name.contains(query, true) ||
            topicsFor(item).any { it.title.contains(query, true) }

    fun search(query: String) = all.filter { topic ->
        topic.title.contains(query, true) || topic.description.contains(query, true) ||
            topic.tools.any { it.title.contains(query, true) } ||
            topic.challenges.any { it.title.contains(query, true) || it.name.contains(query, true) }
    }
}
