package com.wanfengyyds.muxue.pages.fragment1.screenshothook;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.wanfengyyds.muxue.R;
import com.wanfengyyds.muxue.databinding.ActivityScreenshotHookBinding;

public class ScreenshotHook extends AppCompatActivity {
    private ActivityScreenshotHookBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityScreenshotHookBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        TextView screenshotHookTip = binding.screenshotHookTip;
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE);
        boolean isSecure = (getWindow().getAttributes().flags & WindowManager.LayoutParams.FLAG_SECURE)
                == WindowManager.LayoutParams.FLAG_SECURE;
        if (!isSecure) {
            screenshotHookTip.setText("臭贝贝你怎么关闭了截屏保护啊");
            MediaPlayer mediaPlayer = MediaPlayer.create(this, R.raw.gift);
            mediaPlayer.start();
        }
    }
}