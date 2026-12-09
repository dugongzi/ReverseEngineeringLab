package com.wanfengyyds.muxue.pages.fragment1.md5shahook;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Base64;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.wanfengyyds.muxue.databinding.ActivityMd5shaHookBinding;
import com.wanfengyyds.muxue.utils.LogX;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

public class Md5ShaHook extends AppCompatActivity {
    private ActivityMd5shaHookBinding binding;
    private static final String TEST_DATA = "Hello, Digest!";

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMd5shaHookBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        TextView md5ShaTestText = binding.md5ShaTestText;
        binding.md5ShaTest.setOnClickListener(v -> {
            try {
                // 1. 测试MD5
                String md5 = generateDigest("MD5");
                // 2. 测试SHA-1
                String sha1 = generateDigest("SHA-1");
                // 3. 测试SHA-256
                String sha256 = generateDigest("SHA-256");
                Toast.makeText(this, "摘要生成成功", Toast.LENGTH_SHORT).show();

                md5ShaTestText.setText("MD5:" + md5 + "\nSHA1:" + sha1 + "\nSHA256:" + sha256);
            } catch (Exception e) {
                Toast.makeText(this, "摘要生成失败: " + e.getMessage(), Toast.LENGTH_LONG).show();
                LogX.d(e);
            }
        });
    }

    private String generateDigest(String algorithm) throws Exception {
        // 1. 获取摘要算法实例
        MessageDigest digest = MessageDigest.getInstance(algorithm);

        // 2. 计算摘要
        byte[] hashBytes = digest.digest(Md5ShaHook.TEST_DATA.getBytes(StandardCharsets.UTF_8));

        // 3. 转换为Base64字符串
        return Base64.encodeToString(hashBytes, Base64.NO_WRAP);
    }
}