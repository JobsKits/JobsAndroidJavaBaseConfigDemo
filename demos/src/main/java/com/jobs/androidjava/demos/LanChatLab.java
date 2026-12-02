package com.jobs.androidjava.demos;

import android.content.pm.PackageManager;
import android.os.Build;
import android.text.InputFilter;
import android.text.InputType;
import android.widget.EditText;
import android.widget.TextView;

import java.net.URI;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;

final class LanChatLab {
    private static final String DEFAULT_ADDRESS = "ws://192.168.1.15:8765";
    private static final String LAN_PERMISSION = "android.permission.ACCESS_LOCAL_NETWORK";
    private static final OkHttpClient CLIENT = new OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .followRedirects(false)
            // The Dart relay negotiates client_max_window_bits, which OkHttp 4.12 rejects.
            .addInterceptor(chain -> chain.proceed(chain.request().newBuilder()
                    .removeHeader("Sec-WebSocket-Extensions").build()))
            .build();
    private final DemoPanel panel;
    private final EditText address;
    private final EditText draft;
    private final TextView status;
    private final TextView transcript;
    private WebSocket socket;
    private boolean connected;

    static void show(DemoPanel panel) {
        new LanChatLab(panel);
    }

    private LanChatLab(DemoPanel panel) {
        this.panel = panel;
        panel.add(panel.caption("同一局域网内，填写电脑终端显示的地址再连接。"));
        address = panel.field("WebSocket 地址", DEFAULT_ADDRESS);
        address.setSingleLine(true);
        address.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        address.setContentDescription("WebSocketEndpoint");
        panel.add(address);
        draft = panel.field("输入待发送消息", "");
        draft.setFilters(new InputFilter[]{new InputFilter.LengthFilter(1800)});
        draft.setContentDescription("WebSocketMessage");
        panel.add(draft);
        status = panel.caption("等待连接");
        status.setContentDescription("WebSocketStatus");
        panel.add(status);
        panel.action("连接", this::connect).setContentDescription("WebSocketConnect");
        panel.action("发送", this::send).setContentDescription("WebSocketSend");
        panel.action("断开", () -> {
            disconnect();
            updateStatus("已断开");
        }).setContentDescription("WebSocketDisconnect");
        transcript = panel.text("");
        panel.add(transcript);
        panel.cleanup(this::disconnect);
    }

    private void connect() {
        String target = address.getText().toString().trim();
        Request request;
        boolean local;
        try {
            URI uri = URI.create(target);
            local = isPrivateAddress(uri.getHost());
            if (uri.getHost() == null || uri.getUserInfo() != null || uri.getFragment() != null ||
                    !("wss".equals(uri.getScheme()) || ("ws".equals(uri.getScheme()) && local))) {
                throw new IllegalArgumentException();
            }
            request = new Request.Builder().url(target).build();
        } catch (IllegalArgumentException error) {
            updateStatus("请输入局域网 IPv4 的 ws:// 地址或有效的 wss:// 地址");
            return;
        }
        if (local && Build.VERSION.SDK_INT >= 37 &&
                panel.activity.checkSelfPermission(LAN_PERMISSION) != PackageManager.PERMISSION_GRANTED) {
            updateStatus("授予局域网权限后，请再次点击连接");
            panel.activity.requestPermissions(new String[]{LAN_PERMISSION}, 8765);
            return;
        }
        disconnect();
        updateStatus("正在连接");
        socket = CLIENT.newWebSocket(request, new WebSocketListener() {
            @Override public void onOpen(WebSocket current, Response response) {
                update(current, () -> {
                    connected = true;
                    updateStatus("已连接");
                });
            }

            @Override public void onMessage(WebSocket current, String message) {
                update(current, () -> append("收到", message));
            }

            @Override public void onClosing(WebSocket current, int code, String reason) {
                current.close(1000, null);
                update(current, () -> finish("已断开"));
            }

            @Override public void onFailure(WebSocket current, Throwable error, Response response) {
                update(current, () -> finish("连接失败"));
            }
        });
    }

    private void send() {
        String message = draft.getText().toString();
        if (!connected || socket == null) {
            updateStatus("请先连接");
            return;
        }
        if (message.trim().isEmpty()) return;
        if (socket.send(message)) {
            append("发送", message);
            draft.setText("");
        } else {
            updateStatus("发送失败");
        }
    }

    private void disconnect() {
        WebSocket old = socket;
        socket = null;
        connected = false;
        if (old != null) old.cancel();
    }

    private void finish(String value) {
        socket = null;
        connected = false;
        updateStatus(value);
    }

    private void update(WebSocket source, Runnable action) {
        panel.activity.runOnUiThread(() -> {
            if (panel.active() && socket == source) action.run();
        });
    }

    private void updateStatus(String value) {
        status.setText(panel.t(value));
    }

    private void append(String direction, String message) {
        String previous = transcript.getText().toString();
        if (previous.length() > 3000) previous = previous.substring(previous.length() - 3000);
        transcript.setText(previous + (previous.isEmpty() ? "" : "\n") + panel.t(direction) + " · " +
                message.substring(0, Math.min(message.length(), 1800)));
    }

    private static boolean isPrivateAddress(String host) {
        if (host == null || !host.matches("[0-9]{1,3}(\\.[0-9]{1,3}){3}")) return false;
        String[] parts = host.split("\\.");
        for (String part : parts) {
            if (Integer.parseInt(part) > 255 || (part.length() > 1 && part.startsWith("0"))) return false;
        }
        int first = Integer.parseInt(parts[0]);
        int second = Integer.parseInt(parts[1]);
        return first == 10 || first == 127 || (first == 172 && second >= 16 && second <= 31) ||
                (first == 192 && second == 168) || (first == 169 && second == 254);
    }
}
