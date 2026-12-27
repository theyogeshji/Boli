package com.theyogeshji.boli;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.View;

/**
 * Tactile hold-to-talk control: circular signal-red button on the left paired with
 * a bordered LED dot-matrix waveform display bar on the right. Zero allocations in onDraw.
 */
final class MicView extends View {
    static final int IDLE = 0, LISTENING = 1, WORKING = 2;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF box = new RectF();
    private final float[] levels = new float[20];
    private int state = IDLE;
    volatile float level;

    MicView(Context c) {
        super(c);
        setContentDescription("Hold to talk");
    }

    void setState(int s) {
        if (s == LISTENING) { java.util.Arrays.fill(levels, 0); level = 0; }
        state = s;
        invalidate();
    }

    @Override protected void onDraw(Canvas g) {
        float d = getResources().getDisplayMetrics().density;
        float padX = 10 * d;
        float btnD = Math.min(68 * d, getHeight() - 12 * d);
        float btnR = btnD / 2f;
        float mid = getHeight() / 2f;
        float gap = 12 * d;

        float btnCx = padX + btnR;
        float waveLeft = padX + btnD + gap;
        float waveRight = getWidth() - padX;
        float waveH = Math.min(62 * d, btnD);
        float waveTop = mid - waveH / 2f;

        // Ambient halo behind tactile red button while listening/working
        paint.setStyle(Paint.Style.FILL);
        if (state != IDLE) {
            paint.setColor(0x38EB253B);
            g.drawCircle(btnCx, mid, btnR + 6 * d, paint);
        }

        // Tactile circular signal-red hold-to-talk button
        paint.setColor(state == LISTENING ? 0xFFFF2F47 : Theme.RED);
        g.drawCircle(btnCx, mid, state == LISTENING ? btnR * 0.96f : btnR, paint);

        // Minimal crisp white 5-bar voice emblem centered in the red circle
        paint.setColor(0xFFFFFFFF);
        float barW = 3.4f * d, barGap = 6.2f * d;
        float[] emblem = { 0.16f, 0.34f, 0.50f, 0.30f, 0.16f };
        float startEx = btnCx - ((emblem.length - 1) * barGap) / 2f;
        for (int i = 0; i < emblem.length; i++) {
            float bh = btnD * emblem[i];
            float bx = startEx + i * barGap - barW / 2f;
            box.set(bx, mid - bh / 2f, bx + barW, mid + bh / 2f);
            g.drawRoundRect(box, barW / 2f, barW / 2f, paint);
        }

        // Right LED dot-matrix waveform capsule
        box.set(waveLeft, waveTop, waveRight, waveTop + waveH);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Theme.CARD);
        g.drawRoundRect(box, waveH / 2f, waveH / 2f, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.1f * d);
        paint.setColor(state != IDLE ? 0x88EB253B : Theme.BORDER);
        g.drawRoundRect(box, waveH / 2f, waveH / 2f, paint);
        paint.setStyle(Paint.Style.FILL);

        if (state == LISTENING) {
            System.arraycopy(levels, 1, levels, 0, levels.length - 1);
            levels[levels.length - 1] = level;
        }

        // 20 columns x up to 7 stacked circular LED dots
        float innerPad = 18 * d;
        float usableW = Math.max(20 * d, (waveRight - waveLeft) - innerPad * 2f);
        float stepX = usableW / (levels.length - 1);
        float startX = waveLeft + innerPad;
        float dotR = Math.min(2.1f * d, stepX * 0.32f);
        float dotStep = 6.2f * d;
        double time = System.nanoTime() / 1e9;

        for (int i = 0; i < levels.length; i++) {
            double wave = Math.sin(time * 9.0 - i * 0.52);
            int halfDots;
            boolean redCol;
            if (state == WORKING) {
                halfDots = (int) Math.round(0.4 + 2.5 * Math.max(0, wave));
                redCol = wave > 0.15;
            } else if (state == LISTENING) {
                double shaped = levels[i] * (0.72 + 0.28 * wave);
                halfDots = Math.min(3, (int) Math.round(shaped * 3.4));
                redCol = levels[i] > 0.16f && (i % 5 != 3 || levels[i] > 0.45f);
            } else {
                // Idle subtle hardware ambient pattern (static, zero timer)
                int p = (i * 7 + 3) % 5;
                halfDots = (p == 2 || p == 3) ? 1 : 0;
                redCol = (i == 9 || i == 10 || i == 4 || i == 15);
            }

            float cx = startX + i * stepX;
            for (int row = -3; row <= 3; row++) {
                int dist = Math.abs(row);
                int col;
                if (dist <= halfDots) {
                    if (redCol) col = state == IDLE ? 0x99EB253B : Theme.RED;
                    else col = dist == 0 ? (state == IDLE ? 0xAA8E8E93 : Theme.INK) : 0xFFAAAAB0;
                } else {
                    if (dist <= 1) col = Theme.LED_OFF;
                    else continue;
                }
                paint.setColor(col);
                g.drawCircle(cx, mid + row * dotStep, dotR, paint);
            }
        }

        if (state != IDLE) postInvalidateDelayed(33);
    }
}
