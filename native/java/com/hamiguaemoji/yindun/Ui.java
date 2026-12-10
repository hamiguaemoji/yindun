package com.hamiguaemoji.yindun;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

/** 统一界面样式：照 HTML 版 CSS 一比一 */
public final class Ui {

    // 配色（取自 index.html）
    public static final int BG        = 0xFFF2F2F7;
    public static final int CARD      = 0xFFFFFFFF;
    public static int BRAND     = 0xFF1C1C1E;
    public static final int TEXT      = 0xFF1C1C1E;
    public static final int TEXT_SUB  = 0xFF8E8E93;
    public static final int PLACEHOLD = 0xFFB0B0B5;
    public static final int DANGER    = 0xFFFF3B30;
    public static final int LINK      = 0xFF007AFF;
    public static final int SEP       = 0xFFE5E5EA;
    public static final int ARROW     = 0xFFC7C7CC;
    public static final int AVATAR_BG = 0x141C1C1E;
    public static final int CHIP_BG   = 0xFFF2F2F7;

    // 欢迎页（原版 #page-welcome 的 linear-gradient(160deg,#0f172a,#1e1b4b)）
    public static final int WELCOME_TOP    = 0xFF0F172A;
    public static final int WELCOME_BOTTOM = 0xFF1E1B4B;
    public static final int WHITE          = 0xFFFFFFFF;
    public static final int WHITE_SUB      = 0xB3FFFFFF; // rgba(255,255,255,.7)
    public static final int WHITE_STROKE   = 0x47FFFFFF; // rgba(255,255,255,.28)

    /** 从本地偏好恢复主题色（默认黑） */
    public static void loadTheme(android.content.Context c) {
        BRAND = new Store(c).themeColor();
    }

    private Ui() {}

    public static int dp(Context c, float v) {
        return (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, v,
                c.getResources().getDisplayMetrics());
    }

