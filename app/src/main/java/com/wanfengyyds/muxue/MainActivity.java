package com.wanfengyyds.muxue;


import android.os.Bundle;
import com.wanfengyyds.muxue.pages.fragment1.capture.CaptureSession;
import android.widget.TextView;
import com.wanfengyyds.muxue.update.UpdatePrompt;

import com.wanfengyyds.muxue.ui.NeoActivity;
import androidx.viewpager.widget.ViewPager;

import com.google.android.material.tabs.TabLayout;
import com.wanfengyyds.muxue.databinding.ActivityMainBinding;
import com.wanfengyyds.muxue.ui.main.SectionsPagerAdapter;
import com.wanfengyyds.muxue.utils.ApkTools;
import com.wanfengyyds.muxue.utils.LogX;

public class MainActivity extends NeoActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onDestroy() {
        if (isTaskRoot() && isFinishing()) CaptureSession.INSTANCE.endSession();
        super.onDestroy();
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        new UpdatePrompt(this);
        SectionsPagerAdapter sectionsPagerAdapter = new SectionsPagerAdapter(this, getSupportFragmentManager());
        ViewPager viewPager = binding.viewPager;
        viewPager.setAdapter(sectionsPagerAdapter);
        TabLayout tabs = binding.tabs;
        tabs.setupWithViewPager(viewPager);
        int[] icons = {R.drawable.nav_home, R.drawable.nav_target, R.drawable.nav_profile};
        for (int i = 0; i < icons.length; i++) {
            TabLayout.Tab tab = tabs.getTabAt(i);
            if (tab == null) continue;
            TextView label = (TextView) getLayoutInflater().inflate(R.layout.neo_tab, tabs, false);
            label.setText(tab.getText());
            label.setCompoundDrawablesWithIntrinsicBounds(0, icons[i], 0, 0);
            tab.setCustomView(label);
        }

        ApkTools apkTools = new ApkTools(this);
        binding.fab.setOnClickListener(view -> {
            try {
                if (apkTools.isInstall("com.jsxposed.x")) {
                    apkTools.openApp("com.jsxposed.x");
                    return;
                }
                apkTools.openUrl("https://jsxposed.org");
            } catch (Exception e) {
                LogX.d(e);
            }
        });

    }
}