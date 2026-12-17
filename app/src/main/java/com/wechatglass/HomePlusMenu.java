package com.wechatglass;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import com.wechatglass.m3.M3ColorScheme;
import com.wechatglass.m3.M3Drawable;
import com.wechatglass.m3.M3Shape;
import com.wechatglass.m3.M3Theme;

/**
 * Bottom-anchored copy of WeChat's native plus popup. The rows and click
 * actions still come from the native PlusSubMenuHelper adapter, so no entry
 * (group chat, add friend, scan, pay) is reimplemented; only the popup is
 * placed above the liquid tab bar instead of under the top-right plus.
 */
final class HomePlusMenu {

    private HomePlusMenu() {
    }

    static boolean show(final Activity activity, final Object menu, BaseAdapter adapter) {
        if (activity == null || menu == null || adapter == null
                || adapter.getCount() <= 0) {
            return false;
        }
        final M3ColorScheme scheme = M3Theme.colors(activity);
        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setCanceledOnTouchOutside(true);

        int margin = Math.round(12f * activity.getResources().getDisplayMetrics().density);
        FrameLayout root = new FrameLayout(activity);
        root.setPadding(margin, 0, margin, margin);

        LinearLayout card = new LinearLayout(activity);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(M3Drawable.fill(activity, scheme.surfaceContainerHigh,
                M3Shape.EXTRA_LARGE));
        card.setElevation(Math.round(6f * activity.getResources().getDisplayMetrics().density));
        int pad = Math.round(8f * activity.getResources().getDisplayMetrics().density);
        card.setPadding(pad, pad, pad, pad);
        final android.widget.ListView clickParent = new android.widget.ListView(activity);

        for (int i = 0; i < adapter.getCount(); i++) {
            final int position = i;
            View row = adapter.getView(i, null, card);
            if (row == null) {
                continue;
            }
            row.setClickable(true);
            row.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    try {
                        de.robv.android.xposed.XposedHelpers.callMethod(menu,
                                "onItemClick", clickParent, v, position, (long) position);
                    } catch (Throwable ignored) {
                    }
                    try {
                        dialog.dismiss();
                    } catch (Throwable ignored) {
                    }
                }
            });
            card.addView(row, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        root.addView(card, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        dialog.setContentView(root);
        dialog.show();
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            WindowManager.LayoutParams lp = window.getAttributes();
            lp.gravity = Gravity.BOTTOM;
            lp.width = WindowManager.LayoutParams.MATCH_PARENT;
            lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
            lp.dimAmount = 0.35f;
            window.setAttributes(lp);
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.WRAP_CONTENT);
        }
        return true;
    }
}
