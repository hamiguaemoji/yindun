package com.hamiguaemoji.yindun;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.LinkedHashMap;
import java.util.Map;

public class EditActivity extends Activity {

    private Vault vault;
    private int index = -1;
    private String editId = null;
    private EditText fPlatform, fAccount, fPassword, fTotp, fNote;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        vault = Session.vault;
        if (vault == null) { finish(); return; }
        index = getIntent().getIntExtra("index", -1);
        editId = getIntent().getStringExtra("id");
        buildUi();
        if (index >= 0) load();
    }

    private void buildUi() {
        ScrollView sc = new ScrollView(this);
        sc.setBackgroundColor(Ui.BG);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), 0, dp(16), dp(28));
        sc.addView(root);

        // 顶栏：‹ 白圆钮 + 标题 24sp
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
        title.setText(index >= 0 ? "编辑账号" : "添加账号");
        title.setTextSize(24);
        title.setTextColor(Ui.TEXT);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        title.setPadding(dp(12), 0, 0, 0);
        bar.addView(title);
        root.addView(bar);

        fPlatform = field(root, "平台名称", "例如：GitHub、微信、银行卡", InputType.TYPE_CLASS_TEXT, false);
        fAccount = field(root, "账号", "账号 / 邮箱 / 手机号", InputType.TYPE_CLASS_TEXT, false);

        // 密码：输入框 + 👁
        fieldLabel(root, "密码");
        LinearLayout pwdRow = inputRow(root);
        fPassword = pwdInput(pwdRow, "密码", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        TextView eye = ghostSmall(pwdRow, "👁");
        eye.setOnClickListener(v -> {
            boolean hidden = fPassword.getTransformationMethod() instanceof android.text.method.PasswordTransformationMethod;
            fPassword.setTransformationMethod(hidden ? null : android.text.method.PasswordTransformationMethod.getInstance());
        });

        // TOTP：输入框 + 📷
        fieldLabel(root, "TOTP 密钥（可选）");
        LinearLayout totpRow = inputRow(root);
        fTotp = pwdInput(totpRow, "例如：JBSWY3DPEHPK3PXP", InputType.TYPE_CLASS_TEXT);
        TextView cam = ghostSmall(totpRow, "📷");
        cam.setOnClickListener(v -> toast("扫码需要相机组件，1.4.1 接；现在可直接粘贴 otpauth 链接或密钥"));

        TextView hint = new TextView(this);
        hint.setText("支持粘贴 otpauth 链接，自动提取 secret。点击 📷 可调用相机扫码。");
        hint.setTextSize(12.5f);
        hint.setTextColor(Ui.TEXT_SUB);
        hint.setPadding(dp(4), 0, 0, dp(12));
        root.addView(hint);

        final TextView codeView = new TextView(this);
        codeView.setTextSize(13);
        codeView.setTextColor(Ui.TEXT_SUB);
        codeView.setPadding(dp(4), dp(2), 0, dp(10));
        root.addView(codeView);

        final android.os.Handler tick = new android.os.Handler(android.os.Looper.getMainLooper());
        final Runnable refreshCode = new Runnable() {
            @Override public void run() {
                String sec = fTotp.getText().toString();
                if (sec.trim().isEmpty()) {
                    codeView.setText("填了 TOTP 密钥后，这里会显示当前验证码");
                } else {
                    String code = Totp.code(sec, System.currentTimeMillis());
                    int left = Totp.remainSeconds(System.currentTimeMillis());
                    codeView.setText(code.isEmpty()
                            ? "密钥格式看不懂，检查一下是否 Base32"
                            : "当前验证码：" + code + "（" + left + " 秒后刷新）");
                }
                tick.postDelayed(this, 1000);
            }
        };
        tick.post(refreshCode);

        fNote = fieldMulti(root, "备注", "可选");

        TextView save = new TextView(this);
        save.setText("保存");
        save.setTextSize(15);
        save.setTextColor(Color.WHITE);
        save.setTypeface(null, android.graphics.Typeface.BOLD);
        save.setGravity(Gravity.CENTER);
        save.setBackground(Ui.round(this, Ui.BRAND, 14));
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(50));
        slp.topMargin = dp(18);
        root.addView(save, slp);
        save.setOnClickListener(v -> doSave());

        if (index >= 0) {
            TextView del = new TextView(this);
            del.setText("删除这条");
            del.setTextSize(14);
            del.setTextColor(Ui.DANGER);
            del.setGravity(Gravity.CENTER);
            del.setPadding(0, dp(16), 0, 0);
            root.addView(del);
            del.setOnClickListener(v -> confirmDelete());
        }

        setContentView(sc);
    }

    private void fieldLabel(LinearLayout parent, String text) {
        TextView l = new TextView(this);
        l.setText(text);
        l.setTextSize(13);
        l.setTextColor(Ui.TEXT_SUB);
        l.setPadding(dp(4), 0, 0, dp(7));
        parent.addView(l);
    }

    private LinearLayout inputRow(LinearLayout parent) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(12);
        parent.addView(row, lp);
        return row;
    }

    private EditText pwdInput(LinearLayout row, String hint, int inputType) {
        EditText et = new EditText(this);
        et.setHint(hint);
        et.setHintTextColor(Ui.PLACEHOLD);
        et.setTextColor(Ui.TEXT);
        et.setTextSize(16);
        et.setSingleLine(true);
        et.setInputType(inputType);
        et.setBackground(Ui.round(this, 0xFFF2F2F7, 14));
        et.setPadding(dp(16), dp(14), dp(16), dp(14));
        row.addView(et, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return et;
    }

    private TextView ghostSmall(LinearLayout row, String glyph) {
        TextView b = new TextView(this);
        b.setText(glyph);
        b.setTextSize(15);
        b.setGravity(Gravity.CENTER);
        b.setBackground(Ui.roundStroke(this, Ui.CARD, 12, 0x333C3C43, 1.5f));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(48), dp(48));
        lp.leftMargin = dp(8);
        row.addView(b, lp);
        return b;
    }

    private EditText field(LinearLayout parent, String label, String hint, int inputType, boolean pwd) {
        fieldLabel(parent, label);
        LinearLayout row = inputRow(parent);
        return pwdInput(row, hint, inputType);
    }

    private EditText fieldMulti(LinearLayout parent, String label, String hint) {
        fieldLabel(parent, label);
        EditText et = new EditText(this);
        et.setHint(hint);
        et.setHintTextColor(Ui.PLACEHOLD);
        et.setTextColor(Ui.TEXT);
        et.setTextSize(16);
        et.setMinLines(3);
        et.setGravity(Gravity.TOP | Gravity.START);
        et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        et.setBackground(Ui.round(this, 0xFFF2F2F7, 14));
        et.setPadding(dp(16), dp(14), dp(16), dp(14));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(12);
        parent.addView(et, lp);
        return et;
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

    private void load() {
        if (index >= vault.entries.size()) return;
        Map<String, Object> e = vault.entries.get(index);
        fPlatform.setText(Json.s(e, "platform"));
        fAccount.setText(Json.s(e, "account"));
        fPassword.setText(Json.s(e, "password"));
        fTotp.setText(Json.s(e, "totp"));
        fNote.setText(Json.s(e, "note"));
    }

    private void doSave() {
        String p = fPlatform.getText().toString().trim();
        if (p.isEmpty()) { toast("平台名称不能空"); return; }
        Map<String, Object> e;
        if (index >= 0 && index < vault.entries.size()) {
            e = vault.entries.get(index);
        } else {
            e = new LinkedHashMap<>();
            e.put("id", "e" + System.currentTimeMillis() + (int) (Math.random() * 1000));
            e.put("createdAt", System.currentTimeMillis());
            vault.entries.add(e);
        }
        e.put("platform", p);
        e.put("account", fAccount.getText().toString());
        e.put("password", fPassword.getText().toString());
        e.put("totp", fTotp.getText().toString().trim());
        e.put("note", fNote.getText().toString());
        try {
            vault.save();
            toast("已保存");
            finish();
        } catch (Exception ex) {
            toast("保存失败：" + ex.getMessage());
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("删除记录")
                .setMessage("删掉后无法恢复，确定吗？")
                .setNegativeButton("取消", null)
                .setPositiveButton("删除", (d, w) -> {
                    if (index >= 0 && index < vault.entries.size()) vault.entries.remove(index);
                    try { vault.save(); } catch (Exception ignore) { }
                    finish();
                })
                .show();
    }

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }
    void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }
}
