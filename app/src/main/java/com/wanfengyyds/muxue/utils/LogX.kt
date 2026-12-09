package com.wanfengyyds.muxue.utils

import android.util.Log

object LogX {
    @JvmStatic
    fun d(vararg msg: Any?) {
        Log.d("ReverseDemo", msg.joinToString())
    }

}