package com.wanfengyyds.muxue.ui

import android.app.Activity
import android.app.Dialog
import android.view.View
import android.view.ViewGroup

fun Dialog.sizePrompt(host: Activity) {
    val content = findViewById<ViewGroup>(android.R.id.content)?.getChildAt(0) ?: return
    val metrics = host.resources.displayMetrics
    val frame = host.window.decorView
    val width = minOf(((frame.width.takeIf { it > 0 } ?: metrics.widthPixels) * 0.9f).toInt(),
        (420 * metrics.density).toInt())
    val maxHeight = ((frame.height.takeIf { it > 0 } ?: metrics.heightPixels) * 0.84f).toInt()
    content.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
        View.MeasureSpec.makeMeasureSpec(maxHeight, View.MeasureSpec.AT_MOST))
    window?.setLayout(width, minOf(content.measuredHeight, maxHeight))
}
