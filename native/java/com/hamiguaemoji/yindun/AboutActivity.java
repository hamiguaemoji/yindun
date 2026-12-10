package com.hamiguaemoji.yindun;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/** 关于隐盾（page-about-app）：图标 + 版本 + 检查更新 + 更新日志 + 开发者/定位 */
public class AboutActivity extends Activity {

    private static final String[] CHANGELOG = {
            "V1.3.0",
            "· 补齐 1.2.0 全部功能：8 种 CSV 导出 / 8 种第三方导入（含账号本子 JSON）",
            "· 三种解锁方式：自定义密码 / 六位数字 / 图案连线，可在设置里切换",
            "· 中文拼音搜索：全拼与首字母都能搜，内置两万常用字表",
            "· 自动锁：离开 30 秒 / 1 分钟 / 5 分钟后要求重新解锁",
            "· 自定义主题色，重启后保留",
            "· TOTP 验证码实时显示（纯本地计算）",
            "· 新增「安全体检」：查重复密码、弱密码、未开二步验证",
            "· 新增列表长按快速复制密码",
            "· 安装包约 158 KB，旧版 8.51 MB",
            "· 权限与加密不变：无网络权限、PBKDF2 25 万次、AES-256-GCM"
    };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Ui.BG);
        root.setPadding(Ui.dp(this, 16), 0, Ui.dp(this, 16), Ui.dp(this, 20));
        root.addView(Ui.topBar(this, "关于隐盾", this::finish));

        ScrollView sc = new ScrollView(this);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);

        // 头部
        LinearLayout head = Ui.card(this);
        TextView shield = new TextView(this);
        shield.setText("🛡");
        shield.setTextSize(40);
        shield.setGravity(Gravity.CENTER);
        head.addView(shield);

        TextView name = new TextView(this);
        name.setText("隐盾");
        name.setTextSize(20);
        name.setTextColor(Ui.TEXT);
        name.setTypeface(null, android.graphics.Typeface.BOLD);
        name.setGravity(Gravity.CENTER);
        name.setPadding(0, Ui.dp(this, 6), 0, 0);
        head.addView(name);

        TextView ver = new TextView(this);
        ver.setText("V1.3.0");
        ver.setTextSize(13);
        ver.setTextColor(Ui.TEXT_SUB);
        ver.setGravity(Gravity.CENTER);
        ver.setPadding(0, Ui.dp(this, 4), 0, 0);
        head.addView(ver);
        col.addView(head);

        // 三个入口
        col.addView(row("🔄", "检查更新", null, () -> toast("已是最新版本（本地判断，无网络请求）")));
        col.addView(row("📋", "本机收集与不收集的信息", null, () -> openDoc("个人信息收集清单", R.raw.infolist)));
        col.addView(row("📝", "更新日志", null, () -> toast("更新日志就在下方")));

        // 更新日志
        LinearLayout log = Ui.card(this);
        TextView lt = new TextView(this);
        lt.setText("更新日志");
        lt.setTextSize(15);
        lt.setTextColor(Ui.TEXT);
        lt.setTypeface(null, android.graphics.Typeface.BOLD);
        log.addView(lt);

        StringBuilder sb = new StringBuilder();
        for (String line : CHANGELOG) sb.append(line).append('\n');
        TextView lb = new TextView(this);
        lb.setText(sb.toString().trim());
        lb.setTextSize(13);
        lb.setTextColor(Ui.TEXT_SUB);
        lb.setLineSpacing(Ui.dp(this, 4), 1f);
        lb.setPadding(0, Ui.dp(this, 10), 0, 0);
        log.addView(lb);
        col.addView(log);

        // 开发者
        LinearLayout dev = Ui.card(this);
        TextView d1 = new TextView(this);
        d1.setText("开发者");
        d1.setTextSize(15);
        d1.setTextColor(Ui.TEXT);
        d1.setTypeface(null, android.graphics.Typeface.BOLD);
        dev.addView(d1);

        TextView d2 = new TextView(this);
        d2.setText("哈密瓜EMOJI");
        d2.setTextSize(13);
        d2.setTextColor(Ui.TEXT_SUB);
        d2.setPadding(0, Ui.dp(this, 4), 0, 0);
        dev.addView(d2);

        TextView d3 = new TextView(this);
        d3.setText("产品定位");
        d3.setTextSize(15);
        d3.setTextColor(Ui.TEXT);
        d3.setTypeface(null, android.graphics.Typeface.BOLD);
        d3.setPadding(0, Ui.dp(this, 14), 0, 0);
        dev.addView(d3);

        TextView d4 = new TextView(this);
        d4.setText("纯本地、无网络、不收集任何个人信息的加密密码管理器。数据只属于你自己。");
        d4.setTextSize(13);
        d4.setTextColor(Ui.TEXT_SUB);
        d4.setLineSpacing(Ui.dp(this, 3), 1f);
        d4.setPadding(0, Ui.dp(this, 4), 0, 0);
        dev.addView(d4);
        col.addView(dev);

        sc.addView(col);
        root.addView(sc, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);
    }

    private LinearLayout row(String icon, String title, String desc, Runnable action) {
        LinearLayout c = Ui.card(this);
        c.setOrientation(LinearLayout.HORIZONTAL);
        c.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = Ui.dp(this, 6);
        c.setLayoutParams(lp);

        TextView i = new TextView(this);
        i.setText(icon);
        i.setTextSize(15);
        i.setGravity(Gravity.CENTER);
        i.setBackground(Ui.round(this, Ui.AVATAR_BG, 8));
        c.addView(i, new LinearLayout.LayoutParams(Ui.dp(this, 30), Ui.dp(this, 30)));

        TextView t = new TextView(this);
        t.setText(title);
        t.setTextSize(15);
        t.setTextColor(Ui.TEXT);
        t.setTypeface(null, android.graphics.Typeface.BOLD);
        t.setPadding(Ui.dp(this, 12), 0, 0, 0);
        c.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView arrow = new TextView(this);
        arrow.setText("›");
        arrow.setTextSize(20);
        arrow.setTextColor(Ui.ARROW);
        c.addView(arrow);

        c.setOnClickListener(v -> action.run());
        return c;
    }

    private void openDoc(String title, int raw) {
        android.content.Intent i = new android.content.Intent(this, DocActivity.class);
        i.putExtra("title", title);
        i.putExtra("raw", raw);
        startActivity(i);
    }

    void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }
}
