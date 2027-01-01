package com.jobs.androidjava.demos;

import android.annotation.SuppressLint;
import android.net.Uri;
import android.view.ViewGroup;
import android.webkit.WebMessage;
import android.webkit.WebMessagePort;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class EngineBridgeLab {
    static final String[] IDS = {"UnityDemoVC", "FlutterDemoVC"};
    private static final String ORIGIN = "https://jobs-bridge.invalid/";
    private static final Pattern MESSAGE = Pattern.compile("jobs:([1-9][0-9]{0,8}):(web|unity|flutter):(click|reply)");

    // Only the bundled main document receives the channel. No Java object is exposed to child frames.
    private static final String BOOTSTRAP = """
            <script>
            (() => {
              let port, queued
              window.JobsBridge = { postMessage(value) {
                if (port) port.postMessage(value)
                else queued = value
              }}
              window.addEventListener('message', event => {
                if (port || event.data !== 'jobs-port' || event.ports.length !== 1) return
                port = event.ports[0]
                if (queued) port.postMessage(queued)
              })
            })()
            </script>
            """;

    private EngineBridgeLab() { }

    @SuppressLint("SetJavaScriptEnabled")
    static void render(DemoPanel panel, String id) {
        StringBuilder html = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                panel.activity.getAssets().open("jobs_bridge.html"), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) html.append(line).append('\n');
        } catch (IOException missing) {
            panel.add(panel.caption(panel.t("无法加载内置微应用")));
            return;
        }
        String tab = id.equals("UnityDemoVC") ? "unity" : "flutter";
        String theme = panel.ui.dark ? "dark" : "light";
        WebView page = new WebView(panel.activity);
        page.setBackgroundColor(panel.ui.surface);
        page.getSettings().setAllowFileAccess(false);
        page.getSettings().setAllowContentAccess(false);
        page.getSettings().setJavaScriptEnabled(true);
        page.setWebViewClient(new WebViewClient() {
            private boolean attached;

            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return request.isForMainFrame();
            }

            @Override public void onPageFinished(WebView view, String url) {
                if (!panel.active() || attached || !ORIGIN.equals(url)) return;
                attached = true;
                WebMessagePort[] ports = page.createWebMessageChannel();
                panel.cleanup(ports[0]::close);
                ports[0].setWebMessageCallback(new WebMessagePort.WebMessageCallback() {
                    private int count;

                    @Override public void onMessage(WebMessagePort port, WebMessage message) {
                        String text = message.getData();
                        if (!panel.active() || text == null || text.length() > 32) return;
                        Matcher validated = MESSAGE.matcher(text);
                        if (!validated.matches()) return;
                        int serial = Integer.parseInt(validated.group(1));
                        page.evaluateJavascript("window.jobsHostAck(" + serial + "," + (++count) + ")", null);
                    }
                });
                page.postWebMessage(new WebMessage("jobs-port", new WebMessagePort[]{ports[1]}), Uri.parse(ORIGIN));
                page.evaluateJavascript("window.jobsAppearance(" + JSONObject.quote(panel.locale) +
                        ",'" + theme + "');window.jobsSelect('" + tab + "')", null);
            }
        });
        panel.root.addView(page, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        panel.cleanup(() -> {
            panel.root.removeView(page);
            page.stopLoading();
            page.destroy();
        });
        String document = html.toString().replace("</head>", BOOTSTRAP + "</head>");
        page.loadDataWithBaseURL(ORIGIN, document, "text/html", "UTF-8", null);
    }
}
