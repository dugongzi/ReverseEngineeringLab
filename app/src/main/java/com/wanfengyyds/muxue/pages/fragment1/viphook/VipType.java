package com.wanfengyyds.muxue.pages.fragment1.viphook;

public class VipType {
    public static final int VIP = 0;
    public static final int SVIP = 1;

    public static String getVipType(Integer vipType) {
        switch (vipType) {
            case VIP:
                return "VIP";
            case SVIP:
                return "SVIP";
            default:
                return "普通用户";
        }
    }
}