package com.wechatglass;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.drawable.GradientDrawable;

/** Neutral Miuix / HyperOS-style palette used by the module's settings app. */
final class Miuix {

    private Miuix() {
    }

    static boolean dark(Context context) {
        return (context.getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
    }

    static int background(Context context) {
        return dark(context) ? 0xFF0F0F10 : 0xFFF3F3F5;
    }

    static int card(Context context) {
        return dark(context) ? 0xFF1C1C1E : 0xFFFFFFFF;
    }

    static int text(Context context) {
        return dark(context) ? 0xFFF2F2F7 : 0xFF1A1A1A;
    }

    static int secondary(Context context) {
        return dark(context) ? 0xFF9A9AA3 : 0xFF7C7C84;
    }

    /** Muted lavender section labels used by Miuix lists. */
    static int section(Context context) {
        return dark(context) ? 0xFF9C97B2 : 0xFF85819A;
    }

    static int accent(Context context) {
        return dark(context) ? 0xFF6FA8FF : 0xFF3482FF;
    }

    static int line(Context context) {
        return dark(context) ? 0xFF2C2C2F : 0xFFE6E6E9;
    }

    static GradientDrawable round(Context context, int color, float radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radiusDp * context.getResources().getDisplayMetrics().density);
        return d;
    }
}
