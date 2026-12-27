package com.jobs.example;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.jobs.barcode.JobsBarcode;
import com.jobs.clipboard.JobsClipboard;
import com.jobs.mediagrid.JobsMediaGrid;
import com.jobs.messages.JobsMessageItem;
import com.jobs.mobiledb.JobsMobileDB;
import com.jobs.networking.JobsWebSocket;
import com.jobs.pdf.JobsPDF;
import com.jobs.photosource.JobsPhotoSourceSheet;
import com.jobs.timer.JobsTimer;
import com.jobs.ui.JobsAuthCard;
import com.jobs.ui.JobsAvatarHistoryView;
import com.jobs.ui.JobsEdgeRefreshLayout;
import com.jobs.ui.JobsUiStyle;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 单页接入示例。仅解析本地地址，不连接服务器、不保存凭据。 */
public final class MainActivity extends Activity {
    private static final String ADDRESS = "ws://127.0.0.1:8765";
    private JobsUiStyle style;
    private JobsEdgeRefreshLayout refresh;
    private JobsAvatarHistoryView avatar;
    private TextView status;
    private JobsMobileDB database;
    private int revision;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        String[] keys = getResources().getStringArray(R.array.keys);
        String[] labels = getResources().getStringArray(R.array.labels);
        Map<String, String> strings = new HashMap<>();
        for (int i = 0; i < keys.length; i++) strings.put(keys[i], labels[i]);
        style = new JobsUiStyle(getColor(R.color.surface), getColor(R.color.ink), getColor(R.color.muted),
                getColor(R.color.outline), getColor(R.color.accent), getColor(R.color.on_accent),
                getColor(R.color.danger), key -> strings.getOrDefault(key, key));

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        int inset = JobsUiStyle.dp(this, 16);
        content.setPadding(inset, inset, inset, inset);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(content);
        refresh = new JobsEdgeRefreshLayout(scroll, style, false, leading -> {
            status.setText(style.text("已刷新") + " · " + ++revision);
            refresh.finishRefresh();
        });
        refresh.setOnApplyWindowInsetsListener((view, insets) -> {
            view.setPadding(insets.getSystemWindowInsetLeft(), insets.getSystemWindowInsetTop(),
                    insets.getSystemWindowInsetRight(), insets.getSystemWindowInsetBottom());
            return insets;
        });
        setContentView(refresh);

        JobsMessageItem message = new JobsMessageItem("local", "JobsByGradle · Java")
                .bySummary(JobsWebSocket.parse(ADDRESS).local ? style.text("本地地址") : style.text("远程地址"));
        TextView title = label(message.title());
        title.setTextSize(24);
        content.addView(title);
        content.addView(label(message.summary() + " · " + ADDRESS));
        status = label(style.text("离线示例"));
        status.setAccessibilityLiveRegion(TextView.ACCESSIBILITY_LIVE_REGION_POLITE);
        content.addView(status);

        JobsTimer.Stopwatch watch = new JobsTimer.Stopwatch();
        watch.start();
        Bitmap qr = JobsBarcode.render(ADDRESS, JobsBarcode.Format.QR);
        watch.pause();
        ImageView preview = new ImageView(this);
        preview.setImageBitmap(qr);
        preview.setContentDescription(ADDRESS);
        content.addView(preview, -1, JobsUiStyle.dp(this, 170));
        content.addView(label("QR · " + watch.elapsed() + " ms"));
        content.addView(action("复制地址", () -> {
            boolean copied = JobsClipboard.copy(this, "WebSocket", ADDRESS);
            status.setText(style.text(copied ? "已复制" : "复制失败"));
        }));
        content.addView(action("预览 PDF", () -> {
            try (JobsPDF pdf = JobsPDF.create(getCacheDir(), 420, 420, 1, (canvas, number) -> {
                canvas.drawColor(Color.WHITE);
                canvas.drawBitmap(qr, 30, 30, null);
            })) {
                preview.setImageBitmap(pdf.render(0, 1));
                status.setText("PDF · 1 / " + pdf.getPageCount());
            } catch (Exception error) {
                status.setText(style.text("预览失败"));
            }
        }));
        content.addView(action("检查数据库", this::checkDatabase));

        avatar = new JobsAvatarHistoryView(this, style);
        avatar.setAutoPagingEnabled(false);
        avatar.addPhoto(icon(android.R.drawable.ic_menu_gallery));
        content.addView(avatar);
        content.addView(label(style.text("点击加号选择示例图标")));
        JobsMediaGrid grid = new JobsMediaGrid(this);
        grid.style(style.surface, style.foreground, style.border, style.text("添加媒体"), style.text("删除"));
        grid.bind(Collections.emptyList(), true, () -> JobsPhotoSourceSheet.show(this, style.surface, style.foreground,
                style.text("相册"), style.text("照相"), style.text("取消"),
                () -> avatar.addPhoto(icon(android.R.drawable.ic_menu_gallery)),
                () -> avatar.addPhoto(icon(android.R.drawable.ic_menu_camera))), null, null);
        content.addView(grid);
        content.addView(label(style.text("仅演示表单，请勿输入真实密码")));
        content.addView(new JobsAuthCard(this, style, 8, new JobsAuthCard.Host() {
            @Override public List<String> usernameSuggestions(String query) {
                return Collections.emptyList();
            }

            @Override public void submit(JobsAuthCard.Submission request, JobsAuthCard.Feedback feedback) {
                feedback.reject(JobsAuthCard.Field.USERNAME, style.text("离线示例"));
            }
        }));
    }

    private JobsAvatarHistoryView.Media icon(int resource) {
        Bitmap image = Bitmap.createBitmap(480, 240, Bitmap.Config.ARGB_8888);
        Drawable drawable = getDrawable(resource).mutate();
        drawable.setTint(style.accent);
        drawable.setBounds(185, 65, 295, 175);
        drawable.draw(new Canvas(image));
        return JobsAvatarHistoryView.Media.photo(image);
    }

    private void checkDatabase() {
        try {
            if (database == null) {
                try (BufferedReader input = new BufferedReader(new InputStreamReader(
                        getResources().openRawResource(R.raw.database), StandardCharsets.UTF_8))) {
                    String config = input.lines().collect(java.util.stream.Collectors.joining("\n"));
                    database = new JobsMobileDB(new File(getFilesDir(), "example.db"), new JSONObject(config));
                }
            }
            database.ready().whenComplete((reply, error) -> runOnUiThread(() -> {
                if (isDestroyed() || isFinishing()) return;
                boolean ok = error == null && reply != null && reply.optBoolean("ok");
                status.setText(style.text(ok ? "数据库已打开" : "数据库打开失败"));
            }));
        } catch (Exception error) {
            status.setText(style.text("数据库打开失败"));
        }
    }

    private TextView label(String text) {
        TextView result = new TextView(this);
        result.setText(text);
        result.setTextSize(16);
        result.setTextColor(style.foreground);
        result.setGravity(Gravity.CENTER);
        result.setPadding(0, JobsUiStyle.dp(this, 6), 0, JobsUiStyle.dp(this, 6));
        return result;
    }

    private Button action(String key, Runnable run) {
        Button button = new Button(this);
        button.setText(style.text(key));
        button.setOnClickListener(view -> run.run());
        return button;
    }

    @Override protected void onDestroy() {
        avatar.setActive(false);
        if (database != null) database.closeAsync();
        super.onDestroy();
    }
}
