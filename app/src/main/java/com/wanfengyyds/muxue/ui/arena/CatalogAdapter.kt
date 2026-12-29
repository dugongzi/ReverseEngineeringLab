package com.wanfengyyds.muxue.ui.arena

import android.content.Intent
import android.graphics.drawable.GradientDrawable
import androidx.core.view.isVisible
import com.wanfengyyds.muxue.catalog.RequestTarget
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.wanfengyyds.muxue.R
import com.wanfengyyds.muxue.catalog.Challenge
import com.wanfengyyds.muxue.catalog.Topic
import com.wanfengyyds.muxue.catalog.TopicTool
import com.wanfengyyds.muxue.catalog.Training
import com.wanfengyyds.muxue.databinding.ItemTopicBinding
import com.wanfengyyds.muxue.ui.NeoArt
import com.wanfengyyds.muxue.ui.NeoTile
import com.wanfengyyds.muxue.utils.ClickAnimate

sealed class Row(val layout: Int) {
    class Overview(val last: Challenge?, val browse: () -> Unit) : Row(R.layout.neo_home)
    class Heading(val label: String) : Row(R.layout.item_section)
    class Collection(val topic: Topic, val detail: Boolean = false) : Row(R.layout.item_topic)
    class Exercise(val item: Challenge, val showTarget: Boolean = false) : Row(R.layout.item_grid)
    class Tool(val tool: TopicTool) : Row(R.layout.item_tool)
}

class CatalogAdapter(list: RecyclerView) : RecyclerView.Adapter<CatalogAdapter.Holder>() {
    class Holder(view: View) : RecyclerView.ViewHolder(view)

    private val training = Training(list.context)
    private var rows = emptyList<Row>()

    init {
        val grid = GridLayoutManager(list.context, 2)
        grid.spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
            override fun getSpanSize(position: Int): Int =
                if (rows[position] is Row.Exercise) 1 else 2
        }
        list.layoutManager = grid
        list.adapter = this
    }

    fun display(content: List<Row>) {
        rows = content
        notifyDataSetChanged()
    }

    override fun getItemCount() = rows.size
    override fun getItemViewType(position: Int) = rows[position].layout
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        Holder(LayoutInflater.from(parent.context).inflate(viewType, parent, false))

    private fun View.bindTarget(target: RequestTarget?) {
        val tag = findViewById<TextView>(R.id.target_badge)
        tag.isVisible = target != null
        if (target != null) {
            tag.setText(target.label)
            (tag.background.mutate() as GradientDrawable).setColor(context.getColor(target.fill))
        }
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val view = holder.itemView
        val context = view.context
        when (val row = rows[position]) {
            is Row.Heading -> (view as TextView).text = row.label
            is Row.Overview -> {
                TrainingViews.render(view)
                val banner = view.findViewById<TextView>(R.id.continue_training)
                val last = row.last
                banner.text = if (last == null) context.getString(R.string.neo_home)
                    else "继续训练\n" + last.title
                banner.setOnClickListener {
                    if (last == null) row.browse()
                    else context.startActivity(Intent(context, last.destination))
                }
                view.findViewById<View>(R.id.show_all).setOnClickListener { row.browse() }
                view.findViewById<TextView>(R.id.home_section).setText(
                    if (last == null) R.string.recommended_topics else R.string.training_recent)
            }
            is Row.Collection -> {
                val topic = row.topic
                val card = ItemTopicBinding.bind(view)
                NeoArt.tint(view, topic.color)
                card.topicIcon.setImageResource(topic.icon)
                card.topicName.text = topic.title
                card.topicDescription.text = topic.description
                val count = topic.challenges.count(training::done)
                val total = topic.challenges.size
                card.topicProgress.max = total
                card.topicProgress.progress = count
                card.topicScore.text = "$count / $total" + if (row.detail) "" else "  →"
                view.setOnClickListener(null)
                view.isClickable = !row.detail
                if (!row.detail) view.setOnClickListener {
                    ClickAnimate(it)
                    TopicActivity.open(context, topic)
                }
            }
            is Row.Exercise -> {
                view.bindTarget(if (row.showTarget) row.item.target else null)
                val item = row.item
                val state = (if (item.immersive) "实战篇 · " else "") +
                    (if (training.done(item)) "✓ 已完成" else "未完成")
                view.findViewById<NeoTile>(R.id.item_text).bind(item, state + if (training.favorite(item)) "   ★" else "")
                view.setOnLongClickListener(null)
                view.isLongClickable = item.immersive
                if (item.immersive) view.setOnLongClickListener {
                    val choices = arrayOf("收藏关卡", "标记完成")
                    val checked = booleanArrayOf(training.favorite(item), training.done(item))
                    AlertDialog.Builder(context).setTitle(item.title)
                        .setMultiChoiceItems(choices, checked) { _, which, value ->
                            if (which == 0) training.setFavorite(item, value) else training.setDone(item, value)
                        }
                        .setPositiveButton(android.R.string.ok, null)
                        .setOnDismissListener { notifyDataSetChanged() }
                        .show()
                    true
                }
                view.setOnClickListener {
                    ClickAnimate(it)
                    context.startActivity(Intent(context, item.destination))
                }
            }
            is Row.Tool -> {
                (view as TextView).text = row.tool.title
                view.setCompoundDrawablesRelativeWithIntrinsicBounds(row.tool.icon, 0, 0, 0)
                view.setOnClickListener { context.startActivity(Intent(context, row.tool.destination)) }
            }
        }
    }
}
