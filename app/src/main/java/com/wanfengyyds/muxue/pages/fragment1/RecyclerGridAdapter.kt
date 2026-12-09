package com.wanfengyyds.muxue.pages.fragment1

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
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

class RecyclerGridAdapter(private val items: List<String>, private val rootView: View) :
    RecyclerView.Adapter<RecyclerGridAdapter.ViewHolder>() {

    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val textView: TextView = view.findViewById(R.id.item_text)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_grid, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.textView.text = items[position]
        holder.itemView.setOnClickListener {
            ClickAnimate(it)

            when (items[position]) {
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
                        holder.itemView.context, "Clicked: ${items[position]}", Toast.LENGTH_LONG
                    ).show()
                }
            }


        }


    }

    override fun getItemCount(): Int = items.size
}