    public static GradientDrawable round(Context c, int color, float radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(c, radiusDp));
        return g;
    }

    public static GradientDrawable roundStroke(Context c, int color, float radiusDp, int strokeColor, float strokeDp) {
        GradientDrawable g = round(c, color, radiusDp);
        g.setStroke(dp(c, strokeDp), strokeColor);
        return g;
    }

    /** 白卡片：圆角 16 + 淡阴影 */
    public static LinearLayout card(Context c) {
        LinearLayout v = new LinearLayout(c);
        v.setOrientation(LinearLayout.VERTICAL);
        v.setBackground(round(c, CARD, 16));
        v.setPadding(dp(c, 18), dp(c, 16), dp(c, 18), dp(c, 16));
        v.setElevation(dp(c, 1.5f));
        return v;
    }

    public static LinearLayout.LayoutParams cardLp(Context c) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(dp(c, 16), dp(c, 5), dp(c, 16), dp(c, 5));
        return lp;
    }

    public static TextView title(Context c, String text, float sizeSp) {
        TextView t = new TextView(c);
        t.setText(text);
        t.setTextSize(sizeSp);
        t.setTextColor(TEXT);
        t.setTypeface(null, android.graphics.Typeface.BOLD);
        return t;
    }

    public static TextView sub(Context c, String text, float sizeSp) {
        TextView t = new TextView(c);
        t.setText(text);
        t.setTextSize(sizeSp);
        t.setTextColor(TEXT_SUB);
        return t;
    }

    public static TextView label(Context c, String text) {
        TextView t = new TextView(c);
        t.setText(text);
        t.setTextSize(13);
        t.setTextColor(TEXT_SUB);
        t.setPadding(dp(c, 4), 0, 0, dp(c, 7));
        return t;
    }

    /** 主按钮：黑底白字 */
    public static Button btnPrimary(Context c, String text) {
        Button b = new Button(c);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(15);
        b.setTextColor(Color.WHITE);
        b.setTypeface(null, android.graphics.Typeface.BOLD);
        b.setBackground(round(c, BRAND, 12));
        b.setStateListAnimator(null);
        b.setMinHeight(dp(c, 48));
        return b;
    }

    /** 次按钮：白底 + 描边 */
    public static Button btnGhost(Context c, String text) {
        Button b = new Button(c);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(15);
        b.setTextColor(TEXT);
        b.setTypeface(null, android.graphics.Typeface.BOLD);
        b.setBackground(roundStroke(c, CARD, 12, 0x333C3C43, 1.5f));
        b.setStateListAnimator(null);
        b.setMinHeight(dp(c, 48));
        return b;
    }

    public static Button btnDanger(Context c, String text) {
        Button b = btnPrimary(c, text);
        b.setBackground(round(c, DANGER, 12));
        return b;
    }

    /** 输入框：白底圆角，浅灰占位 */
    public static EditText input(Context c, String hint, int inputType) {
        EditText e = new EditText(c);
        e.setHint(hint);
        e.setHintTextColor(PLACEHOLD);
        e.setTextColor(TEXT);
        e.setTextSize(15);
        e.setInputType(inputType);
        e.setBackground(roundStroke(c, CARD, 12, SEP, 1f));
        e.setPadding(dp(c, 14), dp(c, 12), dp(c, 14), dp(c, 12));
        return e;
    }

    /** 平台头像方块：显示首字 */
    public static TextView avatar(Context c, String name) {
        TextView t = new TextView(c);
        String s = (name == null || name.isEmpty()) ? "?" : name.substring(0, 1).toUpperCase();
        t.setText(s);
        t.setTextSize(17);
        t.setTextColor(BRAND);
        t.setTypeface(null, android.graphics.Typeface.BOLD);
        t.setGravity(Gravity.CENTER);
        t.setBackground(round(c, AVATAR_BG, 12));
        int sz = dp(c, 40);
        t.setLayoutParams(new LinearLayout.LayoutParams(sz, sz));
        return t;
    }

    /** 欢迎页背景：linear-gradient(160deg,#0f172a,#1e1b4b) */
    public static GradientDrawable welcomeBg(Context c) {
        return new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{WELCOME_TOP, WELCOME_BOTTOM});
    }

    /** 欢迎页主按钮：白底 + 深紫字（半径 14，高 50） */
    public static TextView btnWhite(Context c, String text) {
        TextView b = new TextView(c);
        b.setText(text);
        b.setTextSize(15);
        b.setTextColor(WELCOME_BOTTOM);
        b.setTypeface(null, android.graphics.Typeface.BOLD);
        b.setGravity(Gravity.CENTER);
        b.setBackground(round(c, WHITE, 14));
        b.setClickable(true);
        return b;
    }

    /** 欢迎页次按钮：透明底 + 白描边（1.5px rgba(255,255,255,.28)） */
    public static TextView btnOutlineWhite(Context c, String text) {
        TextView b = new TextView(c);
        b.setText(text);
        b.setTextSize(15);
        b.setTextColor(WHITE);
        b.setTypeface(null, android.graphics.Typeface.BOLD);
        b.setGravity(Gravity.CENTER);
        b.setBackground(roundStroke(c, 0x00000000, 14, WHITE_STROKE, 1.5f));
        b.setClickable(true);
        return b;
    }


    /** 统一顶栏：‹ 38dp 白圆钮 + 24sp 粗标题（原版 .topbar.plain + .brand） */
    public static LinearLayout topBar(final android.app.Activity a, String title, final Runnable onBack) {
        LinearLayout bar = new LinearLayout(a);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(a, -4), dp(a, 8), 0, dp(a, 14));

        TextView back = new TextView(a);
        back.setText("\u2039");
        back.setTextSize(15);
        back.setTextColor(TEXT);
        back.setGravity(Gravity.CENTER);
        back.setBackground(round(a, CARD, 19));
        back.setElevation(dp(a, 1));
        back.setOnClickListener(v -> onBack.run());
        bar.addView(back, new LinearLayout.LayoutParams(dp(a, 38), dp(a, 38)));

        TextView t = new TextView(a);
        t.setText(title);
        t.setTextSize(24);
        t.setTextColor(TEXT);
        t.setTypeface(null, android.graphics.Typeface.BOLD);
        t.setPadding(dp(a, 12), 0, 0, 0);
        bar.addView(t);
        return bar;
    }

    /** 普通说明段 13sp 灰 */
    public static TextView para(Context c, String text) {
        TextView t = new TextView(c);
        t.setText(text);
        t.setTextSize(13);
        t.setTextColor(TEXT_SUB);
        t.setLineSpacing(dp(c, 3), 1f);
        return t;
    }

    /** 顶部安全区留白 */
    public static View topSpace(Context c) {
        View v = new View(c);
        v.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(c, 8)));
        return v;
    }

    public static LinearLayout column(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setBackgroundColor(BG);
        return l;
    }
}
