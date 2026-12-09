package com.wanfengyyds.muxue.pages.about;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.snackbar.Snackbar;
import com.wanfengyyds.muxue.R;
import com.wanfengyyds.muxue.databinding.Fragment2Binding;
import com.wanfengyyds.muxue.utils.ApkTools;
import com.wanfengyyds.muxue.utils.ClickAnimate;

public class Fragment2 extends Fragment {
    private Fragment2Binding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        // 使用 ViewBinding 绑定布局
        binding = Fragment2Binding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        LinearLayout community = binding.community;
        LinearLayout blbl = binding.blbl;
        LinearLayout tiktok = binding.tiktok;
        LinearLayout update = binding.update;
        ApkTools apkTools = new ApkTools(view.getContext());
        community.setOnClickListener(v -> {
            new ClickAnimate(v);
            if (apkTools.isInstall("star.muxue.pro")) {
                apkTools.openApp("star.muxue.pro");
                return;
            }
            Snackbar.make(view, "未下载沐雪社区", Snackbar.LENGTH_LONG)
                    .setAction("Action", null)
                    .setAnchorView(R.id.fab).show();
            apkTools.openUrl("https:www.muxue.pro");

        });


        blbl.setOnClickListener(v -> {
            new ClickAnimate(v);
            apkTools.openUrl("https://b23.tv/PlBI5K9");
        });


        tiktok.setOnClickListener(v -> {
            new ClickAnimate(v);
            apkTools.openUrl("https://v.douyin.com/Bu-2opOxDIw/");
        });

        update.setOnClickListener(v -> {
            new ClickAnimate(v);
            apkTools.copyToClipboard("复制打开沐雪社区:标题:【手机资源】逆向靶场ProV1.0 mxid68063mxid");
            if (apkTools.isInstall("star.muxue.pro")) {
                apkTools.openApp("star.muxue.pro");
                Snackbar.make(view, "已复制口令,正在前往社区", Snackbar.LENGTH_LONG)
                        .setAction("Action", null)
                        .setAnchorView(R.id.fab).show();
                return;
            }
            Snackbar.make(view, "未下载沐雪社区", Snackbar.LENGTH_LONG)
                    .setAction("Action", null)
                    .setAnchorView(R.id.fab).show();
            apkTools.openUrl("https:www.muxue.pro");
        });

    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null; // 避免内存泄漏
    }
}