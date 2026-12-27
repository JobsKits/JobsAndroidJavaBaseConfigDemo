package com.jobs.androidjava.demos;

import android.annotation.SuppressLint;
import android.view.ViewGroup;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import android.text.TextUtils;

final class JobsRemoteKitsLab {
    static final String ID = "JobsRemoteKitsDemo";

    private JobsRemoteKitsLab() { }

    @SuppressLint("SetJavaScriptEnabled")
    static void render(DemoPanel panel) {
        StringBuilder html = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                panel.activity.getAssets().open("jobsremote.html"), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) html.append(line).append('\n');
        } catch (IOException missing) {
            panel.add(panel.caption(panel.t("无法加载内置微应用")));
            return;
        }
        // The exercise embeds the Wasm engine and needs neither a native bridge nor network access.
        WebView page = new WebView(panel.activity);
        page.setBackgroundColor(panel.ui.surface);
        page.getSettings().setAllowFileAccess(false);
        page.getSettings().setAllowContentAccess(false);
        page.getSettings().setBlockNetworkLoads(true);
        page.getSettings().setJavaScriptEnabled(true);
        page.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return true;
            }
        });
        panel.root.addView(page, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        panel.cleanup(() -> {
            panel.root.removeView(page);
            page.stopLoading();
            page.destroy();
        });
        // Only fill HTML text and data attributes. The script and Wasm bytes stay unchanged.
        Matcher slots = Pattern.compile("\\{\\{([^{}]+)\\}\\}").matcher(html);
        StringBuffer localized = new StringBuffer();
        while (slots.find()) {
            String key = slots.group(1);
            String value = switch (key) {
                case "lang" -> panel.locale;
                case "theme" -> ContainerLabs.webTheme(panel);
                default -> panel.t(key);
            };
            slots.appendReplacement(localized, Matcher.quoteReplacement(TextUtils.htmlEncode(value)));
        }
        slots.appendTail(localized);
        page.loadDataWithBaseURL(null, localized.toString(), "text/html", "UTF-8", null);
    }
}
