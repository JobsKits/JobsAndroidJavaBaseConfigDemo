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
        page.loadDataWithBaseURL(null, html.toString(), "text/html", "UTF-8", null);
    }
}
