package com.wanfengyyds.muxue.pages.fragment1.devicecode;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.wanfengyyds.muxue.R;
import com.wanfengyyds.muxue.databinding.ActivityCardKeyGeneratorBinding;
import com.wanfengyyds.muxue.utils.ClickAnimate;
import com.wanfengyyds.muxue.utils.DeviceCodeUtils;

public class CardKeyGeneratorActivity extends AppCompatActivity {
    private ActivityCardKeyGeneratorBinding binding;
    private String deviceCode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCardKeyGeneratorBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        deviceCode = DeviceCodeUtils.getDeviceCode(this);
        binding.boundDeviceCode.setText(deviceCode);

        binding.generateAction.setOnClickListener(v -> {
            new ClickAnimate(v);
            String daysText = binding.vipDaysInput.getText().toString().trim();
            long days;
            try {
                days = Long.parseLong(daysText);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "请输入有效的 VIP 天数", Toast.LENGTH_SHORT).show();
                return;
            }
            if (days <= 0 || days > 36500) {
                Toast.makeText(this, "VIP 时长需在 1 - 36500 天之间", Toast.LENGTH_SHORT).show();
                return;
            }
            String code = DeviceCodeUtils.generateVipCode(deviceCode, days);
            binding.generatedCode.setText(code);
            Toast.makeText(this, "兑换码已生成，已绑定本机识别码", Toast.LENGTH_SHORT).show();
        });

        binding.copyCode.setOnClickListener(v -> {
            new ClickAnimate(v);
            String code = binding.generatedCode.getText().toString().trim();
            if (code.isEmpty() || code.equals(getString(R.string.generated_code_placeholder))) {
                Toast.makeText(this, "请先生成兑换码", Toast.LENGTH_SHORT).show();
                return;
            }
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            clipboard.setPrimaryClip(ClipData.newPlainText("vip_code", code));
            Toast.makeText(this, "兑换码已复制", Toast.LENGTH_SHORT).show();
        });
    }
}
