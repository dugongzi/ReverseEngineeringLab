package com.wanfengyyds.muxue.ui;

import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.view.View;
import com.wanfengyyds.muxue.catalog.Challenge;
import com.wanfengyyds.muxue.pages.fragment1.capture.CaptureSession;
import com.wanfengyyds.muxue.catalog.RequestTarget;
import com.wanfengyyds.muxue.pages.fragment1.capture.CaptureOverlay;

import com.wanfengyyds.muxue.R;
import com.wanfengyyds.muxue.ui.arena.TrainingViews;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public abstract class NeoActivity extends AppCompatActivity {
    @Override
    protected void onCreate(android.os.Bundle state) {
        SharedPreferences prefs = getSharedPreferences("appearance", MODE_PRIVATE);
        int mode = prefs.getInt("mode", AppCompatDelegate.MODE_NIGHT_UNSPECIFIED);
        if (mode != AppCompatDelegate.MODE_NIGHT_YES && mode != AppCompatDelegate.MODE_NIGHT_NO) {
            // Pin the current appearance once for first launch and legacy settings.
            int night = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
            mode = night == Configuration.UI_MODE_NIGHT_YES
                    ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO;
            prefs.edit().putInt("mode", mode).apply();
        }
        AppCompatDelegate.setDefaultNightMode(mode);
        super.onCreate(state);
        CaptureSession.INSTANCE.startOnce();
    }

    @Override
    public void setContentView(View content) {
        // Snapshot XML padding once so repeated inset dispatches never accumulate.
        int left = content.getPaddingLeft();
        int top = content.getPaddingTop();
        int right = content.getPaddingRight();
        int bottom = content.getPaddingBottom();

        ViewCompat.setOnApplyWindowInsetsListener(content, (view, insets) -> {
            Insets safe = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            view.setPadding(left + safe.left, top + safe.top,
                    right + safe.right, bottom + safe.bottom);
            return insets;
        });
        super.setContentView(content);
        Challenge item = Challenge.forActivity(getClass());
        if (item != null && item.getTarget() == RequestTarget.LOCAL && item.getRoute() != null) {
            new CaptureOverlay(this, item.getRoute());
        }
        View back = content.findViewById(R.id.neo_back);
        if (back != null) {
            if (item != null) {
                View header = content.findViewById(R.id.title);
                if (header == null) header = content.findViewById(R.id.art_header);
                NeoArt.INSTANCE.applyTo(header, item);
                TrainingViews.attach(content, item);
            }
            back.setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        }
        ViewCompat.requestApplyInsets(content);
    }
}
