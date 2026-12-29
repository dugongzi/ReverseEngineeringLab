package com.wanfengyyds.muxue.pages.about;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.app.AlertDialog;
import com.wanfengyyds.muxue.pages.fragment1.Training;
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
        binding.themePicker.setOnClickListener(v -> {
            int[] modes = {AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM,
                    AppCompatDelegate.MODE_NIGHT_NO, AppCompatDelegate.MODE_NIGHT_YES};
            new AlertDialog.Builder(requireContext())
                    .setTitle("外观")
                    .setItems(new String[]{"跟随系统", "浅色", "深色"}, (dialog, which) -> {
                        requireContext().getSharedPreferences("appearance", 0)
                                .edit().putInt("mode", modes[which]).apply();
                        AppCompatDelegate.setDefaultNightMode(modes[which]);
                    }).show();
        });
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
    public void onResume() {
        super.onResume();
        new Training(requireContext()).render(binding.getRoot());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null; // 避免内存泄漏
    }
}