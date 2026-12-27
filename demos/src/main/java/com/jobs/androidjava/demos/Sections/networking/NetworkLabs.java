package com.jobs.androidjava.demos;

import android.widget.EditText;
import android.widget.TextView;

import com.jobs.networking.JobsNetworking;

import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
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
    private final JobsNetworking client = new JobsNetworking(8000, "JobsAndroidJava/1.0");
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
            client.close();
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
            panel.action(panel.format("发送 %s", method), () -> {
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
        client.cancelAll();
        if (announce) {
            state.setText(panel.t("请求已取消"));
            output.setText("");
        }
    }

    private String request(String method, String address, String body, String contentType) throws IOException {
        byte[] bytes = body == null ? null : body.getBytes(StandardCharsets.UTF_8);
        String type = contentType == null ? "application/json; charset=utf-8" : contentType;
        JobsNetworking.Reply reply = client.preview(address, method, bytes, type, 16384);
        String data = new String(reply.body, StandardCharsets.UTF_8);
        return method + " " + address + "\nHTTP " + reply.code + " " + reply.message
                + (data.isEmpty() ? "" : "\n\n" + data);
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
        JobsNetworking.Reply reply;
        try {
            reply = client.request(address, "GET", null, null, 4 * 1024 * 1024);
        } catch (JobsNetworking.LimitExceeded error) {
            throw new IOException(panel.t("下载超过 4 MB"), error);
        }
        if (reply.code < 200 || reply.code >= 300) throw new IOException("HTTP " + reply.code);
        File temporary = File.createTempFile("jobs-download-", ".part", panel.activity.getCacheDir());
        try {
            Files.write(temporary.toPath(), reply.body);
            if (Thread.currentThread().isInterrupted()) throw new IOException(panel.t("请求已取消"));
            File local = new File(panel.activity.getFilesDir(), "jobs-download.bin");
            Files.move(temporary.toPath(), local.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return "HTTP " + reply.code + "\n" + panel.t("已保存至应用目录") + " · " + local.getName()
                    + "\n" + reply.body.length + " B";
        } finally {
            Files.deleteIfExists(temporary.toPath());
        }
    }

    private static void fixture(DemoPanel panel) {
        String[] methods = {"GET", "POST", "PUT", "PATCH", "DELETE", "UPLOAD", "DOWNLOAD"};
        TextView output = panel.text("");
        EditText contents = panel.field("演示请求体", "{\"name\":\"Jobs\"}");
        panel.add(panel.caption("本地模拟 · 仅使用界面输入，不发起网络请求。"));
        panel.add(contents);
        for (String method : methods) {
            String label = switch (method) {
                case "UPLOAD" -> panel.t("上传");
                case "DOWNLOAD" -> panel.t("下载");
                default -> method;
            };
            panel.action(label, () -> {
                String body = contents.getText().toString();
                boolean valid = true;
                if ("POST".equals(method) || "PUT".equals(method) || "PATCH".equals(method)) {
                    try { new JSONObject(body); } catch (org.json.JSONException invalid) { valid = false; }
                }
                output.setText(panel.t("本地模拟") + " · " + (valid ? "HTTP 200" : "HTTP 400") + "\n"
                        + label + "\n" + (valid ? body : panel.t("请求体须为 JSON 对象")));
            });
        }
        panel.action("模拟失败", () -> output.setText(panel.t("本地模拟") + " · HTTP 400\n" + panel.t("模拟服务端拒绝")));
        panel.add(output);
    }
}
