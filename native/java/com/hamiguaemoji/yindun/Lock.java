package com.hamiguaemoji.yindun;

import android.content.Context;
import android.content.SharedPreferences;

/** 罚站：累计不清零，3/6/9/12 次阶梯，第 13 次警告，第 14 次销毁 */
public final class Lock {

    public static final int DESTROY_THRESHOLD = 14;
    private static final String SP = "yindun_unlock_guard";

    private final SharedPreferences sp;

    public Lock(Context c) {
        sp = c.getApplicationContext().getSharedPreferences(SP, Context.MODE_PRIVATE);
    }

    public int failCount() { return sp.getInt("failCount", 0); }
    public int totalFailCount() { return sp.getInt("totalFailCount", 0); }
    public long lockedUntil() { return sp.getLong("lockedUntil", 0L); }

    public long remainingMs() {
        long r = lockedUntil() - System.currentTimeMillis();
        return r > 0 ? r : 0;
    }

    /** 3 次 30 秒 / 6 次 30 分 / 9 次 1 小时 / 12 次 24 小时 */
    public static long lockMsFor(int total) {
        if (total >= 12) return 24L * 60 * 60 * 1000;
        if (total >= 9) return 60L * 60 * 1000;
        if (total >= 6) return 30L * 60 * 1000;
        if (total >= 3) return 30L * 1000;
        return 0;
    }

    /** 记录一次失败，返回 true 表示应销毁数据 */
    public boolean recordFail() {
        int f = failCount() + 1;
        int t = totalFailCount() + 1;
        long lockMs = lockMsFor(t);
        sp.edit()
                .putInt("failCount", f)
                .putInt("totalFailCount", t)
                .putLong("lockedUntil", lockMs > 0 ? System.currentTimeMillis() + lockMs : 0L)
                .commit();
        return t >= DESTROY_THRESHOLD;
    }

    public void resetCounters() {
        sp.edit().putInt("failCount", 0).putLong("lockedUntil", 0L).commit();
    }

    public void clearAll() { sp.edit().clear().commit(); }
}
