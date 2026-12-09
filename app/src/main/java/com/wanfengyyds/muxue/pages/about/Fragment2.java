package com.wanfengyyds.muxue.pages.about;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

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
            apkTools.openUrl("https://muxueai.pro");
        });

        blbl.setOnClickListener(v -> {
            new ClickAnimate(v);
            apkTools.openUrl("https://space.bilibili.com/3546693165386233");
        });

        tiktok.setOnClickListener(v -> {
            new ClickAnimate(v);
            apkTools.openUrl("https://v.douyin.com/Bu-2opOxDIw/");
        });

        update.setOnClickListener(v -> {
            new ClickAnimate(v);
            apkTools.openUrl("https://jsxposed.org");
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null; // 避免内存泄漏
    }
}