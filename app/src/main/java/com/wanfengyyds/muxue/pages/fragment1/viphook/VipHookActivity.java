package com.wanfengyyds.muxue.pages.fragment1.viphook;


import android.annotation.SuppressLint;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.wanfengyyds.muxue.R;
import com.wanfengyyds.muxue.databinding.ActivityVipHookBinding;
import com.wanfengyyds.muxue.utils.ClickAnimate;


public class VipHookActivity extends AppCompatActivity {

    private ActivityVipHookBinding binding; // 使用专属 Binding

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityVipHookBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ImageView vipStatus = binding.vipStatus;
        TextView vipStatusText = binding.vipStatusText;
        TextView vipEndTime = binding.vipEndTime;
        TextView vipServices = binding.vipServices;
        TextView vipLevel = binding.vipLevel;
        TextView login = binding.loginStatusText;
        UserInfo userInfo = new UserInfo();
        String vipType;
        if (userInfo.getIsLogin()) {
            login.setText("已登录");
            userInfo.setLogin(true);
            if (userInfo.getVip()) {
                vipStatusText.setText("是会员");
                userInfo.setVip(true);
                vipStatus.setImageResource(R.drawable.vip);
                userInfo.setEndTime("2025-9-01");
                vipEndTime.setText(userInfo.getEndTime());
                vipType = VipType.getVipType(userInfo.getVipLevel());
                vipLevel.setText(vipType);
            } else {
                vipType = null;
            }
        } else {
            vipType = null;
            if (userInfo.getVip()) {
                vipStatusText.setText("臭贝贝没登录怎么有会员啊");
            }
        }
        String finalVipType = vipType;
        String finalVipType1 = vipType;
        vipServices.setOnClickListener(
                v -> {
                    new ClickAnimate(v);
                    if (userInfo.getIsLogin()) {
                        if (finalVipType != null) {
                            if (finalVipType1.equals("SVIP")) {
                                if (userInfo.getEndTime().equals((Integer.parseInt("57000") * 2 + 514) + "-" + (Integer.parseInt("5") + 6) + "-" + (Integer.parseInt("9") * 5))) {
                                    Toast.makeText(VipHookActivity.this, "惊不惊喜意不意外,哈哈哈哈,狂点几次试试", Toast.LENGTH_SHORT).show();
                                    MediaPlayer mediaPlayer = MediaPlayer.create(this, R.raw.gift);
                                    mediaPlayer.start();
                                    return;
                                }
                                Toast.makeText(VipHookActivity.this, "会员时长要是一个很臭的年份才行哦,猜猜看!", Toast.LENGTH_LONG).show();
                                Toast.makeText(VipHookActivity.this, "提示:仔细分析代码", Toast.LENGTH_LONG).show();
                                return;
                            }
                            Toast.makeText(VipHookActivity.this, "你不满足享受等级", Toast.LENGTH_SHORT).show();

                        }
                        Toast.makeText(VipHookActivity.this, "你不是会员", Toast.LENGTH_SHORT).show();

                        return;

                    }
                    Toast.makeText(VipHookActivity.this, "未登录", Toast.LENGTH_SHORT).show();

                }
        );

    }
}