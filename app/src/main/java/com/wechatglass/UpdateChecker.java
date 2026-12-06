package com.wechatglass;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Checks the LSPosed public repo for a newer release and prompts once per
 * version. The user can skip a version, or check manually at any time.
 */
final class UpdateChecker {

    /** Official LSPosed module repo (owned by LSPosed, not the author). */
    private static final String API =
            "https://api.github.com/repos/Xposed-Modules-Repo/"
                    + "io.github.yingxingyswx_design.wechatglass/releases/latest";

    private static final String PREFS = "settings";
    private static final String KEY_SKIP = "update_skip_code";
    private static final String KEY_LAST = "update_last_check2";
    private static final long CHECK_INTERVAL_MS = 24L * 60L * 60L * 1000L;

    private UpdateChecker() {
    }

    /** Parsed release. */
    static final class Release {
        int code;
        String name;
        String notes;
        String pageUrl;
        String apkUrl;
    }

    interface Callback {
        void onResult(Release release);
    }

    /** Auto check: at most once a day, and never for a skipped version. */
    static void maybeAutoCheck(final Activity activity) {
        long last = activity.getSharedPreferences(PREFS, 0)
                .getLong(KEY_LAST, 0L);
        if (System.currentTimeMillis() - last < CHECK_INTERVAL_MS) {
            return;
        }
        check(activity, false);
    }

    /** Manual check from the settings button. */
    static void checkNow(final Activity activity) {
        check(activity, true);
    }

    private static void check(final Activity activity, final boolean manual) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                final Release release = fetch();
                final boolean fetched = release != null;
                android.util.Log.i("WeChatGlassUpdate", "check result="
                        + (release == null ? "failed"
                        : release.name + " code=" + release.code));
                activity.getSharedPreferences(PREFS, 0).edit()
                        .putLong(KEY_LAST, System.currentTimeMillis()).apply();
                new Handler(Looper.getMainLooper()).post(new Runnable() {
                    @Override
                    public void run() {
                        if (activity.isFinishing()) {
                            return;
                        }
                        if (!fetched) {
                            if (manual) {
                                toast(activity, "检查更新失败，请检查网络");
                            }
                            return;
                        }
                        showIfNewer(activity, release, manual);
                    }
                });
            }
        }, "wxglass-update").start();
    }

    private static void showIfNewer(final Activity activity, final Release release,
                                    boolean manual) {
        if (release.code <= ModuleVersion.CODE) {
            if (manual) {
                toast(activity, "已是最新版本 " + ModuleVersion.NAME);
            }
            return;
        }
        int skipped = activity.getSharedPreferences(PREFS, 0)
                .getInt(KEY_SKIP, -1);
        if (!manual && release.code == skipped) {
            return;
        }
        String notes = release.notes == null ? "" : release.notes.trim();
        if (notes.length() > 900) {
            notes = notes.substring(0, 900) + "…";
        }
        String message = "当前版本：" + ModuleVersion.NAME
                + "\n最新版本：" + release.name
                + (notes.isEmpty() ? "" : "\n\n" + notes);
        new AlertDialog.Builder(activity)
                .setTitle("发现新版本")
                .setMessage(message)
                .setPositiveButton("前往更新", (dialog, which) -> {
                    try {
                        activity.startActivity(new Intent(Intent.ACTION_VIEW,
                                Uri.parse(release.apkUrl != null
                                        ? release.apkUrl : release.pageUrl)));
                    } catch (Throwable ignored) {
                        toast(activity, "没有可用的浏览器");
                    }
                })
                .setNeutralButton("跳过此版本", (dialog, which) -> {
                    activity.getSharedPreferences(PREFS, 0).edit()
                            .putInt(KEY_SKIP, release.code).apply();
                    toast(activity, "已跳过 " + release.name);
                })
                .setNegativeButton("稍后", null)
                .show();
    }

    private static void toast(Context context, String text) {
        android.widget.Toast.makeText(context, text, android.widget.Toast.LENGTH_SHORT).show();
    }

    private static void logDns(String host) {
        try {
            java.net.InetAddress[] all = java.net.InetAddress.getAllByName(host);
            android.util.Log.i("WeChatGlassUpdate", "dns " + host + " -> "
                    + (all.length > 0 ? all[0].getHostAddress() : "empty"));
        } catch (Throwable t) {
            android.util.Log.e("WeChatGlassUpdate", "dns " + host + " failed", t);
        }
    }

    private static Release fetch() {
        logDns("www.baidu.com");
        logDns("api.github.com");
        HttpURLConnection connection = null;
        try {
            URL url = new URL(API);
            connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(8000);
            connection.setReadTimeout(8000);
            connection.setRequestProperty("Accept", "application/vnd.github+json");
            connection.setRequestProperty("User-Agent", "WeChatNewUI-Updater");
            int responseCode = connection.getResponseCode();
            android.util.Log.i("WeChatGlassUpdate", "http=" + responseCode);
            if (responseCode != 200) {
                return null;
            }
            StringBuilder body = new StringBuilder();
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream(), "UTF-8"));
            String line;
            while ((line = reader.readLine()) != null) {
                body.append(line);
            }
            reader.close();

            JSONObject json = new JSONObject(body.toString());
            Release release = new Release();
            release.name = json.optString("tag_name", "");
            release.notes = json.optString("body", "");
            release.pageUrl = json.optString("html_url", "");
            release.code = parseCode(release.name);

            JSONArray assets = json.optJSONArray("assets");
            if (assets != null) {
                for (int i = 0; i < assets.length(); i++) {
                    JSONObject asset = assets.optJSONObject(i);
                    if (asset == null) {
                        continue;
                    }
                    String assetName = asset.optString("name", "");
                    if (assetName.endsWith(".apk")) {
                        release.apkUrl = asset.optString("browser_download_url", null);
                        break;
                    }
                }
            }
            return release;
        } catch (Throwable t) {
            android.util.Log.e("WeChatGlassUpdate",
                    "fetch failed: " + t.getClass().getName() + ": " + t.getMessage(), t);
            return null;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    /** Tag format is "&lt;versionCode&gt;-&lt;versionName&gt;", e.g. 12-1.3.4.release. */
    private static int parseCode(String tag) {
        if (tag == null) {
            return -1;
        }
        int dash = tag.indexOf('-');
        String head = dash > 0 ? tag.substring(0, dash) : tag;
        try {
            return Integer.parseInt(head.replaceAll("[^0-9]", ""));
        } catch (Throwable ignored) {
            return -1;
        }
    }
}
