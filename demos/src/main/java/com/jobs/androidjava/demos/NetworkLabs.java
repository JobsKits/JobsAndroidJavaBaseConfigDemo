package com.jobs.androidjava.demos;

import android.widget.EditText;
import android.widget.TextView;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

final class NetworkLabs {
    static final String[] IDS = {
            "JobsNetworkingListDemoVC.requestAPI", "JobsNetworkingListDemoVC.uploadFile",
            "JobsNetworkingListDemoVC.concurrentRequests", "JobsNetworkingListDemoVC.downloadToLocal",
            "JobsNetworkingListDemoVC.generalRequest", "JobsNetworkingDemoVC", "YTKNetworkDemoVC.GET",
            "YTKNetworkDemoVC.POST", "YTKNetworkDemoVC.PUT", "YTKNetworkDemoVC.DELETE", "YTKNetworkDemoVC.PATCH",
            "YTKNetworkDemoVC.HEAD", "YTKNetworkDemoVC.OPTIONS", "YTKNetworkDemoVC.CONNECT", "YTKNetworkDemoVC.TRACE",
            "JobsWebSocketDemoVC", "MoyaDemoVC", "AFDemoVC"
    };

    private static final String ECHO = "https://httpbin.org";
    private static final String GITHUB = "https://api.github.com";

    static void render(DemoPanel panel, String id) {
        if ("JobsWebSocketDemoVC".equals(id)) LanChatLab.show(panel);
        else if ("JobsNetworkingDemoVC".equals(id)) fixture(panel);
        else new NetworkLabs(panel).http(id);
    }

    private final DemoPanel panel;
    private final ExecutorService workers = Executors.newFixedThreadPool(4);
    private final Set<HttpURLConnection> connections = Collections.newSetFromMap(new ConcurrentHashMap<>());
    private final TextView output;
    private final TextView state;
    private int generation;
    private Future<?> active;

    private NetworkLabs(DemoPanel panel) {
        this.panel = panel;
        output = panel.text("");
        state = panel.caption("等待请求");
        panel.cleanup(() -> {
            cancel(false);
            workers.shutdownNow();
        });
    }

    private void http(String id) {
        panel.add(panel.caption("HTTPS · " + (id.equals("MoyaDemoVC") || id.equals("AFDemoVC") ? "httpbin.org / api.github.com" : "httpbin.org")));
        if (id.equals("MoyaDemoVC") || id.equals("AFDemoVC")) {
            panel.action("GitHub /zen", () -> start(() -> request("GET", GITHUB + "/zen", null, null)));
            panel.action("GitHub /users/apple", () -> start(() -> request("GET", GITHUB + "/users/apple", null, null)));
            EditText payload = panel.field("JSON 请求体", "{\"name\":\"Jobs\",\"client\":\"Android Java\"}");
            panel.add(payload);
            panel.action("POST JSON 回显", () -> {
                String value = payload.getText().toString();
                start(() -> request("POST", ECHO + "/post", value, null));
            });
        } else if (id.startsWith("YTKNetworkDemoVC.")) {
            String method = id.substring(id.indexOf('.') + 1);
            EditText payload = panel.field("JSON 请求体", "{\"name\":\"Jobs\",\"client\":\"Android Java\"}");
            boolean hasBody = "POST".equals(method) || "PATCH".equals(method) || "PUT".equals(method);
            if (hasBody) panel.add(payload);
            panel.action("发送 " + method, () -> {
                if ("CONNECT".equals(method)) {
                    output.setText(panel.t("CONNECT 用于代理建立隧道，普通 HTTPS 服务端请求无法使用。"));
                    state.setText(panel.t("无可用代理端点"));
                    return;
                }
                String body = hasBody ? payload.getText().toString() : null;
                start(() -> request(method, ECHO + "/anything/jobs-android-java", body, null));
            });
        } else {
            panel.action("开始请求", () -> {
                switch (id) {
                    case "JobsNetworkingListDemoVC.uploadFile" -> start(this::upload);
                    case "JobsNetworkingListDemoVC.concurrentRequests" -> start(this::parallel);
                    case "JobsNetworkingListDemoVC.downloadToLocal" -> start(() -> download(ECHO + "/bytes/102400"));
                    case "JobsNetworkingListDemoVC.generalRequest" -> start(() -> request("GET", ECHO + "/delay/3", null, null));
                    default -> start(() -> {
                        String first = request("GET", ECHO + "/uuid", null, null);
                        return first + "\n\n" + request("GET", ECHO + "/get", null, null);
                    });
                }
            });
        }
        panel.add(panel.ui.button(panel.t("取消请求"), false, () -> cancel(true)));
        panel.add(state);
        panel.add(output);
    }

    private void start(Callable<String> job) {
        cancel(false);
        int current = generation;
        output.setText("");
        state.setText(panel.t("请求中…"));
        active = workers.submit(() -> {
            String result;
            String label;
            try {
                result = job.call();
                label = panel.t("已收到响应");
            } catch (Exception failure) {
                result = failure.getMessage() == null ? failure.toString() : failure.getMessage();
                label = panel.t("请求失败");
            }
            String finalLabel = label;
            String finalResult = result;
            panel.activity.runOnUiThread(() -> {
                if (panel.active() && current == generation) {
                    state.setText(finalLabel);
                    output.setText(finalResult);
                }
            });
        });
    }

