package com.wanfengyyds.muxue.ui.arena

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager.widget.ViewPager
import com.wanfengyyds.muxue.R
import com.wanfengyyds.muxue.catalog.TopicRepository
import com.wanfengyyds.muxue.catalog.Training

class HomeFragment : Fragment(R.layout.fragment_home) {
    private var adapter: CatalogAdapter? = null

    override fun onViewCreated(view: View, state: Bundle?) {
        adapter = CatalogAdapter(view as RecyclerView)
    }

    override fun onResume() {
        super.onResume()
        val training = Training(requireContext())
        val recent = training.recent().take(2)
        val rows = mutableListOf<Row>()
        rows.add(Row.Overview(recent.firstOrNull()) {
            requireActivity().findViewById<ViewPager>(R.id.view_pager).currentItem = 1
        })
        if (recent.isNotEmpty()) {
            recent.forEach { rows.add(Row.Exercise(it)) }
            rows.add(Row.Heading(getString(R.string.recommended_topics)))
        }
        TopicRepository.all.sortedBy { it.challenges.all(training::done) }
            .take(3).forEach { rows.add(Row.Collection(it)) }
        adapter?.display(rows)
    }

    override fun onDestroyView() {
        adapter = null
        super.onDestroyView()
    }
}
