package com.wanfengyyds.muxue.ui.arena

import android.os.Bundle
import android.view.View
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import com.google.android.material.tabs.TabLayout
import com.wanfengyyds.muxue.R
import com.wanfengyyds.muxue.catalog.Challenge
import com.wanfengyyds.muxue.catalog.TopicRepository
import com.wanfengyyds.muxue.catalog.Training
import com.wanfengyyds.muxue.databinding.FragmentArenaBinding

class ArenaFragment : Fragment(R.layout.fragment_arena) {
    private enum class Mode(val label: String) {
        TOPICS("专题"), ALL("全部关卡"), FAVORITES("收藏"), DONE("已完成")
    }

    private var mode = Mode.TOPICS
    private var refresh: (() -> Unit)? = null

    override fun onViewCreated(view: View, state: Bundle?) {
        val ui = FragmentArenaBinding.bind(view)
        val adapter = CatalogAdapter(ui.catalog)
        val training = Training(requireContext())
        state?.getString("mode")?.let { mode = Mode.valueOf(it) }

        fun render() {
            val query = ui.search.text.toString().trim()
            val rows = mutableListOf<Row>()
            if (mode == Mode.TOPICS) {
                TopicRepository.search(query).forEach { rows.add(Row.Collection(it)) }
            }
            if (mode != Mode.TOPICS || query.isNotEmpty()) {
                val results = Challenge.all.filter {
                    val included = when (mode) {
                        Mode.FAVORITES -> training.favorite(it)
                        Mode.DONE -> training.done(it)
                        else -> true
                    }
                    included && TopicRepository.matches(it, query)
                }
                if (mode == Mode.TOPICS && results.isNotEmpty()) rows.add(Row.Heading("相关关卡"))
                results.forEach { rows.add(Row.Exercise(it)) }
            }
            adapter.display(rows)
            ui.empty.visibility = if (rows.isEmpty()) View.VISIBLE else View.GONE
            ui.empty.text = when {
                query.isNotEmpty() -> getString(R.string.neo_empty)
                mode == Mode.FAVORITES -> "还没有收藏，进入关卡即可收藏"
                else -> "还没有完成记录"
            }
        }

        Mode.values().forEach {
            ui.modes.addTab(ui.modes.newTab().setText(it.label).setTag(it), it == mode)
        }
        ui.modes.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                mode = tab.tag as Mode
                render()
                ui.catalog.scrollToPosition(0)
            }
            override fun onTabUnselected(tab: TabLayout.Tab) = Unit
            override fun onTabReselected(tab: TabLayout.Tab) = ui.catalog.scrollToPosition(0)
        })
        ui.search.doAfterTextChanged {
            render()
            ui.catalog.scrollToPosition(0)
        }
        refresh = ::render
        render()
    }

    override fun onResume() {
        super.onResume()
        refresh?.invoke()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("mode", mode.name)
    }

    override fun onDestroyView() {
        refresh = null
        super.onDestroyView()
    }
}
