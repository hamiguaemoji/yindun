package com.hamiguaemoji.yindun;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.text.method.PasswordTransformationMethod;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private Store store;
    private Lock lock;
    private Vault vault;
    private LinearLayout root;
    private final Handler ui = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Ui.loadTheme(this);
        Pinyin.init(this);
        AutoLock.cancel();
        store = new Store(this);
        lock = new Lock(this);
        vault = new Vault(store);
        buildUi();
    }

    @Override
    protected void onResume() {
        super.onResume();
        buildUi();
    }

    private void buildUi() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackground(Ui.welcomeBg(this));
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setPadding(dp(24), 0, dp(24), dp(22));

        View top = new View(this);
        root.addView(top, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        TextView logo = new TextView(this);
        logo.setText("\uD83D\uDEE1");
        logo.setTextSize(56);
        logo.setGravity(Gravity.CENTER);
        root.addView(logo);

        TextView name = new TextView(this);
        name.setText("\u6B22\u8FCE\u4F7F\u7528 \u9690\u76FE");
        name.setTextSize(23);
        name.setTextColor(Ui.WHITE);
        name.setTypeface(null, android.graphics.Typeface.BOLD);
        name.setGravity(Gravity.CENTER);
        name.setPadding(0, dp(16), 0, 0);
        root.addView(name);

        TextView sub = new TextView(this);
        sub.setText("\u4E0B\u4E00\u4EE3\u7EAF\u672C\u5730\u9690\u79C1\u4FDD\u9669\u5E93");
        sub.setTextSize(13);
        sub.setTextColor(Ui.WHITE_SUB);
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, dp(8), 0, 0);
        root.addView(sub);

        View mid = new View(this);
        root.addView(mid, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.35f));

        final boolean[] agreed = {false};

        TextView create = Ui.btnWhite(this, "\u6211\u662F\u65B0\u7528\u6237\uFF0C\u521B\u5EFA\u4FDD\u9669\u5E93");
        root.addView(create, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(50)));

        TextView unlock = Ui.btnOutlineWhite(this, "\u6211\u662F\u8001\u7528\u6237\uFF0C\u89E3\u9501\u5DF2\u6709\u6570\u636E");
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(50));
        lp2.topMargin = dp(12);
        root.addView(unlock, lp2);

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = dp(16);
        row.setLayoutParams(rlp);

        final TextView box = new TextView(this);
        box.setText("\u2610");
        box.setTextSize(16);
        box.setTextColor(Ui.WHITE);
        row.addView(box);

        TextView agreeText = new TextView(this);
        agreeText.setText("\u6211\u5DF2\u9605\u8BFB\u5E76\u540C\u610F\u300A\u7528\u6237\u534F\u8BAE\u300B\u548C\u300A\u9690\u79C1\u653F\u7B56\u300B");
        agreeText.setTextSize(12);
        agreeText.setTextColor(Ui.WHITE_SUB);
        agreeText.setPadding(dp(6), 0, 0, 0);
        row.addView(agreeText);

        Runnable toggle = new Runnable() {
            @Override public void run() {
                agreed[0] = !agreed[0];
                box.setText(agreed[0] ? "\u2611" : "\u2610");
            }
        };
        box.setOnClickListener(v -> toggle.run());
        agreeText.setOnClickListener(v -> toggle.run());
        root.addView(row);

        TextView footer = new TextView(this);
        footer.setText("\u5F00\u53D1\u8005\uFF1A\u54C8\u5BC6\u74DCEMOJI");
        footer.setTextSize(11);
        footer.setTextColor(0x73FFFFFF);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, dp(18), 0, 0);
        root.addView(footer);

        create.setOnClickListener(v -> {
            if (!agreed[0]) { toast("\u8BF7\u5148\u9605\u8BFB\u5B8C\u300A\u7528\u6237\u534F\u8BAE\u300B\u548C\u300A\u9690\u79C1\u653F\u7B56\u300B\u5168\u6587\uFF0C\u624D\u80FD\u52FE\u9009\u540C\u610F"); return; }
            if (vault.exists()) { toast("\u4FDD\u9669\u5E93\u5DF2\u5B58\u5728\uFF0C\u8BF7\u9009\u300C\u89E3\u9501\u5DF2\u6709\u6570\u636E\u300D"); return; }
            askCreate();
        });

        unlock.setOnClickListener(v -> {
            if (!agreed[0]) { toast("\u8BF7\u5148\u9605\u8BFB\u5B8C\u300A\u7528\u6237\u534F\u8BAE\u300B\u548C\u300A\u9690\u79C1\u653F\u7B56\u300B\u5168\u6587\uFF0C\u624D\u80FD\u52FE\u9009\u540C\u610F"); return; }
            if (!vault.exists()) { toast("\u8FD8\u6CA1\u6709\u4FDD\u9669\u5E93\uFF0C\u8BF7\u5148\u521B\u5EFA"); return; }
            long left = lock.remainingMs();
            if (left > 0) {
                long sec = left / 1000;
                toast("\u5C1D\u8BD5\u6B21\u6570\u8FC7\u591A\uFF0C\u8BF7\u7B49\u5F85 " + (sec / 60) + " \u5206 " + (sec % 60) + " \u79D2");
                return;
            }
            startActivity(new Intent(this, UnlockActivity.class));
        });

        setContentView(root);
    }

    private void askCreate() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22), dp(6), dp(22), 0);
        EditText et = pwdInput("主密码（至少 6 位）");
        EditText et2 = pwdInput("再输一次");
        box.addView(et);
        box.addView(et2);

        new AlertDialog.Builder(this)
                .setTitle("设置主密码")
                .setView(box)
                .setNegativeButton("取消", null)
                .setPositiveButton("创建", (d, w) -> {
                    String p = et.getText().toString();
                    String p2 = et2.getText().toString();
                    if (p.length() < 6) { toast("主密码至少 6 位"); return; }
                    if (!p.equals(p2)) { toast("两次输入不一致"); return; }
                    if (strength(p) < 4) {
                        new AlertDialog.Builder(this)
                                .setTitle("密码强度偏低")
                                .setMessage("这个密码比较容易被猜到，建议加长或混合字母数字符号。")
                                .setNegativeButton("返回修改", null)
                                .setPositiveButton("我不管，继续", (d2, w2) -> doCreate(p))
                                .show();
                    } else {
                        doCreate(p);
                    }
                })
                .show();
    }

    private void doCreate(String p) {
        try {
            vault.create(p);
            Session.vault = vault;
            startActivity(new Intent(this, ListActivity.class));
            finish();
        } catch (Exception e) {
            toast("创建失败：" + e.getMessage());
        }
    }

    private void askUnlock() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22), dp(6), dp(22), 0);
        EditText et = pwdInput("主密码");
        box.addView(et);

        new AlertDialog.Builder(this)
                .setTitle("解锁")
                .setView(box)
                .setNegativeButton("取消", null)
                .setPositiveButton("解锁", (d, w) -> doUnlock(et.getText().toString()))
                .show();
    }

    private void doUnlock(String p) {
        try {
            vault.unlock(p);
            lock.resetCounters();
            Session.vault = vault;
            startActivity(new Intent(this, ListActivity.class));
            finish();
        } catch (Exception e) {
            boolean destroy = lock.recordFail();
            if (destroy) {
                store.clearVault();
                lock.clearAll();
                new AlertDialog.Builder(this)
                        .setTitle("保险库已销毁")
                        .setMessage("连续错误次数过多，本机数据已按规则销毁。")
                        .setPositiveButton("知道了", null)
                        .show();
                buildUi();
                return;
            }
            int total = lock.totalFailCount();
            if (total == 13) {
                new AlertDialog.Builder(this)
                        .setTitle("警告")
                        .setMessage("这是第 13 次密码错误。\n再错一次，全部数据将被永久销毁，无法恢复。")
                        .setPositiveButton("知道了", null)
                        .show();
            } else {
                toast("密码错误（累计 " + total + " 次）");
            }
            buildUi();
        }
    }

    private int strength(String p) {
        int s = 1;
        if (p.length() >= 8) s++;
        if (p.length() >= 12) s++;
        boolean up = false, low = false, dig = false, sym = false;
        for (char c : p.toCharArray()) {
            if (Character.isUpperCase(c)) up = true;
            else if (Character.isLowerCase(c)) low = true;
            else if (Character.isDigit(c)) dig = true;
            else sym = true;
        }
        int kinds = (up ? 1 : 0) + (low ? 1 : 0) + (dig ? 1 : 0) + (sym ? 1 : 0);
        if (kinds >= 3) s++;
        if (kinds >= 4) s++;
        return Math.min(s, 5);
    }

    private EditText pwdInput(String hint) {
        EditText et = Ui.input(this, hint,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        et.setTransformationMethod(PasswordTransformationMethod.getInstance());
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(10);
        et.setLayoutParams(lp);
        return et;
    }

    int dp(int v) { return Ui.dp(this, v); }
    void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }
}
