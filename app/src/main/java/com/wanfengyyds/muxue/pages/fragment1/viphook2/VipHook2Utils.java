package com.wanfengyyds.muxue.pages.fragment1.viphook2;

import android.util.Base64;

import org.json.JSONException;
import org.json.JSONObject;

public class VipHook2Utils {

    private final String vipData;

    public VipHook2Utils(String vipData) {
        byte[] decodedBytes = Base64.decode(vipData, Base64.DEFAULT);
        this.vipData = new String(decodedBytes);
    }

    public String parseVipData() throws JSONException {
        JSONObject parsedJson = new JSONObject(vipData);
        return parsedJson.getString("vip");
    }
}
