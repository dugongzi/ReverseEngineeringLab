package com.wanfengyyds.muxue.pages.fragment1.viphook2;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.wanfengyyds.muxue.databinding.ActivityVipHook2Binding;

import org.json.JSONException;

public class VipHook2Activity extends AppCompatActivity {

    private ActivityVipHook2Binding binding; // 使用专属 Binding

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityVipHook2Binding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        TextView vip2Status = binding.vip2Status;
        try {
            VipHook2Utils vipHook2Utils = new VipHook2Utils("eyd2aXAnOifpnZ7kvJrlkZgnfQ==");
            vip2Status.setText(vipHook2Utils.parseVipData());
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
    }
}