package com.hamiguaemoji.yindun;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/** 从第三方迁移（page-migrate）：两段说明 + 8 条导入源（顺序按老板定的清单） */
public class MigrateActivity extends Activity {

    private static final String[][] SOURCES = {
            {"Chrome / Edge", "设置 → 密码 → 导出密码，得到 CSV"},
            {"账号本子", "应用内导出 JSON（仅作导入源）"},
            {"Bitwarden", "工具 → 导出 vault → .csv"},
            {"LastPass", "高级选项 → 导出 → CSV"},
            {"1Password", "导出 → CSV（需输入主密码）"},
            {"通用 CSV", "列顺序：名称 / 账号 / 密码 / 备注"},
            {"KeePass", "导出 → CSV"},
            {"其他 JSON", "含平台、账号、密码字段的 JSON"}
    };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Ui.BG);
        root.setPadding(Ui.dp(this, 16), 0, Ui.dp(this, 16), Ui.dp(this, 20));
        root.addView(Ui.topBar(this, "从第三方迁移", this::finish));

        ScrollView sc = new ScrollView(this);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);

        TextView h1 = Ui.para(this, "选择你现在用的密码管理器，按指引导出成 CSV / JSON 后导入。文件只在本机解析，不会上传。");
        col.addView(h1);

        TextView h2 = Ui.para(this, "导入只会取平台、账号、密码和 TOTP 密钥；标签、收藏、时间戳等字段会被丢弃，无法识别的字段会并入备注。");
        LinearLayout.LayoutParams h2lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        h2lp.topMargin = Ui.dp(this, 10);
        h2lp.bottomMargin = Ui.dp(this, 14);
        col.addView(h2, h2lp);

        for (int i = 0; i < SOURCES.length; i++) {
            col.addView(row(i + 1, SOURCES[i][0], SOURCES[i][1]));
        }

        TextView pick = new TextView(this);
        pick.setText("选择文件");
        pick.setTextSize(15);
        pick.setTextColor(Color.WHITE);
        pick.setTypeface(null, android.graphics.Typeface.BOLD);
        pick.setGravity(Gravity.CENTER);
        pick.setBackground(Ui.round(this, Ui.BRAND, 14));
        pick.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.setType("*/*");
            i.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(i, 2001);
        });
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 50));
        plp.topMargin = Ui.dp(this, 14);
        col.addView(pick, plp);

        sc.addView(col);
        root.addView(sc, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);
    }

    private LinearLayout row(int no, String name, String desc) {
        LinearLayout card = Ui.card(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = Ui.dp(this, 6);
        card.setLayoutParams(lp);

        TextView idx = new TextView(this);
        idx.setText(String.valueOf(no));
        idx.setTextSize(13);
        idx.setTextColor(Ui.TEXT_SUB);
        idx.setGravity(Gravity.CENTER);
        idx.setBackground(Ui.round(this, Ui.AVATAR_BG, 8));
        card.addView(idx, new LinearLayout.LayoutParams(Ui.dp(this, 26), Ui.dp(this, 26)));

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(Ui.dp(this, 10), 0, 0, 0);
        card.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView t = new TextView(this);
        t.setText(name);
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
        return card;
    }

    @Override
    protected void onActivityResult(int req, int res, android.content.Intent data) {
        super.onActivityResult(req, res, data);
        if (req != 2001 || res != RESULT_OK || data == null || data.getData() == null) return;
        try (java.io.InputStream is = getContentResolver().openInputStream(data.getData())) {
            java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = is.read(buf)) > 0) bo.write(buf, 0, n);
            if (bo.size() > 4 * 1024 * 1024) { toast("文件超过 4 MB，已拒绝"); return; }
            if (Session.vault == null) { toast("保险库未解锁"); return; }
            int added = ThirdParty.importText(Session.vault, bo.toString("UTF-8"));
            toast("已导入 " + added + " 条");
            finish();
        } catch (Exception e) {
            toast("导入失败：" + e.getMessage());
        }
    }

    void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }
}
