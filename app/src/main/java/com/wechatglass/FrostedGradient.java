package com.wechatglass;

import android.graphics.Canvas;
import android.graphics.RecordingCanvas;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.os.Build;
import android.view.View;

import java.lang.reflect.Method;
import java.util.WeakHashMap;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;

/**
 * Gradient blur for WeChat's page frosted bands.
 *
 * <p>{@code FrostedContentView} records the page into a RenderNode and blurs two
 * bands (top and bottom) with a single radius. This hook draws the same content
 * but replaces each band with two passes — a weak blur everywhere and a strong
 * blur masked towards the outer edge — which is the gradient Kimi uses.
 *
 * <p>Any failure leaves the original {@code dispatchDraw} in place: the hook only
 * suppresses the original call after the replacement has been drawn successfully.
 */
final class FrostedGradient {

    private static final String CLASS = "com.tencent.mm.ui.FrostedContentView";

    private static final String MASK_SHADER = ""
            + "uniform shader content;\n"
            + "uniform float2 size;\n"
            + "uniform float toTop;\n"
            + "half4 main(float2 p) {\n"
            + "    float t = clamp(p.y / max(size.y, 1.0), 0.0, 1.0);\n"
            + "    float w = toTop > 0.5 ? 1.0 - t : t;\n"
            + "    half4 c = content.eval(p);\n"
            + "    return half4(c.rgb * w, c.a * w);\n"
            + "}\n";

    private static final WeakHashMap<View, State> STATES = new WeakHashMap<>();

    private FrostedGradient() {
    }

