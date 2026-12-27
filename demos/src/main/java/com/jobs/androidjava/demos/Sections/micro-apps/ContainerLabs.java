package com.jobs.androidjava.demos;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.net.Uri;
import android.text.TextUtils;
import android.util.AtomicFile;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.JavascriptInterface;
import android.webkit.ServiceWorkerClient;
import android.webkit.ServiceWorkerController;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONObject;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class ContainerLabs {
    static final String[] IDS = {
            "JobsMicroApplicationDemoVC", "JobsMultiSessionDemoVC", "JobsMPaaSDemoVC",
            "JobsSandboxDemoVC", "JobsPWADemoVC", "BaseWebViewDemoVC"
    };
    private static final String HOST = "offline.jobs-android-java.invalid";
    private static final Pattern TEMPLATE = Pattern.compile("\\{\\{([^{}]+)\\}\\}");
    private static final String APP_ID = "jobs.learning.microapp";

    static void render(DemoPanel panel, String id) {
        switch (id) {
            case "JobsMicroApplicationDemoVC" -> micro(panel);
            case "JobsMultiSessionDemoVC" -> accounts(panel);
            case "JobsMPaaSDemoVC" -> platform(panel);
            case "JobsSandboxDemoVC" -> files(panel);
            case "BaseWebViewDemoVC" -> browser(panel);
            default -> offline(panel);
        }
    }

    private static SharedPreferences prefs(DemoPanel panel) {
        return panel.activity.getSharedPreferences("jobs-container", Context.MODE_PRIVATE);
    }

    private static final class Lesson {
        private final DemoPanel panel;
        private final int secondary;
        private final Deque<String> history = new ArrayDeque<>();
        private final TextView log;

        Lesson(DemoPanel panel, String summary) {
            this.panel = panel;
            secondary = panel.ui.containerSecondary;
            log = panel.ui.text("", 13, panel.ui.text);
            log.setTypeface(Typeface.MONOSPACE);
            log.setTextIsSelectable(true);
            panel.add(panel.ui.text(panel.t(summary), 15, panel.ui.text));
        }

        Button action(String title, Runnable action) {
            return action(title, button -> action.run());
        }

        Button action(String title, Consumer<Button> action) {
            Button button = panel.ui.button(panel.t(title), false, () -> {});
            button.setOnClickListener(view -> action.accept(button));
            button.setTextSize(15);
            button.setTextColor(panel.ui.text);
            button.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            button.setMinHeight(panel.ui.dp(44));
            button.setMinimumHeight(panel.ui.dp(44));
            button.setBackground(panel.ui.ripple(secondary, 0, 10));
            panel.add(button);
            return button;
        }

        void finish(View content, int minimumHeight) {
            FrameLayout stage = new FrameLayout(panel.activity);
            stage.setMinimumHeight(panel.ui.dp(minimumHeight));
            stage.setBackground(panel.ui.shape(secondary, 0, 12));
            stage.setClipToOutline(true);
            stage.addView(content, new FrameLayout.LayoutParams(-1,
                    content instanceof WebView ? panel.ui.dp(minimumHeight) : -2, Gravity.CENTER_VERTICAL));
            panel.add(stage);

            ScrollView output = new ScrollView(panel.activity);
            output.setFillViewport(true);
            output.setBackground(panel.ui.shape(secondary, 0, 12));
            output.setClipToOutline(true);
            panel.ui.pad(log, 12, 12);
            output.addView(log, new FrameLayout.LayoutParams(-1, -2));
            LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(-1, panel.ui.dp(180));
            size.topMargin = panel.ui.dp(10);
            panel.root.addView(output, size);
        }

        void record(String message) {
            append(panel.t(message));
        }

        void append(String message) {
            history.addFirst(message);
            if (history.size() > 24) history.removeLast();
            log.setText(String.join("\n\n", history));
        }
    }

    private static void accounts(DemoPanel panel) {
        Lesson lesson = new Lesson(panel, "在 A 点 +1，再切 B 点「读取」并试 −1。切回 A 比较各自的计数和会话草稿。计数会保留，重新进入页面时会话草稿会清空。");
        SharedPreferences store = prefs(panel);
        String[] active = {"A"};
        Integer[] drafts = {null, null};
        TextView status = panel.ui.text("", 16, panel.ui.text);
        panel.add(status);
        TextView stage = panel.ui.text("", 15, panel.ui.text);
        panel.ui.pad(stage, 14, 14);
        Consumer<String> show = action -> {
            int index = active[0].equals("A") ? 0 : 1;
            String account = panel.t("账号") + " " + active[0];
            status.setText(account + " · " + panel.t("本地计数") + " " + store.getInt("account-" + active[0], 0));
            String snapshot = panel.t("会话草稿") + " " + (drafts[index] == null ? panel.t("未写入") : drafts[index]);
            stage.setText(panel.t("独立会话") + "\n" + account + "\n" + snapshot);
            lesson.record(panel.t(action) + "\n" + status.getText() + "\n" + snapshot);
        };
        for (String account : new String[]{"A", "B"}) {
            lesson.action(panel.format("切换到账户 %s", account), () -> {
                active[0] = account;
                show.accept("已切换账户");
            });
        }
        for (int change : new int[]{1, -1}) {
            String title = change > 0 ? "写入当前账户 +1" : "写入当前账户 −1";
            lesson.action(title, () -> {
                String key = "account-" + active[0];
                int next = store.getInt(key, 0) + change;
                store.edit().putInt(key, next).apply();
                drafts[active[0].equals("A") ? 0 : 1] = next;
                show.accept(change > 0 ? "已写入 +1" : "已写入 −1");
            });
        }
        lesson.action("读取当前账户（验证隔离）", () -> show.accept("读取当前账户"));
        lesson.action("退出当前账号并清空其数据", () -> {
            store.edit().remove("account-" + active[0]).apply();
            drafts[active[0].equals("A") ? 0 : 1] = null;
            show.accept("已清空当前账户");
        });
        lesson.finish(stage, 220);
        show.accept("当前账户数据");
    }

    private static void platform(DemoPanel panel) {
        Lesson lesson = new Lesson(panel, "本地教学适配器，未接商用 mPaaS SDK。先尝试打开未登录的应用，再登录、查询目录并进入同一个微应用容器。");
        boolean[] signedIn = {false};
        TextView catalog = panel.ui.text(panel.t("宿主 App") + "\n↓ JobsMiniPlatformAdapter\n"
                + panel.t("鉴权 / 注册目录 / 离线包 / 路由") + "\n↓\nWebView + " + panel.t("白名单 Bridge"), 15, panel.ui.text);
        panel.ui.pad(catalog, 14, 14);
        lesson.action("登录教学账号", login -> {
            signedIn[0] = !signedIn[0];
            login.setText(panel.t(signedIn[0] ? "退出教学账号" : "登录教学账号"));
            lesson.record(signedIn[0] ? "教学账号登录成功；仅创建本地演示身份。" : "教学账号已退出，后续打开需要重新登录。");
        });
        lesson.action("读取注册目录与本地包", () -> {
            catalog.setText("appId " + APP_ID + "\n1.0.0\nmicroapp.html");
            lesson.record("目录加载成功：1 个已注册应用。");
        });
        lesson.action("打开已注册微应用", () -> {
            if (!signedIn[0]) lesson.record("已拒绝打开：请先登录教学账号。");
            else panel.open("JobsMicroApplicationDemoVC");
        });
        lesson.action("测试拒绝：未注册 appId", () -> lesson.record(signedIn[0]
                ? "已拒绝打开：appId 未注册。" : "已拒绝打开：请先登录教学账号。"));
        lesson.finish(catalog, 220);
        lesson.record("本地适配器已装配，当前未登录。");
    }

    private static void files(DemoPanel panel) {
        Lesson lesson = new Lesson(panel, "同一 App 容器中的 module-a / module-b 各有一份草稿。写入后切换读取，测试路径边界与清空当前模块。");
        String[] module = {"module-a"};
        EditText name = panel.field("当前模块内的相对文件名", "draft.txt");
        name.setSingleLine(true);
        EditText contents = panel.field("模块草稿", "");
        contents.setMinLines(2);
        TextView area = panel.caption(module[0]);
        LinearLayout fields = panel.ui.column();
        panel.ui.pad(fields, 14, 14);
        panel.add(fields, area);
        panel.add(fields, name);
        panel.add(fields, contents);
        Runnable read = () -> fileAction(panel, module[0], name, contents, lesson::record, "read");
        lesson.action(panel.t("切换到 %@").replace("%@", "module-b"), switchModule -> {
            module[0] = module[0].equals("module-a") ? "module-b" : "module-a";
            area.setText(module[0]);
            switchModule.setText(panel.t("切换到 %@").replace("%@", module[0].equals("module-a") ? "module-b" : "module-a"));
            read.run();
        });
        lesson.action("写入当前模块草稿", () -> fileAction(panel, module[0], name, contents, lesson::record, "save"));
        lesson.action("重新读取当前模块", read);
        lesson.action("清空当前模块草稿", () -> fileAction(panel, module[0], name, contents, lesson::record, "remove"));
        lesson.finish(fields, 220);
        read.run();
    }

    private static void fileAction(DemoPanel panel, String module, EditText name, EditText contents, Consumer<String> output, String action) {
        String path = name.getText().toString().trim();
        try {
            if (path.length() > 120 || !path.matches("[A-Za-z0-9_.-]{1,48}(/[A-Za-z0-9_.-]{1,48})*")) {
                throw new IOException("路径无效：请填写模块内的相对文件名。");
            }
            for (String component : path.split("/")) {
                if (component.equals(".") || component.equals("..")) throw new IOException("路径无效：请填写模块内的相对文件名。");
            }
            File base = new File(panel.activity.getFilesDir(), "jobs-container/" + module).getCanonicalFile();
            File target = new File(base, path).getCanonicalFile();
            if (!target.getPath().startsWith(base.getPath() + File.separator)) throw new IOException("路径无效：请填写模块内的相对文件名。");
            AtomicFile data = new AtomicFile(target);
            if (action.equals("save")) {
                byte[] bytes = contents.getText().toString().getBytes(StandardCharsets.UTF_8);
                if (bytes.length == 0 || bytes.length > 16_384) throw new IOException("请输入 1–16384 字节的草稿。");
                FileOutputStream writer = data.startWrite();
                try {
                    writer.write(bytes);
                    data.finishWrite(writer);
                } catch (IOException failure) {
                    data.failWrite(writer);
                    throw failure;
                }
            } else if (action.equals("remove")) {
                data.delete();
            }
            String value = target.exists() ? new String(data.readFully(), StandardCharsets.UTF_8) : "";
            contents.setText(value);
            output.accept(module + "/" + path + (value.isEmpty() ? " · " + panel.t("暂无记录") : "\n" + value));
        } catch (IOException invalid) {
            output.accept(invalid.getMessage());
        }
    }

    public static final class PackageBridge {
        private final DemoPanel panel;
        private final Consumer<String> output;
        private final SharedPreferences storage;

        PackageBridge(DemoPanel panel, Consumer<String> output) {
            this.panel = panel;
            this.output = output;
            storage = prefs(panel);
        }

        @JavascriptInterface public String call(String name, String value) {
            String message;
            if ("getHostInfo".equals(name)) {
                message = "getHostInfo · Jobs Android Java\n" + APP_ID + " · v1.0.0";
            } else if ("saveDraft".equals(name) && value != null && !value.trim().isEmpty() && value.length() <= 1024) {
                storage.edit().putString("micro-draft", value).apply();
                message = "saveDraft · " + value;
            } else {
                message = panel.t("已拒绝 Bridge 请求");
            }
            String result = message;
            panel.activity.runOnUiThread(() -> { if (panel.active()) output.accept(result); });
            return result;
        }
    }

    private static void micro(DemoPanel panel) {
        Lesson lesson = new Lesson(panel, "内置网页只可调用宿主信息和草稿保存。");
        WebView web = view(panel, true);
        web.getSettings().setBlockNetworkLoads(true);
        web.addJavascriptInterface(new PackageBridge(panel, lesson::record), "JobsPackage");
        lesson.action("JS → Native：读取宿主信息", () -> web.evaluateJavascript("call('getHostInfo','')", null));
        lesson.action("调用未注册能力", () -> web.evaluateJavascript("call('unregistered','')", null));
        lesson.action("提交错误草稿参数", () -> web.evaluateJavascript("call('saveDraft','')", null));
        Runnable reload = () -> load(panel, web, "jobs-container/microapp.html", lesson::record);
        lesson.action("重新加载业务包", reload);
        lesson.action("读取已保存草稿", () -> lesson.append(prefs(panel).getString("micro-draft", panel.t("暂无草稿"))));
        lesson.finish(web, 275);
        reload.run();
    }

    private static void browser(DemoPanel panel) {
        WebView web = view(panel, false);
        web.getSettings().setBlockNetworkLoads(true);
        TextView status = panel.caption("Android WebView · 加载本地 HTML");
        panel.add(status);
        EditText body = panel.field("正文", "Jobs Android WebView");
        panel.add(body);
        Runnable render = () -> {
            String safe = android.text.TextUtils.htmlEncode(body.getText().toString());
            String html = "<!doctype html><html style=\"" + webTheme(panel) + "\"><meta charset='utf-8'>"
                    + "<meta name='viewport' content='width=device-width,initial-scale=1'>"
                    + "<h2>" + safe + "</h2>";
            web.loadDataWithBaseURL("https://demo.jobs-android-java.invalid/", html, "text/html", "utf-8", null);
            status.setText(panel.t("已加载本地页面"));
        };
        panel.action("渲染本地页面", render);
        attach(panel, web, 190);
        render.run();
    }

    // Bundled pages follow the app's effective colors even when the device uses a different theme.
    static String webTheme(DemoPanel panel) {
        var ui = panel.ui;
        return String.format(Locale.ROOT,
                "color-scheme:%s;--paper:#%06x;--ink:#%06x;--note:#%06x;--soft:#%06x;--line:#%06x;"
                        + "--accent:#%06x;--on-accent:#%06x;--danger:#%06x;"
                        + "color:var(--ink);background:var(--paper);accent-color:var(--accent)",
                ui.dark ? "dark" : "light", ui.surface & 0xffffff, ui.text & 0xffffff, ui.muted & 0xffffff,
                ui.containerSecondary & 0xffffff, ui.border & 0xffffff,
                ui.accent & 0xffffff, ui.onAccent & 0xffffff, ui.danger & 0xffffff);
    }

    private static void offline(DemoPanel panel) {
        WebView web = view(panel, true);
        web.getSettings().setDomStorageEnabled(true);
        AtomicBoolean provider = new AtomicBoolean(true);
        ServiceWorkerController controller = ServiceWorkerController.getInstance();
        controller.setServiceWorkerClient(new ServiceWorkerClient() {
            @Override public WebResourceResponse shouldInterceptRequest(WebResourceRequest request) {
                return localResponse(panel, request.getUrl(), provider.get());
            }
        });
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return !HOST.equals(request.getUrl().getHost());
            }
            @Override public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
                WebResourceResponse response = localResponse(panel, request.getUrl(), provider.get());
                return response == null ? statusResponse(panel.t("资源不在离线包内"), 404, "Not Found") : response;
            }
        });
        panel.cleanup(() -> controller.setServiceWorkerClient(null));
        Lesson lesson = new Lesson(panel, "内置包 · 可查看 WebView Service Worker 和缓存命中状态。");
        lesson.action("安装离线资源", () -> web.evaluateJavascript("installOffline()", null));
        lesson.action("查看离线状态", () -> web.evaluateJavascript("inspectOffline()", null));
        lesson.action("停用 / 恢复资源提供器", () -> {
            boolean available = !provider.get();
            provider.set(available);
            lesson.record(available ? "资源提供器已恢复" : "资源提供器已停用");
        });
        lesson.action("重载离线资源", () -> web.evaluateJavascript("readNote()", null));
        lesson.action("清空此示例缓存", () -> web.evaluateJavascript("resetOffline()", null));
        lesson.finish(web, 260);
        lesson.record("正在载入离线包");
        web.loadUrl("https://" + HOST + "/jobs-container/offline/index.html");
    }

    private static WebResourceResponse localResponse(DemoPanel panel, Uri url, boolean available) {
        if (!"https".equals(url.getScheme()) || !HOST.equals(url.getHost())) return null;
        String path = url.getPath();
        if ("/jobs-container/offline/index.html".equals(path)) return resource(panel, path, "text/html");
        if ("/jobs-container/offline/worker.js".equals(path)) return resource(panel, path, "text/javascript");
        if ("/jobs-container/offline/note.txt".equals(path)) {
            return available ? resource(panel, path, "text/plain") : statusResponse(panel.t("资源提供器已停用"), 503, "Unavailable");
        }
        return statusResponse(panel.t("资源不在离线包内"), 404, "Not Found");
    }

    private static WebResourceResponse resource(DemoPanel panel, String path, String mime) {
        try {
            String asset = path.substring(1);
            if (mime.equals("text/html")) {
                byte[] content = localizedPage(panel, asset).getBytes(StandardCharsets.UTF_8);
                return new WebResourceResponse(mime, "UTF-8", new ByteArrayInputStream(content));
            }
            return new WebResourceResponse(mime, "UTF-8", panel.activity.getAssets().open(asset));
        } catch (IOException unavailable) {
            return statusResponse(panel.t("资源加载失败"), 404, "Not Found");
        }
    }

    private static WebResourceResponse statusResponse(String detail, int code, String reason) {
        return new WebResourceResponse("text/plain", "UTF-8", code, reason, Collections.emptyMap(),
                new ByteArrayInputStream(detail.getBytes(StandardCharsets.UTF_8)));
    }

    @SuppressLint("SetJavaScriptEnabled")
    private static WebView view(DemoPanel panel, boolean js) {
        WebView web = new WebView(panel.activity);
        web.setBackgroundColor(panel.ui.surface);
        web.getSettings().setJavaScriptEnabled(js);
        web.getSettings().setAllowFileAccess(false);
        web.getSettings().setAllowContentAccess(false);
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) { return true; }
        });
        panel.cleanup(() -> {
            if (web.getParent() instanceof ViewGroup parent) parent.removeView(web);
            web.removeJavascriptInterface("JobsPackage");
            web.stopLoading();
            web.destroy();
        });
        return web;
    }

    private static void attach(DemoPanel panel, WebView web, int height) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, panel.ui.dp(height));
        params.topMargin = panel.ui.dp(8);
        panel.root.addView(web, params);
    }

    // Only bundled HTML text and attribute placeholders are localized. Cached data stays unchanged.
    private static String localizedPage(DemoPanel panel, String asset) throws IOException {
        try (InputStream source = panel.activity.getAssets().open(asset); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[2048];
            int count;
            while ((count = source.read(buffer)) != -1) output.write(buffer, 0, count);
            Matcher slots = TEMPLATE.matcher(new String(output.toByteArray(), StandardCharsets.UTF_8));
            StringBuffer page = new StringBuffer();
            while (slots.find()) {
                String key = slots.group(1);
                String value = switch (key) {
                    case "lang" -> panel.locale;
                    case "theme" -> webTheme(panel);
                    default -> panel.t(key);
                };
                slots.appendReplacement(page, Matcher.quoteReplacement(TextUtils.htmlEncode(value)));
            }
            return slots.appendTail(page).toString();
        }
    }

    private static void load(DemoPanel panel, WebView web, String asset, Consumer<String> outputLog) {
        try {
            web.loadDataWithBaseURL("https://demo.jobs-android-java.invalid/",
                    localizedPage(panel, asset), "text/html", "UTF-8", null);
            outputLog.accept("内置业务包已载入");
        } catch (IOException missing) {
            outputLog.accept(panel.t("无法加载内置微应用") + " · " + missing.getMessage());
        }
    }
}
