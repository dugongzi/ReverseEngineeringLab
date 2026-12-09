package com.wanfengyyds.muxue.pages.fragment1.viphook;

public class UserInfo {
    private Boolean isLogin = false;
    private Boolean isVip = false;
    private String endTime = null;
    private int vipLevel = -1;

    public Boolean getVip() {
        return this.isVip;
    }

    public String getEndTime() {
        return this.endTime;
    }

    public int getVipLevel() {
        return this.vipLevel;
    }

    public Boolean getIsLogin() {
        return this.isLogin;
    }

    public void setLogin(Boolean login) {
        isLogin = login;
    }

    public void setVip(Boolean vip) {
        isVip = vip;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public void setVipLevel(int vipLevel) {
        this.vipLevel = vipLevel;
    }
}
