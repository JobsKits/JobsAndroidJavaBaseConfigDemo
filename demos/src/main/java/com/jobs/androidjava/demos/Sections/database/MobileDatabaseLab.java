package com.jobs.androidjava.demos;

import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.jobs.mobiledb.Demo;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

final class MobileDatabaseLab {
    static final String ID = "JobsMobileDBDemo";

    private final DemoPanel panel;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final List<Button> controls = new ArrayList<>();
    private final TextView version, stats, result, messages;
    private final Button previous, next, send, ack;
    private String account = "A";
    private int page, count;

    static void render(DemoPanel panel) {
        new MobileDatabaseLab(panel).run("status", "离线消息与回执", "A", 0);
    }

    private MobileDatabaseLab(DemoPanel panel) {
        this.panel = panel;
        panel.cleanup(worker::shutdown);
        LinearLayout card = panel.card();
        version = panel.caption("JobsMobileDB");
        stats = panel.text("");
        result = panel.caption("");
        panel.add(card, version);
        panel.add(card, stats);
        panel.add(card, result);
        send = action("离线发送", "send");
        ack = action("重复确认", "ack");
        pair(action("写入 1,000 条", "seed"), send);
        pair(action("重开校验", "reopen"), ack);
        pair(action("回滚校验", "rollback"), button("切换账号", () ->
                run("status", "切换账号", account.equals("A") ? "B" : "A", 0)));
        pair(action("万条测速", "bench"), button("清空本账号", this::confirmReset));
        previous = button("上一页", () -> run("page", "上一页", account, page - 1));
        next = button("下一页", () -> run("page", "下一页", account, page + 1));
        pair(previous, next);
        messages = panel.text("");
        panel.add(messages);
    }

    private Button action(String title, String operation) {
        return button(title, () -> run(operation, title, account, 0));
    }

    private Button button(String title, Runnable action) {
        Button button = panel.ui.button(panel.t(title), controls.size() < 2, action);
        controls.add(button);
        return button;
    }

    private void pair(Button left, Button right) {
        LinearLayout row = panel.ui.row();
        row.addView(left, new LinearLayout.LayoutParams(0, -2, 1));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -2, 1);
        params.setMarginStart(panel.ui.dp(8));
        row.addView(right, params);
        panel.add(row);
    }

    private void confirmReset() {
        panel.ui.dialog().setTitle(panel.format("清空账号 %s？", account))
                .setNegativeButton(panel.t("取消"), null)
                .setPositiveButton(panel.t("确定"), (dialog, which) ->
                        run("reset", "清空本账号", account, 0)).show();
    }

    private void enable(boolean ready) {
        for (Button button : controls) {
            boolean allowed = ready && (button != previous || page > 0)
                    && (button != next || (page + 1) * 50 < count)
                    && (button != send || count >= 1000)
                    && (button != ack || count == 1001);
            button.setEnabled(allowed);
            button.setAlpha(allowed ? 1f : 0.45f);
        }
    }

    private void run(String action, String title, String target, int index) {
        if (!panel.active()) return;
        enable(false);
        String progress = panel.t(title) + "…";
        result.setText(progress);
        worker.execute(() -> {
            try {
                JSONObject data = Demo.execute(panel.activity.getFilesDir(), target, action, index);
                panel.activity.runOnUiThread(() -> update(data, target, action, title));
            } catch (Exception | LinkageError failure) {
                panel.activity.runOnUiThread(() -> update(null, target, action, title));
            }
        });
    }

    private void update(JSONObject data, String target, String action, String title) {
        if (!panel.active()) return;
        try {
            if (data == null || !data.optBoolean("verified")) {
                String error = panel.t("校验失败") + " · " + (data == null ? "JNI" : data.optString("error"));
                result.setText(error);
                return;
            }
            String timing = String.format(Locale.forLanguageTag(panel.locale), "✓ %s · %.2f ms", panel.t(title), data.getDouble("elapsedMs"));
            result.setText(timing);
            // 测速在独立库完成，保留当前账号的页码和消息。
            if (action.equals("bench")) return;
            account = target;
            count = data.getInt("count");
            page = data.getInt("page");
            String build = "JobsMobileDB " + data.getString("version") + " · SQLite " + data.getString("engine");
            String summary = panel.t("账号") + " " + account + "   ·   " + panel.t("消息") + " " + count
                    + "   ·   " + (page + 1) + "/" + Math.max(1, (count + 49) / 50)
                    + "\n" + panel.t("待发送") + " " + data.getInt("pending")
                    + "   ·   " + panel.t("已发送") + " " + data.getInt("sent");
            version.setText(build);
            stats.setText(summary);
            JSONArray rows = data.getJSONArray("rows");
            StringBuilder lines = new StringBuilder();
            for (int i = 0; i < rows.length(); ++i) {
                JSONObject row = rows.getJSONObject(i);
                if (i > 0) lines.append("\n\n");
                lines.append(row.getString("body"));
                String state = row.getString("state");
                if (!state.equals("history")) {
                    lines.append("   ·   ").append(panel.t(state.equals("sent") ? "已发送" : "待发送"));
                }
            }
            messages.setText(count == 0 ? panel.t("请先写入消息") : lines);
        } catch (JSONException invalid) {
            result.setText(panel.t("校验失败"));
        } finally {
            enable(true);
        }
    }
}
