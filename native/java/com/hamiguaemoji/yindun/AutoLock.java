package com.hamiguaemoji.yindun;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;

/** 自动锁：离开前台超过设定秒数，回来要求重新解锁 */
public final class AutoLock {

    private static long leftAt = 0L;

    private AutoLock() {}

    public static void onLeave(Context c) {
        leftAt = System.currentTimeMillis();
    }

    public static void cancel() {
        leftAt = 0L;
    }

    /** 返回 true 表示已上锁并跳回首页，调用方应立即 return */
    public static boolean checkAndLock(Activity a) {
        int sec = new Store(a).autoLockSeconds();
        if (sec <= 0 || Session.vault == null || leftAt == 0L) return false;
        if (System.currentTimeMillis() - leftAt <= sec * 1000L) return false;

        Session.vault = null;
        leftAt = 0L;
        Intent i = new Intent(a, MainActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        a.startActivity(i);
        a.finish();
        return true;
    }
}
