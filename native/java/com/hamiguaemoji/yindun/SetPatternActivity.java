package com.hamiguaemoji.yindun;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/** 设置图案解锁：画两次，一致才保存 */
public class SetPatternActivity extends Activity {

    private PatternView pv;
    private TextView hint;
    private String first = null;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Ui.BG);
        root.setPadding(Ui.dp(this, 16), 0, Ui.dp(this, 16), Ui.dp(this, 20));
        root.addView(Ui.topBar(this, "设置图案", this::finish));

        LinearLayout card = Ui.card(this);
        hint = new TextView(this);
        hint.setText("请绘制解锁图案（至少连接 4 个点）");
        hint.setTextSize(13);
        hint.setTextColor(Ui.TEXT_SUB);
        hint.setGravity(Gravity.CENTER);
        card.addView(hint);

        pv = new PatternView(this);
        card.addView(pv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 300)));

        pv.setOnPattern(path -> {
            if (first == null) {
                first = path;
                hint.setText("再画一次确认");
                pv.reset();
            } else if (first.equals(path)) {
                try {
                    Session.vault.rekey("pat:" + path);
                    new Store(SetPatternActivity.this).setUnlockMode("pattern");
                    toast("图案已设置");
                    finish();
                } catch (Exception e) {
                    toast("保存失败：" + e.getMessage());
                }
            } else {
                first = null;
                hint.setText("两次不一致，重新绘制（至少 4 点）");
                pv.reset();
            }
        });

        root.addView(card);
        setContentView(root);
    }

    void toast(String s) { Toast.makeText(this, s, Toast.LENGTH_SHORT).show(); }
}
