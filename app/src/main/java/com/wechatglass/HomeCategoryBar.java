package com.wechatglass;

import android.content.Context;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import com.wechatglass.liquidnav.LiquidCategoryBarView;

/**
 * The home category switch: 好友 / 群聊 / 微信 as one AndroidLiquidGlass capsule.
 *
 * <p>The visual implementation lives in {@link LiquidCategoryBarView}. Keeping
 * this small Java facade preserves the existing HomeGlassHook integration.
 */
final class HomeCategoryBar extends FrameLayout {

    static final int HEIGHT_DP = 40;

    interface OnSelect {
        void onSelect(int mode);
    }

    private final LiquidCategoryBarView content;
    private OnSelect onSelect;

    HomeCategoryBar(Context context, ViewGroup backdrop, boolean night,
                    String[] labels, int mode) {
        super(context);
        setClipChildren(false);
        setClipToPadding(false);

        com.wechatglass.m3.M3ColorScheme scheme =
                com.wechatglass.m3.M3Theme.colors(context);
        content = new LiquidCategoryBarView(context, backdrop, labels, mode, night,
                scheme.primary, scheme.onPrimary,
                night ? 0xFFE8E8E8 : 0xFF333333);
        content.setOnCategorySelected(new LiquidCategoryBarView.OnCategorySelected() {
            @Override
            public void onCategorySelected(int index) {
                if (onSelect != null) {
                    onSelect.onSelect(index);
                }
            }
        });
        addView(content, new LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
    }

    void setOnSelect(OnSelect listener) {
        onSelect = listener;
    }

    int mode() {
        return content.mode();
    }

    void setNight(boolean night) {
        content.setNight(night);
    }

    void refreshBackdrop() {
        content.refreshBackdrop();
    }
}
