package com.hamiguaemoji.yindun;

import android.app.Activity;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** 协议/清单长文页：标题 + 白卡 + 逐段正文（文本来自原版，逐字搬运） */
public class DocActivity extends Activity {

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        String title = getIntent().getStringExtra("title");
        int raw = getIntent().getIntExtra("raw", 0);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Ui.BG);
        root.setPadding(Ui.dp(this, 16), 0, Ui.dp(this, 16), Ui.dp(this, 20));

        root.addView(Ui.topBar(this, title == null ? "" : title, this::finish));

        ScrollView sc = new ScrollView(this);
        LinearLayout card = Ui.card(this);
        TextView t = new TextView(this);
        t.setTextSize(13.5f);
        t.setTextColor(Ui.TEXT);
        t.setLineSpacing(Ui.dp(this, 5), 1f);
        t.setText(readRaw(raw));
        card.addView(t);
        sc.addView(card);

        root.addView(sc, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);
    }

    private String readRaw(int id) {
        if (id == 0) return "";
        try (java.io.InputStream is = getResources().openRawResource(id)) {
            java.io.ByteArrayOutputStream bo = new java.io.ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = is.read(buf)) > 0) bo.write(buf, 0, n);
            return bo.toString("UTF-8");
        } catch (Exception e) {
            return "";
        }
    }
}
