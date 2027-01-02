package com.wanfengyyds.muxue.catalog

import android.app.Activity
import com.wanfengyyds.muxue.cinema.CinemaActivity
import com.wanfengyyds.muxue.pages.fragment1.capture.DemoRoute
import com.wanfengyyds.muxue.pages.fragment1.capture.AesResponseActivity
import com.wanfengyyds.muxue.R
import com.wanfengyyds.muxue.pages.fragment1.contactsactivity.ContactsActivity
import com.wanfengyyds.muxue.pages.fragment1.devicecode.DeviceCodeActivity
import com.wanfengyyds.muxue.pages.fragment1.encrypthook.EncyptHook
import com.wanfengyyds.muxue.pages.fragment1.envguard.EnvGuardActivity
import com.wanfengyyds.muxue.pages.fragment1.gpshook.GpsActivity
import com.wanfengyyds.muxue.pages.fragment1.hmachook.HmacHook
import com.wanfengyyds.muxue.pages.fragment1.md5shahook.Md5ShaHook
import com.wanfengyyds.muxue.pages.fragment1.nopcap.NoPCap
import com.wanfengyyds.muxue.pages.fragment1.screenshothook.ScreenshotHook
import com.wanfengyyds.muxue.pages.fragment1.signatureguard.SignatureGuardActivity
import com.wanfengyyds.muxue.pages.fragment1.soguard.SoGuardActivity
import com.wanfengyyds.muxue.pages.fragment1.updatehook.UpdateHookActivity
import com.wanfengyyds.muxue.pages.fragment1.viphook.VipHookActivity
import com.wanfengyyds.muxue.pages.fragment1.viphook2.VipHook2Activity
import com.wanfengyyds.muxue.pages.fragment1.viphook3.VipHook3Activity
import com.wanfengyyds.muxue.pages.fragment1.vmp.VmpActivity

enum class RequestTarget(val label: Int, val fill: Int) {
    LOCAL(R.string.target_local, R.color.md_secondaryContainer),
    EXTERNAL(R.string.target_external, R.color.md_peach)
}

enum class Challenge(
    val title: String,
    val destination: Class<out Activity>,
    val icon: Int,
    val color: Int,
    val target: RequestTarget? = null,
    val route: DemoRoute? = null,
    val immersive: Boolean = false
) {
    VIP("会员状态", VipHookActivity::class.java,
        R.drawable.sticker_crown, R.color.neo_pink),
    UPDATE("版本更新", UpdateHookActivity::class.java,
        R.drawable.sticker_update, R.color.md_peach),
    SCREENSHOT("截屏测试", ScreenshotHook::class.java,
        R.drawable.sticker_camera, R.color.md_peach),
    VIP_ADVANCED("会员进阶", VipHook2Activity::class.java,
        R.drawable.sticker_gem, R.color.neo_pink),
    NETWORK("抓包检测", NoPCap::class.java,
        R.drawable.sticker_wave, R.color.md_sky, RequestTarget.EXTERNAL),
    HLS("获取完整视频", com.wanfengyyds.muxue.cinema.HlsActivity::class.java,
        R.drawable.sticker_camera, R.color.md_sky, RequestTarget.LOCAL, DemoRoute.HLS, immersive = true),
    CINEMA("获取会员权益", CinemaActivity::class.java,
        R.drawable.sticker_crown, R.color.md_primaryContainer, RequestTarget.LOCAL, DemoRoute.CINEMA, immersive = true),
    AES_RESPONSE("AES 加密响应", AesResponseActivity::class.java,
        R.drawable.sticker_lock, R.color.md_secondaryContainer, RequestTarget.LOCAL, DemoRoute.AES),
    AES("AES 加密", EncyptHook::class.java,
        R.drawable.sticker_lock, R.color.md_primaryContainer),
    HMAC("HMAC", HmacHook::class.java,
        R.drawable.sticker_shield, R.color.md_primaryContainer),
    HASH("MD5 / SHA", Md5ShaHook::class.java,
        R.drawable.sticker_hash, R.color.md_primaryContainer),
    VIP_TYPE("会员类型", VipHook3Activity::class.java,
        R.drawable.sticker_medal, R.color.neo_pink, RequestTarget.EXTERNAL),
    CONTACTS("通讯录", ContactsActivity::class.java,
        R.drawable.sticker_book, R.color.md_secondaryContainer),
    GPS("定位测试", GpsActivity::class.java,
        R.drawable.sticker_pin, R.color.md_secondaryContainer),
    DEVICE("机器码识别", DeviceCodeActivity::class.java,
        R.drawable.sticker_chip, R.color.md_secondaryContainer),
    SO_GUARD("SO 层校验", SoGuardActivity::class.java,
        R.drawable.sticker_native, R.color.md_sky),
    ENV_GUARD("环境检测", EnvGuardActivity::class.java,
        R.drawable.sticker_radar, R.color.md_secondaryContainer),
    VMP("代码虚拟化", VmpActivity::class.java,
        R.drawable.sticker_vm, R.color.md_primaryContainer),
    SIGNATURE("签名校验", SignatureGuardActivity::class.java,
        R.drawable.sticker_seal, R.color.md_peach);

    companion object {
        val all = values().toList()
        private val byActivity = all.associateBy { it.destination }
        @JvmStatic fun forActivity(type: Class<out Activity>) = byActivity[type]
    }
}
