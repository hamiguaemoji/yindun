package com.hamiguaemoji.yindun;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.text.method.PasswordTransformationMethod;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/**
 * 解锁页：按「解锁方式」显示三种凭据输入
 * pwd = 自定义密码 / pin = 六位数字 / pattern = 图案连线
 */
public class UnlockActivity extends Activity {

    private Store store;
    private Lock lock;
    private Vault vault;
    private String mode = "pwd";

    private EditText pwd;
    private final StringBuilder pin = new StringBuilder();
    private TextView[] dots;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        store = new Store(this);
        lock = new Lock(this);
        vault = new Vault(store);
        mode = store.unlockMode();
        buildUi();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (AutoLock.checkAndLock(this)) return;
    }

    @Override
    protected void onPause() {
        super.onPause();
        AutoLock.onLeave(this);
    }

    private void buildUi() {
        LinearLayout root = Ui.column(this);
        root.addView(Ui.topBar(this, "解锁保险库", () -> finish()));

        View hair = new View(this);
        hair.setBackgroundColor(0x1F3C3C43);
        root.addView(hair, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 1)));

        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(Ui.dp(this, 16), 0, Ui.dp(this, 16), Ui.dp(this, 24));
        root.addView(body, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        TextView name = new TextView(this);
        name.setText("隐盾");
        name.setTextSize(22);
        name.setTextColor(Ui.TEXT);
        name.setTypeface(null, android.graphics.Typeface.BOLD);
        name.setGravity(Gravity.CENTER);
        name.setPadding(0, Ui.dp(this, 30), 0, 0);
        body.addView(name);

        TextView sub = new TextView(this);
        sub.setText("pattern".equals(mode) ? "绘制解锁图案" : ("pin".equals(mode) ? "输入六位数字密码" : "输入主密码解锁"));
        sub.setTextSize(13);
        sub.setTextColor(Ui.TEXT_SUB);
        sub.setGravity(Gravity.CENTER);
        sub.setPadding(0, Ui.dp(this, 6), 0, Ui.dp(this, 18));
        body.addView(sub);

        if ("pin".equals(mode)) {
            buildPin(body);
        } else if ("pattern".equals(mode)) {
            buildPattern(body);
        } else {
            buildPwd(body);
        }

        TextView forgot = new TextView(this);
        forgot.setText("忘记解锁方式？重置保险库");
        forgot.setTextSize(13);
        forgot.setTextColor(Ui.TEXT);
        forgot.setGravity(Gravity.CENTER);
        forgot.setPadding(0, Ui.dp(this, 18), 0, 0);
        forgot.setOnClickListener(v -> confirmReset());
        body.addView(forgot);

        setContentView(root);
    }

    // ── 自定义密码
    private void buildPwd(LinearLayout body) {
        LinearLayout card = Ui.card(this);

        pwd = new EditText(this);
        pwd.setHint("主密码");
        pwd.setHintTextColor(Ui.PLACEHOLD);
        pwd.setTextColor(Ui.TEXT);
        pwd.setTextSize(15);
        pwd.setSingleLine(true);
        pwd.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        pwd.setTransformationMethod(PasswordTransformationMethod.getInstance());
        pwd.setBackground(Ui.round(this, 0xFFF2F2F7, 14));
        pwd.setPadding(Ui.dp(this, 16), Ui.dp(this, 14), Ui.dp(this, 16), Ui.dp(this, 14));
        card.addView(pwd, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView btn = blackBtn("解锁");
        btn.setOnClickListener(v -> doUnlock(pwd.getText().toString()));
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 48));
        blp.topMargin = Ui.dp(this, 12);
        card.addView(btn, blp);

        TextView tip = new TextView(this);
        tip.setText("数据仅保存在本机，忘记主密码将无法恢复。");
        tip.setTextSize(12);
        tip.setTextColor(Ui.TEXT_SUB);
        tip.setGravity(Gravity.CENTER);
        tip.setPadding(0, Ui.dp(this, 12), 0, 0);
        card.addView(tip);

        body.addView(card);
    }

    // ── 六位数字
    private void buildPin(LinearLayout body) {
        LinearLayout card = Ui.card(this);

        LinearLayout dotRow = new LinearLayout(this);
        dotRow.setOrientation(LinearLayout.HORIZONTAL);
        dotRow.setGravity(Gravity.CENTER);
        dotRow.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 16));
        dots = new TextView[6];
        for (int i = 0; i < 6; i++) {
            TextView d = new TextView(this);
            d.setText("○");
            d.setTextSize(16);
            d.setTextColor(Ui.PLACEHOLD);
            d.setPadding(Ui.dp(this, 6), 0, Ui.dp(this, 6), 0);
            dots[i] = d;
            dotRow.addView(d);
        }
        card.addView(dotRow);

        String[] keys = {"1", "2", "3", "4", "5", "6", "7", "8", "9", "清空", "0", "⌫"};
        for (int r = 0; r < 4; r++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(0, Ui.dp(this, 5), 0, Ui.dp(this, 5));
            for (int c = 0; c < 3; c++) {
                final String k = keys[r * 3 + c];
                TextView key = new TextView(this);
                key.setText(k);
                key.setTextSize(k.length() > 1 ? 14 : 20);
                key.setTextColor(Ui.TEXT);
                key.setGravity(Gravity.CENTER);
                key.setBackground(Ui.round(this, 0xFFF2F2F7, 12));
                LinearLayout.LayoutParams klp = new LinearLayout.LayoutParams(0, Ui.dp(this, 52), 1f);
                klp.setMargins(Ui.dp(this, 4), 0, Ui.dp(this, 4), 0);
                key.setLayoutParams(klp);
                key.setOnClickListener(v -> onPinKey(k));
                row.addView(key);
            }
            card.addView(row);
        }
        body.addView(card);
    }

    private void onPinKey(String k) {
        if ("清空".equals(k)) pin.setLength(0);
        else if ("⌫".equals(k)) { if (pin.length() > 0) pin.setLength(pin.length() - 1); }
        else if (pin.length() < 6) pin.append(k);

        for (int i = 0; i < 6; i++) {
            dots[i].setText(i < pin.length() ? "●" : "○");
            dots[i].setTextColor(i < pin.length() ? Ui.TEXT : Ui.PLACEHOLD);
        }
        if (pin.length() == 6) doUnlock("pin:" + pin.toString());
    }

    // ── 图案
    private void buildPattern(LinearLayout body) {
        LinearLayout card = Ui.card(this);
        PatternView pv = new PatternView(this);
        card.addView(pv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 300)));
        pv.setOnPattern(path -> {
            doUnlock("pat:" + path);
            pv.reset();
        });
        body.addView(card);
    }

    // ── 校验
    private void doUnlock(String cred) {
        long left = lock.remainingMs();
        if (left > 0) {
            long sec = left / 1000;
            toast("尝试次数过多，请等待 " + (sec / 60) + " 分 " + (sec % 60) + " 秒");
            return;
        }
        try {
            vault.unlock(cred);
            lock.resetCounters();
            Session.vault = vault;
            AutoLock.cancel();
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
                        .setPositiveButton("知道了", (d, w) -> finish())
                        .show();
                return;
            }
            int total = lock.totalFailCount();
            if (total == 13) {
                new AlertDialog.Builder(this)
                        .setTitle("警告")
                        .setMessage("这是第 13 次错误。\n再错一次，全部数据将被永久销毁，无法恢复。")
                        .setPositiveButton("知道了", null)
                        .show();
            } else {
                toast("解锁失败（累计 " + total + " 次）");
            }
            if ("pin".equals(mode)) {
                pin.setLength(0);
                for (int i = 0; i < 6; i++) { dots[i].setText("○"); dots[i].setTextColor(Ui.PLACEHOLD); }
            }
        }
    }

    private void confirmReset() {
        new AlertDialog.Builder(this)
                .setTitle("重置保险库")
                .setMessage("将清空本机全部数据，无法恢复。确定继续？")
                .setNegativeButton("取消", null)
                .setPositiveButton("重置", (d, w) -> {
                    store.clearVault();
                    lock.clearAll();
                    toast("已重置");
                    startActivity(new Intent(this, MainActivity.class));
                    finish();
                })
                .show();
    }

    private TextView blackBtn(String text) {
        TextView t = new TextView(this);
        t.setText(text);
        t.setTextSize(15);
        t.setTextColor(Color.WHITE);
        t.setTypeface(null, android.graphics.Typeface.BOLD);
        t.setGravity(Gravity.CENTER);
        t.setBackground(Ui.round(this, Ui.BRAND, 12));
        return t;
    }

    void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }
}
