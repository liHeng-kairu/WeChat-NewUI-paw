package com.wechatglass.m3;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Material 3 Expressive dialog, hand-drawn with the official M3 tokens:
 * 28dp container corners, surfaceContainerHigh container, headlineSmall title,
 * bodyMedium supporting text and labelLarge text actions. Container elevation
 * 3 (6dp) per the M3E spec.
 */
public final class M3EDialog {

    private M3EDialog() {
    }

    public static Dialog showMessage(Activity activity, CharSequence title, CharSequence message,
                                     String positive, Runnable onPositive,
                                     String neutral, Runnable onNeutral,
                                     String negative, Runnable onNegative,
                                     boolean positiveIsError) {
        return showMessage(activity, title, message, positive, onPositive, neutral, onNeutral,
                negative, onNegative, positiveIsError, true);
    }

    public static Dialog showMessage(Activity activity, CharSequence title, CharSequence message,
                                     String positive, Runnable onPositive,
                                     String neutral, Runnable onNeutral,
                                     String negative, Runnable onNegative,
                                     boolean positiveIsError, boolean dismissOnAction) {
        TextView body = new TextView(activity);
        M3Type.apply(body, M3Type.BODY_MEDIUM);
        body.setText(message);
        M3ColorScheme scheme = M3Theme.colors(activity);
        body.setTextColor(scheme.onSurfaceVariant);
        return show(activity, title, body, positive, onPositive, neutral, onNeutral,
                negative, onNegative, positiveIsError, dismissOnAction);
    }

    public static Dialog show(final Activity activity, CharSequence title, View content,
                              String positive, final Runnable onPositive,
                              String neutral, final Runnable onNeutral,
                              String negative, final Runnable onNegative,
                              boolean positiveIsError) {
        return show(activity, title, content, positive, onPositive, neutral, onNeutral,
                negative, onNegative, positiveIsError, true);
    }

    public static Dialog show(final Activity activity, CharSequence title, View content,
                              String positive, final Runnable onPositive,
                              String neutral, final Runnable onNeutral,
                              String negative, final Runnable onNegative,
                              boolean positiveIsError, boolean dismissOnAction) {
        final M3ColorScheme scheme = M3Theme.colors(activity);
        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);

        int gap = M3Theme.dp(activity, 24f);
        LinearLayout outer = new LinearLayout(activity);
        outer.setOrientation(LinearLayout.VERTICAL);
        outer.setPadding(gap, M3Theme.dp(activity, 16f), gap, M3Theme.dp(activity, 16f));

        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        int pad = M3Theme.dp(activity, 24f);
        card.setPadding(pad, pad, pad, M3Theme.dp(activity, 16f));
        Drawable container = M3Drawable.fill(activity, scheme.surfaceContainerHigh,
                M3Shape.EXTRA_LARGE);
        card.setBackground(container);
        card.setElevation(M3Theme.dp(activity, 6f));
        outer.addView(card, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        if (title != null && title.length() > 0) {
            TextView titleView = new TextView(activity);
            M3Type.apply(titleView, M3Type.HEADLINE_SMALL, true);
            titleView.setText(title);
            titleView.setTextColor(scheme.onSurface);
            card.addView(titleView, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        if (content != null) {
            LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cp.topMargin = title == null || title.length() == 0 ? 0 : M3Theme.dp(activity, 16f);
            card.addView(content, cp);
        }

        LinearLayout actions = new LinearLayout(activity);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams ap = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ap.topMargin = M3Theme.dp(activity, 24f);
        card.addView(actions, ap);

        addAction(activity, actions, dialog, negative, onNegative, scheme.primary,
                dismissOnAction);
        addAction(activity, actions, dialog, neutral, onNeutral, scheme.primary,
                dismissOnAction);
        addAction(activity, actions, dialog, positive, onPositive,
                positiveIsError ? scheme.error : scheme.primary, dismissOnAction);

        dialog.setContentView(outer);
        dialog.show();
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            WindowManager.LayoutParams lp = window.getAttributes();
            lp.dimAmount = 0.40f;
            window.setAttributes(lp);
            int width = activity.getResources().getDisplayMetrics().widthPixels
                    - M3Theme.dp(activity, 48f);
            width = Math.min(width, M3Theme.dp(activity, 560f));
            window.setLayout(width, WindowManager.LayoutParams.WRAP_CONTENT);
        }
        // Let the caller see the dialog reference through the click handlers.
        dialog.setOnShowListener(d -> {
            if (window != null) {
                int width = activity.getResources().getDisplayMetrics().widthPixels
                        - M3Theme.dp(activity, 48f);
                width = Math.min(width, M3Theme.dp(activity, 560f));
                window.setLayout(width, WindowManager.LayoutParams.WRAP_CONTENT);
            }
        });
        return dialog;
    }

    private static void addAction(Activity activity, LinearLayout row, final Dialog dialog,
                                  String text, final Runnable action, int color,
                                  boolean dismissOnAction) {
        if (text == null || text.length() == 0) {
            return;
        }
        TextView button = new TextView(activity);
        M3Type.apply(button, M3Type.LABEL_LARGE, true);
        button.setText(text);
        button.setTextColor(color);
        button.setGravity(Gravity.CENTER);
        button.setMinHeight(M3Theme.dp(activity, 40f));
        button.setPadding(M3Theme.dp(activity, 12f), M3Theme.dp(activity, 8f),
                M3Theme.dp(activity, 12f), M3Theme.dp(activity, 8f));
        button.setBackground(M3Drawable.ripple(activity, color,
                M3Drawable.fill(activity, Color.TRANSPARENT, M3Shape.FULL), M3Shape.FULL));
        button.setClickable(true);
        button.setFocusable(true);
        button.setOnClickListener(v -> {
            if (action != null) {
                action.run();
            }
            if (dismissOnAction) {
                dialog.dismiss();
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.leftMargin = M3Theme.dp(activity, 8f);
        row.addView(button, lp);
    }
}
