package com.hamiguaemoji.yindun;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/** 意见反馈（page-feedback）：五个平台，点一下复制 */
public class FeedbackActivity extends Activity {

    private static final String[][] PLATFORMS = {
            {"🎵 抖音", "点此复制口令，打开抖音自动跳转主页", "v.douyin.com/哈密瓜EMOJI"},
            {"🎬 快手", "点此复制口令，打开快手自动跳转主页", "v.kuaishou.com/哈密瓜EMOJI"},
            {"📱 酷安", "coolapk.com/u/45429121", "coolapk.com/u/45429121"},
            {"📺 哔哩哔哩", "space.bilibili.com/3546728095549537", "space.bilibili.com/3546728095549537"},
            {"💻 GitHub", "github.com/hamiguaemoji", "github.com/hamiguaemoji"}
    };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Ui.BG);
        root.setPadding(Ui.dp(this, 16), 0, Ui.dp(this, 16), Ui.dp(this, 20));
        root.addView(Ui.topBar(this, "意见反馈", this::finish));

        ScrollView sc = new ScrollView(this);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);

        TextView tip = Ui.para(this, "点一下即可复制。抖音、快手复制口令后打开对应 App 会自动跳转主页；其他平台复制后粘贴到浏览器打开。");
        tip.setPadding(0, 0, 0, Ui.dp(this, 12));
        col.addView(tip);

        for (String[] p : PLATFORMS) {
            col.addView(row(p[0], p[1], p[2]));
        }

        sc.addView(col);
        root.addView(sc, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);
    }

    private LinearLayout card(String title, String desc, String copyText) {
        LinearLayout c = Ui.card(this);
        c.setOrientation(LinearLayout.HORIZONTAL);
        c.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = Ui.dp(this, 8);
        c.setLayoutParams(lp);

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        c.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView t = new TextView(this);
        t.setText(title);
        t.setTextSize(15);
        t.setTextColor(Ui.TEXT);
        t.setTypeface(null, android.graphics.Typeface.BOLD);
        col.addView(t);

        TextView d = new TextView(this);
        d.setText(desc);
        d.setTextSize(12);
        d.setTextColor(Ui.TEXT_SUB);
        d.setPadding(0, Ui.dp(this, 3), 0, 0);
        col.addView(d);

        TextView btn = new TextView(this);
        btn.setText("复制");
        btn.setTextSize(13);
        btn.setTextColor(Ui.TEXT);
        btn.setGravity(Gravity.CENTER);
        btn.setBackground(Ui.roundStroke(this, Ui.CARD, 10, 0x333C3C43, 1.5f));
        btn.setOnClickListener(v -> {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("copy", copyText));
            Toast.makeText(this, "已复制", Toast.LENGTH_SHORT).show();
        });
        c.addView(btn, new LinearLayout.LayoutParams(Ui.dp(this, 56), Ui.dp(this, 34)));
        return c;
    }

    private LinearLayout row(String a, String bb, String cc) { return card(a, bb, cc); }
}