    static void install(ClassLoader cl) {
        try {
            XposedHelpers.findAndHookMethod(CLASS, cl, "dispatchDraw", Canvas.class,
                    new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) {
                            View view = (View) param.thisObject;
                            Canvas canvas = (Canvas) param.args[0];
                            try {
                                Method method = param.method instanceof Method
                                        ? (Method) param.method : null;
                                if (method != null && draw(view, canvas, method)) {
                                    param.setResult(null);
                                }
                            } catch (Throwable t) {
                                // Fall through to WeChat's own drawing.
                                android.util.Log.w("WeChatGlassFrost",
                                        "gradient draw failed", t);
                            }
                        }
                    });
            XposedBridge.log("WeChatGlass frosted gradient hooked");
        } catch (Throwable t) {
            XposedBridge.log("WeChatGlass frosted gradient hook failed: " + t);
        }
    }

    private static int tabOf(View view) {
        android.view.ViewParent parent = view.getParent();
        if (parent instanceof android.view.ViewGroup) {
            return ((android.view.ViewGroup) parent).indexOfChild(view);
        }
        return -1;
    }

    private static boolean draw(View view, Canvas canvas, Method method) {
        if (Build.VERSION.SDK_INT < 31 || canvas == null
                || !canvas.isHardwareAccelerated()) {
            return false;
        }
        // Only the 首页 (0) and 通讯录 (1) pages get the top gradient band.
        int tab = tabOf(view);
        if (tab != 0 && tab != 1) {
            return false;
        }
        boolean enabled = XposedHelpers.getBooleanField(view, "frostedEnabled");
        int radius = XposedHelpers.getIntField(view, "blurRadius");
        int color = XposedHelpers.getIntField(view, "frostedColor");
        int topH = XposedHelpers.getIntField(view, "topBlurAreaHeight");
        int bottomH = XposedHelpers.getIntField(view, "bottomBlurAreaHeight");
        int w = view.getWidth();
        int h = view.getHeight();
        if (w <= 0 || h <= 0) {
            return false;
        }
        if (!enabled || topH <= 0) {
            // Configure the page ourselves: a top band as tall as the app bar.
            topH = Ui.statusBarHeight(view) + Ui.dp(view.getContext(), 112f);
            bottomH = 0;
            color = 0;
            radius = 1;
            XposedHelpers.setBooleanField(view, "frostedEnabled", true);
            XposedHelpers.setIntField(view, "blurRadius", radius);
            XposedHelpers.setIntField(view, "frostedColor", color);
            XposedHelpers.setIntField(view, "topBlurAreaHeight", topH);
            XposedHelpers.setIntField(view, "bottomBlurAreaHeight", bottomH);
        }
        State state = STATES.get(view);
        if (state == null) {
            state = new State();
            STATES.put(view, state);
        }
        if (state.content == null) {
            state.content = new RenderNode("wxFrostContent");
            state.weak = new RenderNode("wxFrostWeak");
            state.strong = new RenderNode("wxFrostStrong");
            if (Build.VERSION.SDK_INT >= 33) {
                try {
                    state.mask = new RuntimeShader(MASK_SHADER);
                } catch (Throwable ignored) {
                    state.mask = null;
                }
            }
        }
        if (state.w != w || state.h != h || state.topH != topH
                || state.bottomH != bottomH) {
            state.w = w;
            state.h = h;
            state.topH = topH;
            state.bottomH = bottomH;
        }

        // Record the page exactly as WeChat does (children plus the frosted fills).
        state.content.setPosition(0, 0, w, h);
        RecordingCanvas rc = state.content.beginRecording(w, h);
        try {
            try {
                XposedBridge.invokeOriginalMethod(method, view, new Object[]{rc});
            } catch (Throwable t) {
                throw new RuntimeException(t);
            }
            if (topH > 0) {
                rc.save();
                rc.clipRect(0, 0, w, topH);
                rc.drawColor(color);
                rc.restore();
            }
            if (bottomH > 0) {
                rc.save();
                rc.clipRect(0, h - bottomH, w, h);
                rc.drawColor(color);
                rc.restore();
            }
        } finally {
            state.content.endRecording();
        }
        canvas.drawRenderNode(state.content);

        float density = view.getResources().getDisplayMetrics().density;
        int strongDp = Math.max(0, HookConfig.glassBlur(view.getContext()));
        int weakDp = Math.max(0, HookConfig.glassBlurBottom(view.getContext()));
        if (strongDp == weakDp) {
            return true; // uniform blur would just duplicate the native look
        }
        if (topH > 0) {
            drawBand(canvas, state, w, topH, 0, true, strongDp, weakDp, density);
        }
        if (bottomH > 0) {
            drawBand(canvas, state, w, bottomH, h - bottomH, false,
                    strongDp, weakDp, density);
        }
        return true;
    }

    /** Weak blur full band, then strong blur masked towards the outer edge. */
    private static void drawBand(Canvas canvas, State state, int w, int bandH,
                                 int offsetY, boolean top, int strongDp, int weakDp,
                                 float density) {
        drawPass(canvas, state, state.weak, w, bandH, offsetY, weakDp * density,
                top, false);
        drawPass(canvas, state, state.strong, w, bandH, offsetY, strongDp * density,
                top, true);
    }

    private static void drawPass(Canvas canvas, State state, RenderNode node, int w,
                                 int bandH, int offsetY, float blurDp, boolean top,
                                 boolean masked) {
        node.setPosition(0, 0, w, bandH);
        RecordingCanvas rc = node.beginRecording(w, bandH);
        rc.translate(0, -offsetY);
        rc.drawRenderNode(state.content);
        node.endRecording();

        RenderEffect effect = blurDp <= 0.5f ? null
                : RenderEffect.createBlurEffect(blurDp, blurDp, Shader.TileMode.CLAMP);
        if (masked && state.mask != null) {
            state.mask.setFloatUniform("size", w, bandH);
            state.mask.setFloatUniform("toTop", top ? 1f : 0f);
            RenderEffect mask = RenderEffect.createRuntimeShaderEffect(
                    state.mask, "content");
            effect = effect == null ? mask
                    : RenderEffect.createChainEffect(mask, effect);
        }
        node.setRenderEffect(effect);
        int save = canvas.save();
        canvas.translate(0, offsetY);
        canvas.clipRect(0, 0, w, bandH);
        canvas.drawRenderNode(node);
        canvas.restoreToCount(save);
    }

    private static final class State {
        RenderNode content;
        RenderNode weak;
        RenderNode strong;
        RuntimeShader mask;
        int w;
        int h;
        int topH;
        int bottomH;
    }
}
