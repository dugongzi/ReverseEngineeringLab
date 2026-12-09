package com.wanfengyyds.muxue.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.provider.Settings;
import android.util.Base64;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class DeviceCodeUtils {
    private static final String PREF_NAME = "vip_device_bind";
    private static final String KEY_EXPIRE = "vip_expire_time";
    private static final String MAGIC = "MUXUEVIP";
    private static final String SECRET = "muxue-demo-secret";

    private DeviceCodeUtils() {
    }

    public static String getDeviceCode(Context context) {
        String androidId;
        try {
            androidId = Settings.Secure.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID);
        } catch (Exception e) {
            androidId = null;
        }
        if (androidId == null || androidId.isEmpty()) {
            androidId = "unknown";
        }
        String raw = androidId + "|" + Build.FINGERPRINT + "|" + Build.MODEL + "|" + Build.MANUFACTURER;
        return sha256(raw + SECRET).substring(0, 16).toUpperCase(Locale.US);
    }

    public static String generateVipCode(String deviceCode, long days) {
        long now = System.currentTimeMillis();
        String payload = MAGIC + "|" + deviceCode + "|" + days + "|" + now;
        String sign = sha256(payload + SECRET).substring(0, 8);
        String raw = payload + "|" + sign;
        return Base64.encodeToString(raw.getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP);
    }

    public static long redeemVipCode(String code, String deviceCode) {
        String raw;
        try {
            raw = new String(Base64.decode(code.trim(), Base64.DEFAULT), StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new IllegalArgumentException("兑换码格式不正确");
        }

        String[] parts = raw.split("\\|", -1);
        if (parts.length != 5 || !MAGIC.equals(parts[0])) {
            throw new IllegalArgumentException("兑换码格式不正确");
        }
        if (!deviceCode.equals(parts[1])) {
            throw new IllegalArgumentException("兑换码与本设备不匹配");
        }

        String payload = parts[0] + "|" + parts[1] + "|" + parts[2] + "|" + parts[3];
        if (!sha256(payload + SECRET).substring(0, 8).equals(parts[4])) {
            throw new IllegalArgumentException("兑换码校验失败");
        }

        long days;
        long issuedAt;
        try {
            days = Long.parseLong(parts[2]);
            issuedAt = Long.parseLong(parts[3]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("兑换码内容异常");
        }
        if (days <= 0 || days > 36500) {
            throw new IllegalArgumentException("VIP 时长超出范围");
        }
        return issuedAt + days * 24 * 60 * 60 * 1000L;
    }

    public static void saveExpireTime(Context context, long expireTime) {
        getPrefs(context).edit().putLong(KEY_EXPIRE, expireTime).apply();
    }

    public static long getExpireTime(Context context) {
        return getPrefs(context).getLong(KEY_EXPIRE, 0L);
    }

    public static String formatExpireTime(long time) {
        if (time <= 0) {
            return "未兑换";
        }
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date(time));
    }

    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    private static String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format(Locale.US, "%02X", b & 0xFF));
            }
            return sb.toString();
        } catch (Exception e) {
            return String.format(Locale.US, "%064X", input.hashCode());
        }
    }
}
