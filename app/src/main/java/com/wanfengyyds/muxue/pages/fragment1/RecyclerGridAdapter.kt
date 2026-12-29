package com.wanfengyyds.muxue.pages.fragment1

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.wanfengyyds.muxue.ui.NeoTile
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.wanfengyyds.muxue.R
import com.wanfengyyds.muxue.databinding.ActivityVipHook2Binding
import com.wanfengyyds.muxue.pages.fragment1.contactsactivity.ContactsActivity
import com.wanfengyyds.muxue.pages.fragment1.devicecode.DeviceCodeActivity
import com.wanfengyyds.muxue.pages.fragment1.encrypthook.EncyptHook
import com.wanfengyyds.muxue.pages.fragment1.gpshook.GpsActivity
import com.wanfengyyds.muxue.pages.fragment1.hmachook.HmacHook
import com.wanfengyyds.muxue.pages.fragment1.md5shahook.Md5ShaHook
import com.wanfengyyds.muxue.pages.fragment1.nopcap.NoPCap
import com.wanfengyyds.muxue.pages.fragment1.screenshothook.ScreenshotHook
import com.wanfengyyds.muxue.pages.fragment1.updatehook.UpdateHookActivity
import com.wanfengyyds.muxue.pages.fragment1.viphook.VipHookActivity
import com.wanfengyyds.muxue.pages.fragment1.viphook2.VipHook2Activity
import com.wanfengyyds.muxue.pages.fragment1.viphook3.VipHook3Activity
import com.wanfengyyds.muxue.utils.ClickAnimate
import kotlin.jvm.java

class RecyclerGridAdapter(private val items: List<String>, private val rootView: View, private val home: Boolean) :
    RecyclerView.Adapter<RecyclerGridAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view)

    override fun getItemViewType(position: Int) = if (home && position == 0) R.layout.neo_home else R.layout.item_grid

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(viewType, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, adapterPosition: Int) {
        val training = Training(rootView.context)
        if (home && adapterPosition == 0) {
            training.render(holder.itemView)
            val last = training.recent().firstOrNull()
            val banner = holder.itemView.findViewById<android.widget.TextView>(R.id.continue_training)
            banner.text = if (last == null) banner.context.getString(R.string.neo_home)
                else "继续训练\n" + Features.titles[Features.list.indexOf(last)]
            banner.setOnClickListener {
                if (last != null) open(last)
                else holder.itemView.findViewById<View>(R.id.show_all).performClick()
            }
            holder.itemView.findViewById<android.widget.TextView>(R.id.home_section)
                .setText(if (training.recent().isEmpty()) R.string.neo_pick else R.string.training_recent)
            holder.itemView.findViewById<View>(R.id.show_all).setOnClickListener {
                rootView.rootView.findViewById<androidx.viewpager.widget.ViewPager>(R.id.view_pager).currentItem = 1
            }
            return
        }
        val position = if (home) adapterPosition - 1 else adapterPosition
        val item = items[position]
        val index = Features.list.indexOf(item)
        val category = Features.groups[Features.categories[index]] +
                (if (training.favorite(index)) " ★" else "") +
                (if (training.done(index)) " ✓" else "")
        (holder.itemView as NeoTile).bind(Features.titles[index], category, index)
        holder.itemView.setOnClickListener {
            ClickAnimate(it)

            open(item)
        }
    }

    private fun open(item: String) {
        when (item) {
            "VipHook" -> {
                val intent = Intent(rootView.context, VipHookActivity::class.java)
                rootView.context.startActivity(intent)
            }

            "UpdateHook" -> {
                val intent = Intent(rootView.context, UpdateHookActivity::class.java)
                rootView.context.startActivity(intent)
            }

            "ScreenshotHook" -> {
                val intent = Intent(rootView.context, ScreenshotHook::class.java)
                rootView.context.startActivity(intent)
            }

            "VipHook2" -> {
                val intent = Intent(rootView.context, VipHook2Activity::class.java)
                rootView.context.startActivity(intent)
            }

            "抓包检测" -> {
                val intent = Intent(rootView.context, NoPCap::class.java)
                rootView.context.startActivity(intent)

            }

            "加密hook" -> {
                val intent = Intent(rootView.context, EncyptHook::class.java)
                rootView.context.startActivity(intent)
            }

            "HmacHook" -> {
                val intent = Intent(rootView.context, HmacHook::class.java)
                rootView.context.startActivity(intent)
            }

            "Md5ShaHook" -> {
                val intent = Intent(rootView.context, Md5ShaHook::class.java)
                rootView.context.startActivity(intent)
            }

            "VipHook3" -> {
                val intent = Intent(rootView.context, VipHook3Activity::class.java)
                rootView.context.startActivity(intent)
            }

            "通讯录测试" -> {
                val intent = Intent(rootView.context, ContactsActivity::class.java)
                rootView.context.startActivity(intent)
            }

            "定位测试" -> {
                val intent = Intent(rootView.context, GpsActivity::class.java)
                rootView.context.startActivity(intent)
            }

            "机器码识别功能测试" -> {
                val intent = Intent(rootView.context, DeviceCodeActivity::class.java)
                rootView.context.startActivity(intent)
            }
            else -> {
                Toast.makeText(
                    rootView.context, "Clicked: $item", Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    override fun getItemCount(): Int = items.size + if (home) 1 else 0
}
