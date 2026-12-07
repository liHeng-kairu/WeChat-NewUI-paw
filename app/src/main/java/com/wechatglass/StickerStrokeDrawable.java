package com.wechatglass;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

/**
 * Thin rounded outline drawn over a sticker / emoji image. The radius matches the
 * sticker's rounded-rect clip so the stroke hugs the visible image edge.
 */
final class StickerStrokeDrawable extends Drawable {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private float radius;

    StickerStrokeDrawable(float radius, int color, float widthPx) {
        this.radius = radius;
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(widthPx);
        paint.setColor(color);
    }

    void setRadius(float radius) {
        this.radius = radius;
    }

    void setStrokeColor(int color) {
        paint.setColor(color);
    }

    @Override
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        if (bounds.isEmpty()) {
            return;
        }
        float inset = paint.getStrokeWidth() / 2f;
        rect.set(bounds.left + inset, bounds.top + inset,
                bounds.right - inset, bounds.bottom - inset);
        canvas.drawRoundRect(rect, radius, radius, paint);
    }

    @Override
    public void setAlpha(int alpha) {
        paint.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        paint.setColorFilter(colorFilter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
