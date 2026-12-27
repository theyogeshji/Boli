package com.theyogeshji.boli;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.widget.TextView;

/** Tactile Signal Hardware palette & lightweight drawable helpers (API 23+). */
final class Theme {
    static final int BACK = 0xFF0D0D0F, CARD = 0xFF161619, CARD_HIGH = 0xFF232328,
            BAR = 0xFF141416, BORDER = 0xFF2A2A2F, BORDER_HIGH = 0xFF42424A,
            RED = 0xFFEB253B, GREEN = 0xFF2CC86E,
            INK = 0xFFF4F4F6, MUTED = 0xFF8E8E93, LED_OFF = 0xFF323238;

    static int dp(Context c, float v) { return Math.round(v * c.getResources().getDisplayMetrics().density); }

    static GradientDrawable round(Context c, int colour, float radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(colour);
        d.setCornerRadius(dp(c, radius));
        return d;
    }

    static GradientDrawable box(Context c, int fill, int border, float radius, float strokeDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(dp(c, radius));
        d.setStroke(Math.max(1, dp(c, strokeDp)), border);
        return d;
    }

    static GradientDrawable badge(Context c, int tintRgb) {
        GradientDrawable d = new GradientDrawable();
        d.setColor((0x1E << 24) | (tintRgb & 0x00FFFFFF));
        d.setCornerRadius(dp(c, 12));
        d.setStroke(Math.max(1, dp(c, 1)), (0x66 << 24) | (tintRgb & 0x00FFFFFF));
        return d;
    }

    static TextView label(Context c, String text, float sp, int colour) {
        TextView t = new TextView(c);
        t.setText(text);
        t.setTextSize(sp);
        t.setTextColor(colour);
        return t;
    }

    static TextView bold(Context c, String text, float sp, int colour) {
        TextView t = label(c, text, sp, colour);
        t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    static TextView brand(Context c, float sp) {
        SpannableString s = new SpannableString("BOLI.");
        s.setSpan(new ForegroundColorSpan(RED), 4, 5, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        TextView t = bold(c, "", sp, INK);
        t.setText(s);
        t.setLetterSpacing(0.04f);
        return t;
    }
}
