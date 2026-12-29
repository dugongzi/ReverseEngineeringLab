package com.wanfengyyds.muxue.ui.arena

import android.view.HapticFeedbackConstants
import android.view.View
import android.widget.CheckBox
import android.widget.ProgressBar
import android.widget.TextView
import com.wanfengyyds.muxue.R
import com.wanfengyyds.muxue.catalog.Challenge
import com.wanfengyyds.muxue.catalog.Training

object TrainingViews {
    @JvmStatic fun attach(root: View, item: Challenge) {
        val training = Training(root.context)
        training.visit(item)
        root.findViewById<CheckBox>(R.id.training_star).apply {
            isChecked = training.favorite(item)
            setOnCheckedChangeListener { _, checked -> training.setFavorite(item, checked) }
        }
        root.findViewById<CheckBox>(R.id.training_done).apply {
            isChecked = training.done(item)
            setOnCheckedChangeListener { _, checked ->
                training.setDone(item, checked)
                if (checked) {
                    performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
                    animate().scaleX(1.08f).scaleY(1.08f).setDuration(110).withEndAction {
                        animate().scaleX(1f).scaleY(1f).setDuration(130)
                    }
                }
            }
        }
    }

    @JvmStatic fun render(root: View): Int {
        val training = Training(root.context)
        val total = Challenge.all.size
        val done = Challenge.all.count(training::done)
        root.findViewById<TextView>(R.id.training_summary).text = root.resources.getString(
            R.string.training_summary, done, total, Challenge.all.count(training::favorite))
        root.findViewById<ProgressBar>(R.id.training_progress).apply {
            max = total
            setProgress(done, true)
        }
        val badges = training.achievements()
        root.findViewById<TextView>(R.id.training_badges)?.text =
            badges.joinToString("\n") { (label, earned) -> (if (earned) "★  " else "☆  ") + label }
        return badges.count { it.second }
    }
}
