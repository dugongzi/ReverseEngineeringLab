package com.wanfengyyds.muxue.pages.fragment1.viphook3;


import android.annotation.SuppressLint;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.wanfengyyds.muxue.R;
import com.wanfengyyds.muxue.databinding.ActivityVipHook3Binding;
import com.wanfengyyds.muxue.databinding.ActivityVipHookBinding;
import com.wanfengyyds.muxue.pages.fragment1.viphook.UserInfo;
import com.wanfengyyds.muxue.pages.fragment1.viphook.VipType;
import com.wanfengyyds.muxue.utils.ClickAnimate;
import com.wanfengyyds.muxue.utils.HttpService;
import com.wanfengyyds.muxue.utils.LogX;

import org.json.JSONObject;


public class VipHook3Activity extends AppCompatActivity {

    private ActivityVipHook3Binding binding; // 使用专属 Binding

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityVipHook3Binding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        String url = "https://www.yuque.com/api/docs/aggiz3nbsfvrm7go?include_contributors=true&include_like=true&include_hits=true&merge_dynamic_data=false&book_id=63341963";
        TextView vip2Status = binding.vip2Status;
        TextView vipType = binding.vipType;
        LinearLayout getStatus = binding.getStatus;


        getStatus.setOnClickListener(view -> {
            new ClickAnimate(view);
            new Thread(() -> {
                try {
                    String data = HttpService.doGet(url);
                    JSONObject jsonObject = new JSONObject(data);
                    String myData = jsonObject.getJSONObject("data").getString("description");
                    LogX.d(myData);
                    Gson gson = new Gson();
                    VipInfo vipJson = gson.fromJson(myData, VipInfo.class);
                    LogX.d(vipJson.getIsvip());
                    if (vipJson.getIsvip()) {
                        runOnUiThread(() -> {
                            vip2Status.setText("是会员");
                            vipType.setText("会员类型: " + (vipJson.getViptype() == 1 ? "普通会员" : "高级会员"));
                        });
                    } else {
                        runOnUiThread(() -> Toast.makeText(this, "不是会员", Toast.LENGTH_SHORT).show());
                    }
                } catch (Exception e) {
                    LogX.d(e);
                    runOnUiThread(() -> Toast.makeText(this, e.toString(), Toast.LENGTH_SHORT).show());
                }
            }).start();
        });

    }
}