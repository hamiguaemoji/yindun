package com.hamiguaemoji.yindun;

import android.content.Context;
import android.content.SharedPreferences;

/** 本地加密块存放（等价于 HTML 版的 localStorage['yindun_vault_v1']） */
public final class Store {

    public static final String KEY_VAULT = "yindun_vault_v1";
    private static final String SP = "yindun_auth";

    private final SharedPreferences sp;

    public Store(Context c) {
        sp = c.getApplicationContext().getSharedPreferences(SP, Context.MODE_PRIVATE);
    }

    public String readVault() { return sp.getString(KEY_VAULT, null); }

    public void writeVault(String json) {
        sp.edit().putString(KEY_VAULT, json).commit();
    }

    public void clearVault() { sp.edit().remove(KEY_VAULT).commit(); }


    // ── 偏好：主题色 / 自动锁 / 解锁方式 ──
    public int themeColor() { return sp.getInt("theme_color", 0xFF1C1C1E); }

    public void setThemeColor(int c) { sp.edit().putInt("theme_color", c).commit(); }

    /** 0 = 关闭自动锁；单位秒 */
    public int autoLockSeconds() { return sp.getInt("autolock_seconds", 60); }

    public void setAutoLockSeconds(int sec) { sp.edit().putInt("autolock_seconds", sec).commit(); }

    /** pwd / pin / pattern */
    public String unlockMode() { return sp.getString("unlock_mode", "pwd"); }

    public void setUnlockMode(String mode) { sp.edit().putString("unlock_mode", mode == null ? "pwd" : mode).commit(); }

    public boolean hasVault() {
        String v = readVault();
        return v != null && v.length() > 10;
    }
}
