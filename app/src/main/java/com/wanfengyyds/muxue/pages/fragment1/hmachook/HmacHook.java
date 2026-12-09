package com.wanfengyyds.muxue.pages.fragment1.hmachook;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Base64;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.wanfengyyds.muxue.databinding.ActivityHmacHookBinding;
import com.wanfengyyds.muxue.utils.LogX;

import java.nio.charset.StandardCharsets;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

public class HmacHook extends AppCompatActivity {
    private ActivityHmacHookBinding binding;

    // 测试用的密钥和原始数据
    private static final String SECRET_KEY = "mySecretKey12345";
    private static final String ORIGINAL_DATA = "Hello, HMAC!";

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHmacHookBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());


        // HMAC测试按钮
        binding.hmacTest.setOnClickListener(v -> {
            try {
                // 1. 生成HMAC
                String hmacSha256 = generateHmacSha256(ORIGINAL_DATA, SECRET_KEY);

                // 2. 验证HMAC
                boolean isValid = verifyHmac(ORIGINAL_DATA, SECRET_KEY, hmacSha256);
                Toast.makeText(
                        this,
                        isValid ? "验证成功" : "验证失败",
                        Toast.LENGTH_SHORT
                ).show();

            } catch (Exception e) {
                Toast.makeText(this, "HMAC生成失败: " + e.getMessage(), Toast.LENGTH_LONG).show();
                LogX.d(e);
            }
        });
    }


    private String generateHmacSha256(String data, String key) throws Exception {
        // 1. 创建SecretKeySpec
        SecretKeySpec secretKey = new SecretKeySpec(
                key.getBytes(StandardCharsets.UTF_8),
                "HmacSHA256"
        );

        // 2. 初始化Mac实例
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(secretKey);

        // 3. 计算HMAC
        byte[] hmacBytes = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));

        // 4. 返回Base64编码结果
        return Base64.encodeToString(hmacBytes, Base64.NO_WRAP);
    }

    private boolean verifyHmac(String data, String key, String hmac) throws Exception {
        String newHmac = generateHmacSha256(data, key);
        return newHmac.equals(hmac);
    }
}