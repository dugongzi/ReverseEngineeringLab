package com.wanfengyyds.muxue.utils

import android.view.View
import androidx.core.view.HapticFeedbackConstantsCompat
import androidx.core.view.ViewCompat.performHapticFeedback

class ClickAnimate(id: View) {
    init {
        id.animate()
            .scaleX(0.9f)
            .scaleY(0.9f)
            .setDuration(100)
            .withEndAction {
                id.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(100)
                    .start()
            }
            .start()
        performHapticFeedback(id, HapticFeedbackConstantsCompat.CONTEXT_CLICK)
    }
}