    private void cancel(boolean announce) {
        generation += 1;
        if (active != null) active.cancel(true);
        active = null;
        for (HttpURLConnection connection : connections) connection.disconnect();
        if (announce) {
            state.setText(panel.t("请求已取消"));
            output.setText("");
        }
    }

    private HttpURLConnection open(String method, String url) throws IOException {
        if (Thread.currentThread().isInterrupted()) throw new IOException("请求已取消");
        HttpURLConnection connection = (HttpURLConnection) new URL(url).openConnection();
        connection.setConnectTimeout(8000);
        connection.setReadTimeout(8000);
        connection.setInstanceFollowRedirects(false);
        connection.setRequestMethod(method);
        connection.setRequestProperty("User-Agent", "JobsAndroidJava/1.0");
        connections.add(connection);
        return connection;
    }

    private String request(String method, String address, String body, String contentType) throws IOException {
        HttpURLConnection connection = open(method, address);
        try {
            if (body != null) {
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", contentType == null ? "application/json; charset=utf-8" : contentType);
                byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
                connection.setFixedLengthStreamingMode(bytes.length);
                try (java.io.OutputStream stream = connection.getOutputStream()) {
                    stream.write(bytes);
                }
            }
            int code = connection.getResponseCode();
            String data = "";
            if (!method.equals("HEAD")) {
                InputStream response = code >= 400 ? connection.getErrorStream() : connection.getInputStream();
                if (response != null) try (InputStream input = response) {
                    data = read(input, 16384);
                }
            }
            return method + " " + address + "\nHTTP " + code + " " + connection.getResponseMessage()
                    + (data.isEmpty() ? "" : "\n\n" + data);
        } finally {
            connection.disconnect();
            connections.remove(connection);
        }
    }

    private String parallel() throws Exception {
        List<Future<String>> jobs = new ArrayList<>();
        try {
            for (int index = 0; index < 3; index += 1) {
                jobs.add(workers.submit(() -> request("GET", ECHO + "/uuid", null, null)));
            }
            List<String> responses = new ArrayList<>();
            for (Future<String> job : jobs) responses.add(job.get());
            return String.join("\n\n", responses);
        } finally {
            for (Future<String> job : jobs) if (!job.isDone()) job.cancel(true);
        }
    }

    private String upload() throws IOException {
        String boundary = "JobsDemoAndroidJava";
        String data = "--" + boundary + "\r\nContent-Disposition: form-data; name=\"file\"; filename=\"jobs-demo.txt\""
                + "\r\nContent-Type: text/plain; charset=utf-8\r\n\r\nJobs Android Java 本地演示文件\r\n--" + boundary + "--\r\n";
        return request("POST", ECHO + "/post", data, "multipart/form-data; boundary=" + boundary);
    }

    private String download(String address) throws IOException {
        HttpURLConnection connection = open("GET", address);
        File temporary = null;
        try {
            int code = connection.getResponseCode();
            if (code < 200 || code >= 300) throw new IOException("HTTP " + code);
            temporary = File.createTempFile("jobs-download-", ".part", panel.activity.getCacheDir());
            int bytes = 0;
            try (InputStream input = connection.getInputStream(); FileOutputStream output = new FileOutputStream(temporary)) {
                byte[] buffer = new byte[8192];
                int count;
                while ((count = input.read(buffer)) != -1) {
                    if (Thread.currentThread().isInterrupted()) throw new IOException("请求已取消");
                    bytes += count;
                    if (bytes > 4 * 1024 * 1024) throw new IOException("下载超过 4 MB");
                    output.write(buffer, 0, count);
                }
            }
            File local = new File(panel.activity.getFilesDir(), "jobs-download.bin");
            Files.move(temporary.toPath(), local.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return "HTTP " + code + "\n" + panel.t("已保存至应用目录") + " · " + local.getName() + "\n" + bytes + " bytes";
        } finally {
            if (temporary != null) Files.deleteIfExists(temporary.toPath());
            connection.disconnect();
            connections.remove(connection);
        }
    }

    private static String read(InputStream input, int limit) throws IOException {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        byte[] buffer = new byte[2048];
        int count;
        while (output.size() < limit && (count = input.read(buffer, 0, Math.min(buffer.length, limit - output.size()))) != -1) {
            if (Thread.currentThread().isInterrupted()) throw new IOException("请求已取消");
            output.write(buffer, 0, count);
        }
        return new String(output.toByteArray(), StandardCharsets.UTF_8);
    }

    private static void fixture(DemoPanel panel) {
        String[] methods = {"GET", "POST", "PUT", "PATCH", "DELETE", "UPLOAD", "DOWNLOAD"};
        TextView output = panel.text("");
        EditText contents = panel.field("演示请求体", "{\"name\":\"Jobs\"}");
        panel.add(panel.caption("本地模拟 · 仅使用界面输入，不发起网络请求。"));
        panel.add(contents);
        for (String method : methods) {
            panel.action(method, () -> {
                String body = contents.getText().toString();
                boolean valid = true;
                if ("POST".equals(method) || "PUT".equals(method) || "PATCH".equals(method)) {
                    try { new JSONObject(body); } catch (org.json.JSONException invalid) { valid = false; }
                }
                output.setText(panel.t("本地模拟") + " · " + (valid ? "HTTP 200" : "HTTP 400") + "\n"
                        + method + "\n" + (valid ? body : panel.t("请求体须为 JSON 对象")));
            });
        }
        panel.action("模拟失败", () -> output.setText(panel.t("本地模拟") + " · HTTP 400\n" + panel.t("模拟服务端拒绝")));
        panel.add(output);
    }
}
