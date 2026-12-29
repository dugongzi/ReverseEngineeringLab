package com.wanfengyyds.muxue.ui

import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.view.View
import android.widget.TextView
import com.wanfengyyds.muxue.R

object NeoArt {
    private val stickers = intArrayOf(
        R.drawable.sticker_crown,
        R.drawable.sticker_update,
        R.drawable.sticker_camera,
        R.drawable.sticker_gem,
        R.drawable.sticker_wave,
        R.drawable.sticker_lock,
        R.drawable.sticker_shield,
        R.drawable.sticker_hash,
        R.drawable.sticker_medal,
        R.drawable.sticker_book,
        R.drawable.sticker_pin,
        R.drawable.sticker_chip
    )
    private val fills = intArrayOf(
        R.color.neo_pink,
        R.color.md_sky,
        R.color.neo_accent,
        R.color.neo_pink,
        R.color.md_sky,
        R.color.md_primaryContainer,
        R.color.md_primaryContainer,
        R.color.md_primaryContainer,
        R.color.neo_pink,
        R.color.md_secondaryContainer,
        R.color.md_secondaryContainer,
        R.color.md_secondaryContainer
    )

    fun applyTo(view: View, index: Int) {
        val layers = view.background.mutate() as LayerDrawable
        val face = layers.findDrawableByLayerId(R.id.neo_face) as GradientDrawable
        face.setColor(view.context.getColor(fills[index]))
        if (view is TextView && view !is NeoTile) {
            view.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, stickers[index], 0)
        }
    }

    fun sticker(index: Int) = stickers[index]
}
