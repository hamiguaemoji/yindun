package com.hamiguaemoji.yindun;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** 安全体检（1.3.0 新增）：重复密码 / 弱密码 / 未开二步验证，全部本地计算 */
public class SecurityActivity extends Activity {

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Ui.BG);
        root.setPadding(Ui.dp(this, 16), 0, Ui.dp(this, 16), Ui.dp(this, 20));
        root.addView(Ui.topBar(this, "安全体检", this::finish));

        Vault v = Session.vault;
        if (v == null) { finish(); return; }

        List<Map<String, Object>> entries = v.entries;
        Map<String, Integer> pwdCount = new HashMap<>();
        List<String> weak = new ArrayList<>();
        List<String> dup = new ArrayList<>();
        int noTotp = 0;

        for (Map<String, Object> e : entries) {
            String p = Json.s(e, "password");
            String name = Json.s(e, "platform");
            if (p.isEmpty()) continue;
            pwdCount.put(p, pwdCount.containsKey(p) ? pwdCount.get(p) + 1 : 1);
            if (isWeak(p)) weak.add(name);
            if (Json.s(e, "totp").isEmpty()) noTotp++;
        }
        Set<String> counted = new HashSet<>();
        for (Map.Entry<String, Integer> en : pwdCount.entrySet()) {
            if (en.getValue() > 1 && counted.add(en.getKey())) dup.add("共 " + en.getValue() + " 个账号共用");
        }

        int total = entries.size();
        int score = 100 - dup.size() * 10 - weak.size() * 8 - Math.min(20, noTotp * 2);
        if (total == 0) score = 100;
        score = Math.max(0, Math.min(100, score));

        ScrollView sc = new ScrollView(this);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);

        LinearLayout head = Ui.card(this);
        TextView s1 = new TextView(this);
        s1.setText(String.valueOf(score));
        s1.setTextSize(44);
        s1.setTypeface(null, android.graphics.Typeface.BOLD);
        s1.setTextColor(score >= 80 ? 0xFF34C759 : (score >= 50 ? 0xFFFF9500 : Ui.DANGER));
        s1.setGravity(Gravity.CENTER);
        head.addView(s1);

        TextView s2 = new TextView(this);
        s2.setText(score >= 80 ? "很稳，继续保持" : (score >= 50 ? "还行，有几处要处理" : "风险偏高，建议先改这几条"));
        s2.setTextSize(13);
        s2.setTextColor(Ui.TEXT_SUB);
        s2.setGravity(Gravity.CENTER);
        s2.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 8));
        head.addView(s2);

        TextView s3 = new TextView(this);
        s3.setText("共 " + total + " 条记录，全部在本机计算，不上传");
        s3.setTextSize(12);
        s3.setTextColor(Ui.TEXT_SUB);
        s3.setGravity(Gravity.CENTER);
        head.addView(s3);
        col.addView(head);

        col.addView(metric("重复密码", dup.size() + " 组", dup.isEmpty() ? "没有两个账号共用同一个密码" : "同一条密码用在多个地方，一个泄露全崩"));
        col.addView(metric("弱密码", weak.size() + " 条", weak.isEmpty() ? "长度和构成都过关" : "长度不足 8 位或纯数字，最容易被撞库"));
        col.addView(metric("未开二步验证", noTotp + " 条", noTotp == 0 ? "所有条目都填了 TOTP" : "加一层 TOTP，密码被偷也不至于丢号"));

        TextView tip = Ui.para(this, "体检只统计本机数据，不做任何网络请求。改进建议：优先修重复密码，其次是打开二步验证。");
        tip.setPadding(0, Ui.dp(this, 14), 0, 0);
        col.addView(tip);

        sc.addView(col);
        root.addView(sc, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);
    }

    private LinearLayout metric(String title, String value, String desc) {
        LinearLayout card = Ui.card(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = Ui.dp(this, 8);
        card.setLayoutParams(lp);

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);

        TextView t = new TextView(this);
        t.setText(title);
        t.setTextSize(15);
        t.setTextColor(Ui.TEXT);
        t.setTypeface(null, android.graphics.Typeface.BOLD);
        top.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView v = new TextView(this);
        v.setText(value);
        v.setTextSize(14);
        v.setTextColor(Ui.TEXT_SUB);
        top.addView(v);
        card.addView(top);

        TextView d = new TextView(this);
        d.setText(desc);
        d.setTextSize(12);
        d.setTextColor(Ui.TEXT_SUB);
        d.setPadding(0, Ui.dp(this, 5), 0, 0);
        card.addView(d);
        return card;
    }

    private boolean isWeak(String p) {
        if (p.length() < 8) return true;
        if (p.matches("\\d+")) return true;
        String low = p.toLowerCase();
        return low.contains("123456") || low.contains("password") || low.contains("qwerty")
                || low.contains("abc123") || low.equals("11111111");
    }

    void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }
}
