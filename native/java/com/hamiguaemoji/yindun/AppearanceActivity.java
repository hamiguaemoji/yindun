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

/** 自定义外观（page-appearance）：预览 + 预设色板 + 恢复默认 */
public class AppearanceActivity extends Activity {

    private static final int[] PRESETS = {
            0xFF1C1C1E, 0xFF007AFF, 0xFF34C759, 0xFFFF9500,
            0xFFFF3B30, 0xFF5856D6, 0xFF00BCD4, 0xFFE91E63
    };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Ui.BG);
        root.setPadding(Ui.dp(this, 16), 0, Ui.dp(this, 16), Ui.dp(this, 20));
        root.addView(Ui.topBar(this, "自定义外观", this::finish));

        ScrollView sc = new ScrollView(this);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);

        // 预览
        LinearLayout card1 = Ui.card(this);
        TextView t1 = new TextView(this);
        t1.setText("预览效果");
        t1.setTextSize(15);
        t1.setTextColor(Ui.TEXT);
        t1.setTypeface(null, android.graphics.Typeface.BOLD);
        card1.addView(t1);

        TextView demo = new TextView(this);
        demo.setText("按钮文字会自动切换黑/白以保持可读");
        demo.setTextSize(15);
        demo.setTextColor(Color.WHITE);
        demo.setTypeface(null, android.graphics.Typeface.BOLD);
        demo.setGravity(Gravity.CENTER);
        demo.setBackground(Ui.round(this, Ui.BRAND, 14));
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 48));
        dlp.topMargin = Ui.dp(this, 12);
        card1.addView(demo, dlp);
        col.addView(card1);

        // 色板
        LinearLayout card2 = Ui.card(this);
        TextView t2 = new TextView(this);
        t2.setText("预设色板");
        t2.setTextSize(15);
        t2.setTextColor(Ui.TEXT);
        t2.setTypeface(null, android.graphics.Typeface.BOLD);
        card2.addView(t2);

        LinearLayout grid1 = new LinearLayout(this);
        grid1.setOrientation(LinearLayout.HORIZONTAL);
        grid1.setPadding(0, Ui.dp(this, 14), 0, 0);
        LinearLayout grid2 = new LinearLayout(this);
        grid2.setOrientation(LinearLayout.HORIZONTAL);
        grid2.setPadding(0, Ui.dp(this, 12), 0, 0);

        for (int i = 0; i < PRESETS.length; i++) {
            final int color = PRESETS[i];
            TextView dot = new TextView(this);
            dot.setBackground(Ui.round(this, color, 20));
            LinearLayout.LayoutParams dlp2 = new LinearLayout.LayoutParams(Ui.dp(this, 40), Ui.dp(this, 40));
            dlp2.rightMargin = Ui.dp(this, 12);
            dot.setLayoutParams(dlp2);
            dot.setOnClickListener(v -> {
                demo.setBackground(Ui.round(this, color, 14));
                demo.setTextColor(lu(color) > 0.6 ? Ui.TEXT : Color.WHITE);
                new Store(AppearanceActivity.this).setThemeColor(color);
                Ui.BRAND = color;
                toast("已应用 #" + String.format("%06X", color & 0xFFFFFF));
            });
            (i < 4 ? grid1 : grid2).addView(dot);
        }
        card2.addView(grid1);
        card2.addView(grid2);
        col.addView(card2);

        TextView reset = new TextView(this);
        reset.setText("恢复默认配色");
        reset.setTextSize(15);
        reset.setTextColor(Ui.TEXT);
        reset.setTypeface(null, android.graphics.Typeface.BOLD);
        reset.setGravity(Gravity.CENTER);
        reset.setBackground(Ui.roundStroke(this, Ui.CARD, 14, 0x333C3C43, 1.5f));
        reset.setOnClickListener(v -> {
            new Store(this).setThemeColor(0xFF1C1C1E);
            Ui.BRAND = 0xFF1C1C1E;
            demo.setBackground(Ui.round(this, Ui.BRAND, 14));
            demo.setTextColor(Color.WHITE);
            toast("已恢复默认配色");
        });
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 50));
        rlp.topMargin = Ui.dp(this, 14);
        col.addView(reset, rlp);

        sc.addView(col);
        root.addView(sc, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);
    }

    /** 简易亮度判断，决定按钮文字用黑还是白 */
    private double lu(int c) {
        return (0.299 * ((c >> 16) & 0xFF) + 0.587 * ((c >> 8) & 0xFF) + 0.114 * (c & 0xFF)) / 255.0;
    }

    void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }
}
