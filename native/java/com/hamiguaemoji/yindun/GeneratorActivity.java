package com.hamiguaemoji.yindun;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.security.SecureRandom;

/** 密码生成器（page-password-gen）：选项 + 长度 + 生成 + 复制 */
public class GeneratorActivity extends Activity {

    private static final String UP = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String LOW = "abcdefghijklmnopqrstuvwxyz";
    private static final String DIG = "0123456789";
    private static final String SYM = "@#%-=+:\"',.?!;()";
    private static final String RARE = "~`^&*[]{}<>_|\\/$";

    private final SecureRandom rnd = new SecureRandom();
    private final boolean[] on = {true, true, true, true, false};
    private final TextView[] marks = new TextView[5];
    private int len = 16;
    private TextView lenLabel;
    private TextView out;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Ui.BG);
        root.setPadding(Ui.dp(this, 16), 0, Ui.dp(this, 16), Ui.dp(this, 20));
        root.addView(Ui.topBar(this, "密码生成器", this::finish));

        ScrollView sc = new ScrollView(this);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);

        LinearLayout card = Ui.card(this);

        out = new TextView(this);
        out.setText("点击下方「生成」按钮开始");
        out.setTextSize(16);
        out.setTextColor(Ui.TEXT_SUB);
        out.setGravity(Gravity.CENTER);
        out.setPadding(0, Ui.dp(this, 6), 0, Ui.dp(this, 14));
        card.addView(out);

        String[] labels = {"大写字母 (A-Z)", "小写字母 (a-z)", "数字 (0-9)", "常见符号 ( @ # % - = + : \" ' , . ? ! ; ( ) )", "包含高级罕见符号 (部分老平台可能无法输入)"};
        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, Ui.dp(this, 7), 0, Ui.dp(this, 7));

            TextView mark = new TextView(this);
            mark.setText(on[i] ? "☑" : "☐");
            mark.setTextSize(17);
            mark.setTextColor(Ui.TEXT);
            row.addView(mark, new LinearLayout.LayoutParams(Ui.dp(this, 26), Ui.dp(this, 26)));
            marks[i] = mark;

            TextView t = new TextView(this);
            t.setText(labels[i]);
            t.setTextSize(14);
            t.setTextColor(Ui.TEXT);
            t.setPadding(Ui.dp(this, 6), 0, 0, 0);
            row.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            row.setOnClickListener(v -> {
                on[idx] = !on[idx];
                look(idx);
            });
            card.addView(row);
        }

        // 长度
        LinearLayout lenRow = new LinearLayout(this);
        lenRow.setOrientation(LinearLayout.HORIZONTAL);
        lenRow.setGravity(Gravity.CENTER_VERTICAL);
        lenRow.setPadding(0, Ui.dp(this, 12), 0, Ui.dp(this, 4));

        TextView lt = new TextView(this);
        lt.setText("长度");
        lt.setTextSize(15);
        lt.setTextColor(Ui.TEXT);
        lenRow.addView(lt, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView minus = step("−");
        minus.setOnClickListener(v -> { if (len > 6) { len--; lenLabel.setText(String.valueOf(len)); } });
        lenRow.addView(minus);

        lenLabel = new TextView(this);
        lenLabel.setText(String.valueOf(len));
        lenLabel.setTextSize(16);
        lenLabel.setTextColor(Ui.TEXT);
        lenLabel.setGravity(Gravity.CENTER);
        lenRow.addView(lenLabel, new LinearLayout.LayoutParams(Ui.dp(this, 44), ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView plus = step("＋");
        plus.setOnClickListener(v -> { if (len < 64) { len++; lenLabel.setText(String.valueOf(len)); } });
        lenRow.addView(plus);

        card.addView(lenRow);
        col.addView(card);

        TextView gen = primary("生成密码");
        gen.setOnClickListener(v -> generate());
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 50));
        glp.topMargin = Ui.dp(this, 14);
        col.addView(gen, glp);

        TextView copy = ghost("复制到剪贴板");
        copy.setOnClickListener(v -> {
            String s = out.getText().toString();
            if (s.startsWith("点击")) { toast("先生成一条密码"); return; }
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("password", s));
            toast("已复制");
        });
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 50));
        clp.topMargin = Ui.dp(this, 10);
        col.addView(copy, clp);

        TextView note = Ui.para(this, "未勾选罕见符号时达 4 分输出；勾选后需 5 分输出。");
        note.setPadding(Ui.dp(this, 4), Ui.dp(this, 14), 0, 0);
        col.addView(note);

        sc.addView(col);
        root.addView(sc, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);
    }

    private void look(int i) {
        marks[i].setText(on[i] ? "☑" : "☐");
    }

    private void generate() {
        StringBuilder pool = new StringBuilder();
        if (on[0]) pool.append(UP);
        if (on[1]) pool.append(LOW);
        if (on[2]) pool.append(DIG);
        if (on[3]) pool.append(SYM);
        if (on[4]) pool.append(RARE);
        if (pool.length() == 0) { toast("至少勾选一类字符"); return; }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < len; i++) sb.append(pool.charAt(rnd.nextInt(pool.length())));
        out.setText(sb.toString());
        out.setTextColor(Ui.TEXT);
    }

    private TextView step(String s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(18);
        t.setTextColor(Ui.TEXT);
        t.setGravity(Gravity.CENTER);
        t.setBackground(Ui.roundStroke(this, Ui.CARD, 10, Ui.SEP, 1.5f));
        t.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(this, 40), Ui.dp(this, 36)));
        return t;
    }

    private TextView primary(String s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(15);
        t.setTextColor(Color.WHITE);
        t.setTypeface(null, android.graphics.Typeface.BOLD);
        t.setGravity(Gravity.CENTER);
        t.setBackground(Ui.round(this, Ui.BRAND, 14));
        return t;
    }

    private TextView ghost(String s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(15);
        t.setTextColor(Ui.TEXT);
        t.setTypeface(null, android.graphics.Typeface.BOLD);
        t.setGravity(Gravity.CENTER);
        t.setBackground(Ui.roundStroke(this, Ui.CARD, 14, 0x333C3C43, 1.5f));
        return t;
    }

    void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }
}
