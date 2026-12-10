package com.hamiguaemoji.yindun;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

/** 3×3 图案连线控件：至少连 4 点，回调 "0-1-2-5" 这样的路径 */
public class PatternView extends View {

    public interface OnPattern { void onComplete(String path); }

    private final Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final List<Integer> picked = new ArrayList<>();
    private float[] cx = new float[9];
    private float[] cy = new float[9];
    private float r;
    private float lastX, lastY;
    private boolean drawing;
    private OnPattern cb;

    public PatternView(Context c) {
        super(c);
        dot.setColor(0xFFC7C7CC);
        ring.setColor(0xFF1C1C1E);
        ring.setStyle(Paint.Style.STROKE);
        ring.setStrokeWidth(Ui.dp(c, 2));
        line.setColor(0xFF1C1C1E);
        line.setStrokeWidth(Ui.dp(c, 3));
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeCap(Paint.Cap.ROUND);
    }

    public void setOnPattern(OnPattern cb) { this.cb = cb; }

    public void reset() {
        picked.clear();
        drawing = false;
        invalidate();
    }

    @Override
    protected void onSizeChanged(int w, int h, int ow, int oh) {
        super.onSizeChanged(w, h, ow, oh);
        float size = Math.min(w, h);
        float pad = size * 0.16f;
        float step = (size - pad * 2) / 2f;
        r = size * 0.055f;
        for (int i = 0; i < 9; i++) {
            cx[i] = pad + (i % 3) * step;
            cy[i] = pad + (i / 3) * step;
        }
    }

    @Override
    protected void onDraw(Canvas cv) {
        for (int i = 0; i < 9; i++) cv.drawCircle(cx[i], cy[i], r, picked.contains(i) ? ring : dot);
        for (int i = 1; i < picked.size(); i++) {
            int a = picked.get(i - 1), b = picked.get(i);
            cv.drawLine(cx[a], cy[a], cx[b], cy[b], line);
        }
        if (drawing && !picked.isEmpty()) {
            int a = picked.get(picked.size() - 1);
            cv.drawLine(cx[a], cy[a], lastX, lastY, line);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        lastX = e.getX();
        lastY = e.getY();
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                picked.clear();
                drawing = true;
                hit(e.getX(), e.getY());
                break;
            case MotionEvent.ACTION_MOVE:
                hit(e.getX(), e.getY());
                break;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                drawing = false;
                if (picked.size() >= 4 && cb != null) {
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < picked.size(); i++) {
                        if (i > 0) sb.append('-');
                        sb.append(picked.get(i));
                    }
                    cb.onComplete(sb.toString());
                } else if (picked.size() > 0) {
                    picked.clear();
                }
                break;
        }
        invalidate();
        return true;
    }

    private void hit(float x, float y) {
        for (int i = 0; i < 9; i++) {
            float dx = x - cx[i], dy = y - cy[i];
            if (dx * dx + dy * dy <= (r * 2.2f) * (r * 2.2f)) {
                if (!picked.contains(i)) picked.add(i);
                return;
            }
        }
    }
}
