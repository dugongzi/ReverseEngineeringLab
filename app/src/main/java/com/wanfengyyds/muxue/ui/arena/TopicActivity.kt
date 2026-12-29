package com.wanfengyyds.muxue.ui.arena

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import com.wanfengyyds.muxue.catalog.Topic
import com.wanfengyyds.muxue.catalog.TopicRepository
import com.wanfengyyds.muxue.databinding.ActivityTopicBinding
import com.wanfengyyds.muxue.ui.NeoActivity

class TopicActivity : NeoActivity() {
    companion object {
        private const val EXTRA_TOPIC = "topic_id"
        fun open(context: Context, topic: Topic) {
            context.startActivity(Intent(context, TopicActivity::class.java).putExtra(EXTRA_TOPIC, topic.id))
        }
    }

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        val topic = TopicRepository.all.find { it.id == intent.getStringExtra(EXTRA_TOPIC) }
        if (topic == null) {
            finish()
            return
        }
        val ui = ActivityTopicBinding.inflate(layoutInflater)
        setContentView(ui.root)
        val rows = mutableListOf<Row>(Row.Collection(topic, detail = true))
        topic.guide?.let { guide ->
            ui.topicGuide.visibility = View.VISIBLE
            ui.topicGuide.setOnClickListener {
                if (supportFragmentManager.findFragmentByTag("topic-guide") == null) {
                    TopicGuideDialog.create(guide, topic.icon).show(supportFragmentManager, "topic-guide")
                }
            }
        }
        if (topic.tools.isNotEmpty()) {
            rows.add(Row.Heading("专题工具"))
            topic.tools.forEach { rows.add(Row.Tool(it)) }
        }
        rows.add(Row.Heading("训练关卡"))
        topic.challenges.forEach { rows.add(Row.Exercise(it, showTarget = topic.showTargets)) }
        adapter = CatalogAdapter(ui.topicList).also { it.display(rows) }
    }

    private var adapter: CatalogAdapter? = null

    override fun onResume() {
        super.onResume()
        adapter?.notifyDataSetChanged()
    }
}
