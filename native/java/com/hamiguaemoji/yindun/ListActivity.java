package com.hamiguaemoji.yindun;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ListActivity extends Activity {

    private Vault vault;
    private List<Map<String, Object>> shown = new ArrayList<>();
    private BaseAdapter adapter;
    private EditText search;
    private TextView empty;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        vault = Session.vault;
        if (vault == null) { goHome(); return; }
        buildUi();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (AutoLock.checkAndLock(this)) return;
        if (Session.vault == null) { goHome(); return; }
        vault = Session.vault;
        refresh();
    }

    @Override
    protected void onPause() {
        super.onPause();
        AutoLock.onLeave(this);
    }

    private void goHome() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    private void buildUi() {
        LinearLayout root = Ui.column(this);

        // 顶栏
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(18), dp(16), dp(12), dp(8));

        TextView t = Ui.title(this, "隐盾", 22);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        bar.addView(t, tlp);

        TextView lockBtn = circleBtn("\uD83D\uDD12");
        lockBtn.setOnClickListener(v -> { Session.vault = null; goHome(); });
        bar.addView(lockBtn);

        TextView menuBtn = circleBtn("\u2630");
        menuBtn.setOnClickListener(v -> startActivity(new Intent(this, SettingsActivity.class)));
        LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(dp(40), dp(40));
        mlp.leftMargin = dp(8);
        bar.addView(menuBtn, mlp);
        root.addView(bar);

        // 搜索
        search = Ui.input(this, "\u641C\u7D22\u5E73\u53F0 / \u8D26\u53F7 / \u5907\u6CE8", android.text.InputType.TYPE_CLASS_TEXT);
        search.setSingleLine(true);
        search.setBackground(Ui.round(this, Ui.CARD, 12));
        search.setPadding(dp(14), dp(12), dp(14), dp(12));
        search.setHintTextColor(Ui.PLACEHOLD);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.setMargins(dp(16), dp(4), dp(16), dp(12));
        root.addView(search, slp);
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b2, int c) {}
            public void onTextChanged(CharSequence s, int a, int b2, int c) { refresh(); }
            public void afterTextChanged(Editable s) {}
        });

        FrameLayout fl = new FrameLayout(this);
        root.addView(fl, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        ListView lv = new ListView(this);
        lv.setDivider(null);
        lv.setSelector(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));
        lv.setClipToPadding(false);
        lv.setPadding(0, 0, 0, dp(90));
        adapter = new BaseAdapter() {
            public int getCount() { return shown.size(); }
            public Object getItem(int i) { return shown.get(i); }
            public long getItemId(int i) { return i; }
            public View getView(int pos, View cv, ViewGroup parent) {
                LinearLayout card = Ui.card(ListActivity.this);
                card.setOrientation(LinearLayout.HORIZONTAL);
                card.setGravity(Gravity.CENTER_VERTICAL);

                Map<String, Object> e = shown.get(pos);
                String platform = Json.s(e, "platform");
                String account = Json.s(e, "account");

                card.addView(Ui.avatar(ListActivity.this, platform));

                LinearLayout col = new LinearLayout(ListActivity.this);
                col.setOrientation(LinearLayout.VERTICAL);
                col.setPadding(dp(12), 0, 0, 0);
                LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                card.addView(col, clp);

                TextView p = new TextView(ListActivity.this);
                p.setText(platform);
                p.setTextSize(16);
                p.setTextColor(Ui.TEXT);
                p.setTypeface(null, android.graphics.Typeface.BOLD);
                col.addView(p);

                TextView a = new TextView(ListActivity.this);
                a.setText(account.isEmpty() ? "无账号" : account);
                a.setTextSize(13);
                a.setTextColor(Ui.TEXT_SUB);
                a.setPadding(0, dp(3), 0, 0);
                col.addView(a);

                TextView arrow = new TextView(ListActivity.this);
                arrow.setText("›");
                arrow.setTextSize(22);
                arrow.setTextColor(Ui.ARROW);
                card.addView(arrow);

                LinearLayout wrap = new LinearLayout(ListActivity.this);
                wrap.setOrientation(LinearLayout.VERTICAL);
                wrap.setLayoutParams(Ui.cardLp(ListActivity.this));
                wrap.addView(card, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                return wrap;
            }
        };
        lv.setAdapter(adapter);
        lv.setOnItemLongClickListener((parent, view, pos, id) -> {
            Map<String, Object> e = shown.get(pos);
            String pwd = Json.s(e, "password");
            if (pwd.isEmpty()) { toast("这条没有密码"); return true; }
            android.content.ClipboardManager cm =
                    (android.content.ClipboardManager) getSystemService(android.content.Context.CLIPBOARD_SERVICE);
            cm.setPrimaryClip(android.content.ClipData.newPlainText("password", pwd));
            toast("密码已复制（长按快捷复制）");
            return true;
        });
        lv.setOnItemClickListener((parent, view, pos, id) -> {
            Intent it = new Intent(this, EditActivity.class);
            it.putExtra("index", pos);
            startActivity(it);
        });
        fl.addView(lv);

        empty = new TextView(this);
        empty.setText("🗂\n\n还没有任何记录\n点击右下角的 ＋ 添加第一条账号");
        empty.setTextColor(Ui.TEXT_SUB);
        empty.setTextSize(14);
        empty.setGravity(Gravity.CENTER);
        fl.addView(empty);

        // 圆形 FAB
        TextView fab = new TextView(this);
        fab.setText("＋");
        fab.setTextSize(28);
        fab.setTextColor(Color.WHITE);
        fab.setGravity(Gravity.CENTER);
        GradientDrawable fbg = Ui.round(this, Ui.BRAND, 28);
        fab.setBackground(fbg);
        fab.setElevation(dp(6));
        FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(dp(56), dp(56));
        flp.gravity = Gravity.BOTTOM | Gravity.END;
        flp.setMargins(0, 0, dp(20), dp(24));
        fab.setLayoutParams(flp);
        fab.setOnClickListener(v -> {
            Intent it = new Intent(this, EditActivity.class);
            it.putExtra("index", -1);
            startActivity(it);
        });
        fl.addView(fab);

        setContentView(root);
        refresh();
    }

    private void refresh() {
        if (vault == null) return;
        shown = vault.search(search == null ? "" : search.getText().toString());
        if (adapter != null) adapter.notifyDataSetChanged();
        if (empty != null) empty.setVisibility(shown.isEmpty() ? View.VISIBLE : View.GONE);
    }

    /** 顶栏白色圆形按钮（原版 .icon-btn：40dp 圆形白底） */
    private TextView circleBtn(String glyph) {
        TextView t = new TextView(this);
        t.setText(glyph);
        t.setTextSize(15);
        t.setTextColor(Ui.TEXT);
        t.setGravity(Gravity.CENTER);
        t.setBackground(Ui.round(this, Ui.CARD, 20));
        t.setElevation(dp(1));
        t.setLayoutParams(new LinearLayout.LayoutParams(dp(40), dp(40)));
        return t;
    }

    void toast(String s) { android.widget.Toast.makeText(this, s, android.widget.Toast.LENGTH_SHORT).show(); }

    int dp(int v) { return Ui.dp(this, v); }
}
