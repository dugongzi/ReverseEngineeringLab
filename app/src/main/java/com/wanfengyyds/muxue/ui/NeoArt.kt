package com.wanfengyyds.muxue.ui

import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.view.View
import android.widget.TextView
import com.wanfengyyds.muxue.R
import com.wanfengyyds.muxue.catalog.Challenge

object NeoArt {
    fun tint(view: View, color: Int) {
        val layers = view.background.mutate() as LayerDrawable
        val face = layers.findDrawableByLayerId(R.id.neo_face) as GradientDrawable
        face.setColor(view.context.getColor(color))
    }

    fun applyTo(view: View, item: Challenge) {
        tint(view, item.color)
        if (view is TextView) {
            view.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, item.icon, 0)
        }
    }
}
