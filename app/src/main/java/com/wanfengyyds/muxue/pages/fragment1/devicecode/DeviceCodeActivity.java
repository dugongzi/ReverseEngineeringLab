package com.wanfengyyds.muxue.pages.fragment1.devicecode;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;

import com.wanfengyyds.muxue.R;
import com.wanfengyyds.muxue.databinding.ActivityDeviceCodeBinding;
import com.wanfengyyds.muxue.utils.ClickAnimate;
import com.wanfengyyds.muxue.utils.DeviceCodeUtils;

public class DeviceCodeActivity extends AppCompatActivity {
    private ActivityDeviceCodeBinding binding;
    private String deviceCode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDeviceCodeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        deviceCode = DeviceCodeUtils.getDeviceCode(this);
        binding.deviceCodeId.setText(deviceCode);
        renderExpireTime();

        binding.redeemAction.setOnClickListener(v -> {
            new ClickAnimate(v);
            String code = binding.vipCodeInput.getText().toString().trim();
            if (code.isEmpty()) {
                Toast.makeText(this, "请输入兑换码", Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                long expireTime = DeviceCodeUtils.redeemVipCode(code, deviceCode);
                DeviceCodeUtils.saveExpireTime(this, expireTime);
                renderExpireTime();
                Toast.makeText(this, "兑换成功，VIP 已绑定本设备", Toast.LENGTH_SHORT).show();
            } catch (IllegalArgumentException e) {
                Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

        binding.menuButton.setOnClickListener(v -> {
            new ClickAnimate(v);
            PopupMenu popup = new PopupMenu(this, v);
            popup.getMenuInflater().inflate(R.menu.device_code_menu, popup.getMenu());
            popup.setOnMenuItemClickListener(item -> {
                if (item.getItemId() == R.id.action_card_key_generator) {
                    startActivity(new Intent(this, CardKeyGeneratorActivity.class));
                    return true;
                }
                return false;
            });
            popup.show();
        });
    }

    private void renderExpireTime() {
        long expireTime = DeviceCodeUtils.getExpireTime(this);
        binding.vipExpireText.setText("VIP到期日期：" + DeviceCodeUtils.formatExpireTime(expireTime));
    }
}
