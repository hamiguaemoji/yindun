package com.hamiguaemoji.yindun;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Map;

public class SettingsActivity extends Activity {

    private static final int REQ_EXPORT = 1001;
    private static final int REQ_IMPORT = 1002;

    private Vault vault;
    private byte[] pendingExport;
    private String pendingName;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        vault = Session.vault;
        if (vault == null) { finish(); return; }
        buildUi();
    }

    private void buildUi() {
        ScrollView sc = new ScrollView(this);
        sc.setBackgroundColor(Ui.BG);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), 0, dp(16), dp(28));
        sc.addView(root);

        // 顶栏：‹ 白圆钮 + 设置
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(-4), dp(8), 0, dp(14));

        TextView back = new TextView(this);
        back.setText("‹");
        back.setTextSize(15);
        back.setTextColor(Ui.TEXT);
        back.setGravity(Gravity.CENTER);
        back.setBackground(Ui.round(this, Ui.CARD, 19));
        back.setElevation(dp(1));
        back.setOnClickListener(v -> finish());
        bar.addView(back, new LinearLayout.LayoutParams(dp(38), dp(38)));

        TextView title = new TextView(this);
        title.setText("设置");
        title.setTextSize(24);
        title.setTextColor(Ui.TEXT);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setPadding(dp(12), 0, 0, 0);
        bar.addView(title);
        root.addView(bar);

        group(root, "数据与迁移");
        item(root, "📤", "导出加密备份", "生成 .yindun 文件，需独立备份密码", false, () -> askExportPwd());
        item(root, "📥", "导入加密备份", "从 .yindun 恢复，上限 4 MB", false, () -> {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.setType("*/*");
            i.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(i, REQ_IMPORT);
        });
        item(root, "📄", "导出第三方 CSV", "8 种格式，可迁往其他密码管理器", false, () -> pickCsvFormat());
        item(root, "🔄", "从第三方迁移", "支持第三方 CSV 与账号本子 JSON", false, () -> startActivity(new Intent(this, MigrateActivity.class)));

        group(root, "工具");
        item(root, "🎲", "密码生成器", "按强度规则生成可用密码", false, () -> startActivity(new Intent(this, GeneratorActivity.class)));
        item(root, "🩺", "安全体检", "查重复密码、弱密码与未开二步验证", false, () -> startActivity(new Intent(this, SecurityActivity.class)));
        item(root, "🎨", "自定义外观", "主题色与显示偏好", false, () -> startActivity(new Intent(this, AppearanceActivity.class)));

        group(root, "安全与密码");
        item(root, "🔑", "解锁方式", "自定义密码 / 六位数字 / 图案连线", false, () -> pickUnlockMode());
        item(root, "⏱", "自动锁", autoLockLabel(), false, () -> pickAutoLock());
        item(root, "🔑", "修改主密码", "至少 6 位", false, () -> askChangePwd());
        item(root, "⚠️", "重置保险库", "", true, () -> confirmReset());

        group(root, "合规与隐私");
        item(root, "📄", "用户协议", "清空全部数据，不可恢复", false, () -> openDoc("用户协议", R.raw.terms));
        item(root, "🔒", "隐私政策", "使用条款与免责声明", false, () -> openDoc("隐私政策", R.raw.about));
        item(root, "📋", "个人信息收集清单", "数据处理与权限说明", false, () -> openDoc("个人信息收集清单", R.raw.infolist));

        group(root, "应用与关于");
        item(root, "💬", "意见反馈", "问题、建议或使用疑问", false, () -> startActivity(new Intent(this, FeedbackActivity.class)));
        item(root, "ℹ️", "关于隐盾", "版本信息与更新日志", false, () -> startActivity(new Intent(this, AboutActivity.class)));

        setContentView(sc);
    }

    private void group(LinearLayout parent, String name) {
        TextView t = new TextView(this);
        t.setText(name);
        t.setTextSize(12);
        t.setTextColor(Ui.TEXT_SUB);
        t.setPadding(dp(4), dp(18), 0, dp(7));
        parent.addView(t);
    }

    private void item(LinearLayout parent, String icon, String name, String desc, boolean danger, Runnable action) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(Ui.round(this, Ui.CARD, 16));
        row.setPadding(dp(18), dp(14), dp(16), dp(14));
        row.setElevation(dp(1));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(6));
        parent.addView(row, lp);

        TextView ico = new TextView(this);
        ico.setText(icon);
        ico.setTextSize(15);
        ico.setGravity(Gravity.CENTER);
        ico.setBackground(Ui.round(this, Ui.AVATAR_BG, 8));
        row.addView(ico, new LinearLayout.LayoutParams(dp(30), dp(30)));

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(12), 0, dp(8), 0);
        row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView n = new TextView(this);
        n.setText(name);
        n.setTextSize(15);
        n.setTextColor(danger ? Ui.DANGER : Ui.TEXT);
        n.setTypeface(null, android.graphics.Typeface.BOLD);
        col.addView(n);

        if (!desc.isEmpty()) {
            TextView d = new TextView(this);
            d.setText(desc);
            d.setTextSize(12);
            d.setTextColor(Ui.TEXT_SUB);
            d.setPadding(0, dp(3), 0, 0);
            col.addView(d);
        }

        TextView arrow = new TextView(this);
        arrow.setText("›");
        arrow.setTextSize(20);
        arrow.setTextColor(Ui.ARROW);
        row.addView(arrow);

        if (action != null) row.setOnClickListener(v -> action.run());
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

    private String autoLockLabel() {
        int s2 = new Store(this).autoLockSeconds();
        if (s2 <= 0) return "已关闭";
        if (s2 < 60) return "离开 " + s2 + " 秒后上锁";
        return "离开 " + (s2 / 60) + " 分钟后上锁";
    }

    private void pickUnlockMode() {
        final String[] labels = {"自定义密码（字母数字符号）", "六位数字密码", "图案连线（3×3，至少 4 点）"};
        new AlertDialog.Builder(this)
                .setTitle("解锁方式")
                .setItems(labels, (d, which) -> {
                    if (which == 0) askNewPassword();
                    else if (which == 1) askNewPin();
                    else startActivity(new Intent(this, SetPatternActivity.class));
                })
                .show();
    }

    private void askNewPassword() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22), dp(6), dp(22), 0);
        EditText a = plain("新的自定义密码（≥6 位）", true);
        EditText b2 = plain("再输一次", true);
        box.addView(a);
        box.addView(b2);
        new AlertDialog.Builder(this)
                .setTitle("改为自定义密码")
                .setView(box)
                .setNegativeButton("取消", null)
                .setPositiveButton("确定", (d, w) -> {
                    String p1 = a.getText().toString(), p2 = b2.getText().toString();
                    if (p1.length() < 6) { toast("至少 6 位"); return; }
                    if (!p1.equals(p2)) { toast("两次不一致"); return; }
                    try {
                        vault.rekey(p1);
                        new Store(this).setUnlockMode("pwd");
                        toast("已改为自定义密码");
                        buildUi();
                    } catch (Exception e) { toast("失败：" + e.getMessage()); }
                })
                .show();
    }

    private void askNewPin() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(22), dp(6), dp(22), 0);
        EditText a = plain("六位数字（例如 258013）", true);
        EditText b2 = plain("再输一次", true);
        box.addView(a);
        box.addView(b2);
        new AlertDialog.Builder(this)
                .setTitle("改为六位数字")
                .setView(box)
                .setNegativeButton("取消", null)
                .setPositiveButton("确定", (d, w) -> {
                    String p1 = a.getText().toString(), p2 = b2.getText().toString();
                    if (!p1.matches("\\d{6}")) { toast("必须是 6 位数字"); return; }
                    if (!p1.equals(p2)) { toast("两次不一致"); return; }
                    try {
                        vault.rekey("pin:" + p1);
                        new Store(this).setUnlockMode("pin");
                        toast("已改为六位数字");
                        buildUi();
                    } catch (Exception e) { toast("失败：" + e.getMessage()); }
                })
                .show();
    }

    private void pickAutoLock() {
        final int[] secs = {0, 30, 60, 300};
        final String[] labels = {"关闭", "30 秒", "1 分钟", "5 分钟"};
        new AlertDialog.Builder(this)
                .setTitle("自动锁")
                .setItems(labels, (d, which) -> {
                    new Store(this).setAutoLockSeconds(secs[which]);
                    toast("已设为：" + labels[which]);
                    buildUi2();
                })
                .show();
    }

    private void pickCsvFormat() {
        final String[] labels = new String[ThirdParty.FORMATS.length];
        for (int i = 0; i < labels.length; i++) labels[i] = ThirdParty.FORMATS[i][1];
        new AlertDialog.Builder(this)
                .setTitle("导出为哪种格式")
                .setItems(labels, (d, which) -> {
                    String id = ThirdParty.FORMATS[which][0];
                    try {
                        pendingExport = ThirdParty.exportCsv(vault.entries, id).getBytes("UTF-8");
                        pendingName = ThirdParty.fileNameFor(id);
                        Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                        i.addCategory(Intent.CATEGORY_OPENABLE);
                        i.setType("text/csv");
                        i.putExtra(Intent.EXTRA_TITLE, pendingName);
                        startActivityForResult(i, REQ_EXPORT);
                    } catch (Exception e) {
                        toast("导出失败：" + e.getMessage());
                    }
                })
                .show();
    }

    /** 重新渲染当前页面（设置项文字会变） */
    private void buildUi2() {
        buildUi();
    }

    private void askChangePwd() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(20), dp(8), dp(20), 0);
        EditText oldP = plain("当前主密码", true);
        EditText newP = plain("新主密码（≥6 位）", true);
        box.addView(oldP);
        box.addView(newP);
        new AlertDialog.Builder(this)
                .setTitle("修改主密码")
                .setView(box)
                .setNegativeButton("取消", null)
                .setPositiveButton("确定", (d, w) -> {
                    String o = oldP.getText().toString(), n = newP.getText().toString();
                    if (n.length() < 6) { toast("新主密码至少 6 位"); return; }
                    try {
                        vault.changePassword(o, n);
                        toast("主密码已修改");
                    } catch (Exception e) {
                        toast(e.getMessage());
                    }
                })
                .show();
    }

    private void askExportPwd() {
        EditText et = plain("备份密码（可留空 = 用主密码）", true);
        new AlertDialog.Builder(this)
                .setTitle("导出加密备份")
                .setMessage("备份文件需要这个密码才能导入，记牢。")
                .setView(et)
                .setNegativeButton("取消", null)
                .setPositiveButton("导出", (d, w) -> {
                    final String pwd = et.getText().toString();
                    if (pwd.isEmpty()) { toast("请设置备份密码"); return; }
                    try {
                        pendingExport = vault.exportYindun(pwd);
                        pendingName = "隐盾备份_" + System.currentTimeMillis() + ".yindun";
                        Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                        i.addCategory(Intent.CATEGORY_OPENABLE);
                        i.setType("application/octet-stream");
                        i.putExtra(Intent.EXTRA_TITLE, pendingName);
                        startActivityForResult(i, REQ_EXPORT);
                    } catch (Exception e) {
                        toast("导出失败：" + e.getMessage());
                    }
                })
                .show();
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (res != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        if (req == REQ_EXPORT) {
            try (OutputStream os = getContentResolver().openOutputStream(uri)) {
                if (os == null) throw new Exception("无法写入");
                os.write(pendingExport);
                os.flush();
                toast("已导出 " + (pendingExport.length / 1024) + " KB");
            } catch (Exception e) {
                toast("写入失败：" + e.getMessage());
            }
        } else if (req == REQ_IMPORT) {
            try (InputStream is = getContentResolver().openInputStream(uri)) {
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                byte[] buf = new byte[8192];
                int n;
                while ((n = is.read(buf)) > 0) bos.write(buf, 0, n);
                final byte[] file = bos.toByteArray();
                if (file.length > 4 * 1024 * 1024) { toast("文件超过 4MB，已拒绝"); return; }
                EditText et = plain("备份密码", true);
                new AlertDialog.Builder(this)
                        .setTitle("导入加密备份")
                        .setMessage("请输入导出时设置的备份密码。")
                        .setView(et)
                        .setNegativeButton("取消", null)
                        .setPositiveButton("导入", (d, w) -> {
                            try {
                                String json = Crypto.readYindun(file, et.getText().toString());
                                int added = vault.importJson(json);
                                toast(added > 0 ? ("已导入 " + added + " 条") : "没有新记录（可能已存在）");
                                buildUi();
                            } catch (Exception e2) {
                                toast(e2.getMessage());
                            }
                        })
                        .show();
            } catch (Exception e) {
                toast("读取失败：" + e.getMessage());
            }
        }
    }

    private void confirmReset() {
        new AlertDialog.Builder(this)
                .setTitle("重置保险库")
                .setMessage("此操作不可逆：所有账号、密码、TOTP 将被永久删除。确定继续？")
                .setNegativeButton("取消", null)
                .setPositiveButton("继续", (d, w) -> new AlertDialog.Builder(this)
                        .setTitle("最后确认")
                        .setMessage("真的确定销毁全部数据吗？没有任何办法找回。")
                        .setNegativeButton("取消", null)
                        .setPositiveButton("确认销毁", (d2, w2) -> {
                            new Store(this).clearVault();
                            new Lock(this).clearAll();
                            Session.vault = null;
                            toast("已销毁");
                            goHome();
                        })
                        .show())
                .show();
    }

    private EditText plain(String hint, boolean pwd) {
        EditText et = new EditText(this);
        et.setHint(hint);
        et.setInputType(pwd
                ? (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD)
                : InputType.TYPE_CLASS_TEXT);
        return et;
    }

    private void openDoc(String title, int raw) {
        Intent i = new Intent(this, DocActivity.class);
        i.putExtra("title", title);
        i.putExtra("raw", raw);
        startActivity(i);
    }

    private void goHome() {
        Intent i = new Intent(this, MainActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }
    void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }
}
