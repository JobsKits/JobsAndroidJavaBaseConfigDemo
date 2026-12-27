package com.jobs.androidjava.demos;

import android.content.pm.PackageManager;
import android.os.Build;
import android.text.InputFilter;
import android.text.InputType;
import android.widget.EditText;
import android.widget.TextView;

import com.jobs.networking.JobsWebSocket;

final class LanChatLab {
    private static final String DEFAULT_ADDRESS = "ws://192.168.1.15:8765";
    private static final String LAN_PERMISSION = "android.permission.ACCESS_LOCAL_NETWORK";
    private final DemoPanel panel;
    private final EditText address;
    private final EditText draft;
    private final TextView status;
    private final TextView transcript;
    private JobsWebSocket socket;
    private int generation;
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
        address.setTag("WebSocketEndpoint");
        panel.add(address);
        draft = panel.field("输入待发送消息", "");
        draft.setFilters(new InputFilter[]{new InputFilter.LengthFilter(1800)});
        draft.setTag("WebSocketMessage");
        panel.add(draft);
        status = panel.caption("等待连接");
        status.setTag("WebSocketStatus");
        panel.add(status);
        panel.action("连接", this::connect).setTag("WebSocketConnect");
        panel.action("发送", this::send).setTag("WebSocketSend");
        panel.action("断开", () -> {
            disconnect();
            updateStatus("已断开");
        }).setTag("WebSocketDisconnect");
        transcript = panel.text("");
        panel.add(transcript);
        panel.cleanup(this::disconnect);
    }

    private void connect() {
        String target = address.getText().toString().trim();
        JobsWebSocket.Endpoint endpoint;
        try {
            endpoint = JobsWebSocket.parse(target);
        } catch (IllegalArgumentException error) {
            updateStatus("请输入局域网 IPv4 的 ws:// 地址或有效的 wss:// 地址");
            return;
        }
        if (endpoint.local && Build.VERSION.SDK_INT >= 37 &&
                panel.activity.checkSelfPermission(LAN_PERMISSION) != PackageManager.PERMISSION_GRANTED) {
            updateStatus("授予局域网权限后，请再次点击连接");
            panel.activity.requestPermissions(new String[]{LAN_PERMISSION}, 8765);
            return;
        }
        disconnect();
        updateStatus("正在连接");
        int source = generation;
        socket = endpoint.connect(new JobsWebSocket.Listener() {
            @Override public void onOpen() {
                update(source, () -> {
                    connected = true;
                    updateStatus("已连接");
                });
            }

            @Override public void onMessage(String message) {
                update(source, () -> append("收到", message));
            }

            @Override public void onClosed(int code, String reason) {
                update(source, () -> finish("已断开"));
            }

            @Override public void onFailure(Throwable error) {
                update(source, () -> finish("连接失败"));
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
        generation++;
        JobsWebSocket old = socket;
        socket = null;
        connected = false;
        if (old != null) old.cancel();
    }

    private void finish(String value) {
        generation++;
        socket = null;
        connected = false;
        updateStatus(value);
    }

    private void update(int source, Runnable action) {
        panel.activity.runOnUiThread(() -> {
            if (panel.active() && generation == source) action.run();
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
}
