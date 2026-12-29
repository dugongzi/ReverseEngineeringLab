package com.wanfengyyds.muxue.pages.about;

import android.os.Bundle;
import com.wanfengyyds.muxue.update.UpdatePrompt;
import androidx.appcompat.app.AppCompatDelegate;
import android.content.res.Configuration;
import com.wanfengyyds.muxue.ui.arena.TrainingViews;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.wanfengyyds.muxue.R;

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
        binding.badgeToggle.setOnClickListener(v -> {
            boolean expanded = binding.trainingBadges.getVisibility() == View.VISIBLE;
            binding.trainingBadges.setVisibility(expanded ? View.GONE : View.VISIBLE);
            refreshOverview();
        });

        boolean dark = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
        binding.themeSwitch.setChecked(dark);
        binding.themeSwitch.setOnCheckedChangeListener((button, checked) -> applyTheme(checked));

        ApkTools apkTools = new ApkTools(view.getContext());

        binding.community.setOnClickListener(v -> {
            new ClickAnimate(v);
            apkTools.openUrl("https://muxueai.pro");
        });

        binding.blbl.setOnClickListener(v -> {
            new ClickAnimate(v);
            apkTools.openUrl("https://space.bilibili.com/3546693165386233");
        });

        binding.tiktok.setOnClickListener(v -> {
            new ClickAnimate(v);
            apkTools.openUrl("https://v.douyin.com/Bu-2opOxDIw/");
        });

        binding.kuaishou.setOnClickListener(v -> {
            new ClickAnimate(v);
            apkTools.openUrl("https://v.kuaishou.com/KLnkG3YA");
        });

        binding.xiaohongshu.setOnClickListener(v -> {
            new ClickAnimate(v);
            apkTools.openUrl("https://xhslink.com/o/6ZylOkgsvh0");
        });

        binding.githubRepo.setOnClickListener(v -> {
            new ClickAnimate(v);
            apkTools.openUrl("https://github.com/dugongzi/ReverseEngineeringLab");
        });

        binding.update.setOnClickListener(v -> {
            new ClickAnimate(v);
            UpdatePrompt.check(requireActivity());
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshOverview();
    }

    private void applyTheme(boolean dark) {
        int mode = dark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO;
        requireContext().getSharedPreferences("appearance", 0).edit().putInt("mode", mode).apply();
        AppCompatDelegate.setDefaultNightMode(mode);
    }

    private void refreshOverview() {
        int count = TrainingViews.render(binding.getRoot());
        boolean expanded = binding.trainingBadges.getVisibility() == View.VISIBLE;
        binding.badgeToggle.setText(getString(R.string.profile_earned, count,
                getString(expanded ? R.string.profile_collapse : R.string.profile_expand)));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null; // 避免内存泄漏
    }
}