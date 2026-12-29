package com.wanfengyyds.muxue.ui;

import android.view.View;

import com.wanfengyyds.muxue.R;
import com.wanfengyyds.muxue.pages.fragment1.Training;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public abstract class NeoActivity extends AppCompatActivity {
    @Override
    protected void onCreate(android.os.Bundle state) {
        AppCompatDelegate.setDefaultNightMode(getSharedPreferences("appearance", MODE_PRIVATE)
                .getInt("mode", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM));
        super.onCreate(state);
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
        View back = content.findViewById(R.id.neo_back);
        if (back != null) {
            if (back.getTag() != null) {
                int index = Integer.parseInt(back.getTag().toString());
                View header = content.findViewById(R.id.title);
                if (header == null) header = content.findViewById(R.id.art_header);
                NeoArt.INSTANCE.applyTo(header, index);
                new Training(this).attach(content, index);
            }
            back.setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());
        }
        ViewCompat.requestApplyInsets(content);
    }
}
