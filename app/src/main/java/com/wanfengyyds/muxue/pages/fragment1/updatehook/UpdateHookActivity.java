package com.wanfengyyds.muxue.pages.fragment1.updatehook;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.wanfengyyds.muxue.databinding.ActivityUpdateHookBinding;
import com.wanfengyyds.muxue.utils.ClickAnimate;

public class UpdateHookActivity extends AppCompatActivity {
    private ActivityUpdateHookBinding binding;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityUpdateHookBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        TextView checkVersion = binding.checkVersion;
        TextView versionText = binding.versionText;
        VersionInfo versionInfo = new VersionInfo(this);
        versionInfo.setVersionCode(versionInfo.getVersionCode());
        versionText.setText("当前版本:" + versionInfo.getVersionCode());
        checkVersion.setOnClickListener(v -> {
            new ClickAnimate(v);
            if (!versionInfo.checkVersionCode()) {
                Toast.makeText(this, "臭贝贝改版本号被我发现了?", Toast.LENGTH_SHORT).show();
                return;
            }
            if (versionInfo.getVersionCode() < 3) {
                Toast.makeText(this, "检测到新版本", Toast.LENGTH_SHORT).show();
                return;
            }
            Toast.makeText(this, "当前已是最新版本", Toast.LENGTH_SHORT).show();
        });

    }
}