package com.wanfengyyds.muxue;


import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager.widget.ViewPager;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.tabs.TabLayout;
import com.wanfengyyds.muxue.databinding.ActivityMainBinding;
import com.wanfengyyds.muxue.ui.main.SectionsPagerAdapter;
import com.wanfengyyds.muxue.utils.ApkTools;
import com.wanfengyyds.muxue.utils.LogX;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        SectionsPagerAdapter sectionsPagerAdapter = new SectionsPagerAdapter(this, getSupportFragmentManager());
        ViewPager viewPager = binding.viewPager;
        viewPager.setAdapter(sectionsPagerAdapter);
        TabLayout tabs = binding.tabs;
        tabs.setupWithViewPager(viewPager);
        FloatingActionButton fab = binding.fab;

        ApkTools apkTools = new ApkTools(this);
        fab.setOnClickListener(view -> {
            try {
                if (apkTools.isInstall("star.muxue.pro")) {
                    apkTools.openApp("star.muxue.pro");
                    apkTools.copyToClipboard("复制打开沐雪社区:标题:【JsXposed】JsXposed更新贴 mxid63716mxid");
                    return;
                }
                Snackbar.make(view, "前往沐雪社区下载JsXposed", Snackbar.LENGTH_LONG)
                        .setAction("Action", null)
                        .setAnchorView(R.id.fab).show();
                apkTools.openUrl("https://www.muxue.pro");
            } catch (Exception e) {
                LogX.d(e);
            }
        });

    }
}