package com.wanfengyyds.muxue.ui.arena

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Window
import androidx.fragment.app.DialogFragment
import com.wanfengyyds.muxue.databinding.DialogTopicGuideBinding
import com.wanfengyyds.muxue.ui.sizePrompt

class TopicGuideDialog : DialogFragment() {
    companion object {
        fun create(text: Int, icon: Int) = TopicGuideDialog().apply {
            arguments = Bundle().apply {
                putInt("text", text)
                putInt("icon", icon)
            }
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val ui = DialogTopicGuideBinding.inflate(requireActivity().layoutInflater)
        ui.message.setText(requireArguments().getInt("text"))
        ui.illustration.setImageResource(requireArguments().getInt("icon"))
        ui.closeGuide.setOnClickListener { dismiss() }
        return Dialog(requireContext()).apply {
            requestWindowFeature(Window.FEATURE_NO_TITLE)
            setContentView(ui.root)
            window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        }
    }

    override fun onStart() {
        super.onStart()
        requireDialog().sizePrompt(requireActivity())
    }
}
