package com.wanfengyyds.muxue.pages.fragment1.capture

data class CinemaProfile(val name: String, val id: String, val isVip: Boolean, val vipEndTime: Long) {

    companion object {
        const val NAME = "传奇机长"
        const val ID = "16704146"
    }
}
