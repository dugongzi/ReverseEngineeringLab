package com.wanfengyyds.muxue.ui

import android.content.Context
import com.wanfengyyds.muxue.catalog.Challenge
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import androidx.appcompat.widget.AppCompatTextView

class NeoTile(context: Context, attrs: AttributeSet) : AppCompatTextView(context, attrs) {
    private val dp = resources.displayMetrics.density
    private val dots = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = currentTextColor
        alpha = 68
    }
    private var sticker: android.graphics.drawable.Drawable? = null

    init {
        gravity = android.view.Gravity.START or android.view.Gravity.BOTTOM
        setPadding(paddingLeft, (66 * dp).toInt(), paddingRight, paddingBottom)
        setLineSpacing(3 * dp, 1f)
    }

    fun bind(item: Challenge, badge: String) {
        val label = item.title
        text = android.text.SpannableString("$badge\n$label").apply {
            setSpan(android.text.style.RelativeSizeSpan(0.70f), 0, badge.length, 0)
        }
        NeoArt.tint(this, item.color)
        sticker = context.getDrawable(item.icon)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.save()
        canvas.scale(dp, dp)
        val end = width / dp - 20f
        for (row in 0..3) {
            for (column in 0..5) {
                val x = end - column * 7
                if (x > 67) canvas.drawCircle(x, 18f + row * 7, 1.6f, dots)
            }
        }
        sticker?.setBounds(10, 8, 62, 60)
        sticker?.draw(canvas)
        canvas.restore()
    }
}
