package com.wanfengyyds.muxue.pages.fragment1.encrypthook;

import android.annotation.SuppressLint;
import android.os.Build;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.wanfengyyds.muxue.databinding.ActivityEncryptHookBinding;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

public class EncyptHook extends AppCompatActivity {
    private ActivityEncryptHookBinding binding;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityEncryptHookBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        LinearLayout decryptTest = binding.decryptTest;
        LinearLayout encryptTest = binding.encryptTest;
        decryptTest.setOnClickListener(v -> {
            try {
                String decryptedText = "fgsBEkNep8G3dQj+5LkXqA=="; // Base64 密文
                String decryptedText_val = decryptAES(decryptedText);
                Toast.makeText(this, decryptedText_val, Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

        });
        encryptTest.setOnClickListener(v -> {
            try {
                String plainText = "hello world";
                String encryptedText = encryptAES(plainText);
                Toast.makeText(this, encryptedText, Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }


    private String encryptAES(String plainText) throws Exception {
        // 使用与解密相同的密钥和IV
        String key = "abcdef1234567890";
        String iv = "abcdee1234567890";

        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        SecretKeySpec keySpec = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "AES");
        IvParameterSpec ivSpec = new IvParameterSpec(iv.getBytes(StandardCharsets.UTF_8));

        cipher.init(Cipher.ENCRYPT_MODE, keySpec, ivSpec);
        byte[] encrypted = cipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));

        // 返回Base64编码结果
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            return Base64.getEncoder().encodeToString(encrypted);
        } else {
            return android.util.Base64.encodeToString(encrypted, android.util.Base64.DEFAULT);
        }
    }

    private String decryptAES(String encryptedText) throws Exception {
        String key = "1234567890abcdef";
        String iv = "1234567890abcdee";
        // Base64解码
        byte[] encryptedBytes;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            encryptedBytes = Base64.getDecoder().decode(encryptedText);
        } else {
            encryptedBytes = android.util.Base64.decode(encryptedText, android.util.Base64.DEFAULT);
        }

        // 初始化Cipher
        Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
        SecretKeySpec keySpec = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "AES");
        IvParameterSpec ivSpec = new IvParameterSpec(iv.getBytes(StandardCharsets.UTF_8));

        // 解密处理
        cipher.init(Cipher.DECRYPT_MODE, keySpec, ivSpec);
        byte[] decryptedBytes = cipher.doFinal(encryptedBytes);

        // 返回原始字符串
        return new String(decryptedBytes, StandardCharsets.UTF_8);
    }
}