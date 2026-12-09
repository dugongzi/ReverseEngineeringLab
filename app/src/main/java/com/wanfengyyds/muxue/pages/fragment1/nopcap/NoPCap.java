package com.wanfengyyds.muxue.pages.fragment1.nopcap;

import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.wanfengyyds.muxue.databinding.ActivityNopcapBinding;
import com.wanfengyyds.muxue.utils.ClickAnimate;
import com.wanfengyyds.muxue.utils.HttpService;

public class NoPCap extends AppCompatActivity {

    private ActivityNopcapBinding binding; // 使用专属 Binding

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityNopcapBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        LinearLayout sendPacket = binding.sendPacket;
        sendPacket.setOnClickListener(view -> {

            new ClickAnimate(view);
            new Thread(() -> {
                try {
                    String result = HttpService.doGet("https://www.baidu.com");
                    runOnUiThread(() ->
                            Toast.makeText(getApplicationContext(),
                                    result.substring(0, 30) + "...",
                                    Toast.LENGTH_SHORT).show());
                } catch (Exception e) {
                    runOnUiThread(() ->
                            Toast.makeText(getApplicationContext(),
                                    "错误: " + e.getMessage(),
                                    Toast.LENGTH_SHORT).show());
                }
            }).start();


        });
    }
}