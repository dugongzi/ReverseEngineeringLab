package com.wanfengyyds.muxue.pages.fragment1.soguard;

/** Activation check lives in libguard.so. jadx only shows this native declaration. */
public final class NativeGuard {
    static {
        System.loadLibrary("guard");
    }

    public static native boolean verify(String code);
}
