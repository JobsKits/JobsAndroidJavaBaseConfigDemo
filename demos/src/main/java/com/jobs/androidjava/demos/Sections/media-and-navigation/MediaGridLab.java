package com.jobs.androidjava.demos;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.provider.MediaStore;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.Switch;
import android.widget.TextView;

import com.jobs.mediagrid.JobsMediaGrid;
import com.jobs.mediagriddemo.MomentsInteractions;
import com.jobs.mediagrid.JobsMediaItem;
import com.jobs.photosource.JobsPhotoSourceSheet;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

final class MediaGridLab {
    static final String[] IDS = {"media-grid", "media-grid-moments"};

    static void render(DemoPanel panel, String id) {
        new MediaGridLab(panel).show(id.equals("media-grid-moments"));
    }

    static final class State {
        final List<File> drafts = new ArrayList<>();
        List<JobsMediaItem> items;
        boolean editing;
    }

    private final DemoPanel panel;
    private final JobsMediaGrid grid;
    private final State state;
    private List<JobsMediaItem> items;
    private Switch editing;
    private boolean liked;
    private PopupWindow popup;

    private MediaGridLab(DemoPanel panel) {
        this.panel = panel;
        if (panel.themeState.mediaGrid == null) panel.themeState.mediaGrid = new State();
        state = panel.themeState.mediaGrid;
        this.grid = new JobsMediaGrid(panel.activity, panel::t);
        grid.style(panel.ui.surface, panel.ui.text, panel.ui.border, panel.t("添加媒体"), panel.t("拖动到此处进行删除"));
        items = java.util.Arrays.asList(
                media(R.drawable.jobs_avatar_first, "照片", false),
                media(R.raw.welcome_video, "开屏视频", true),
                media(R.raw.jobs_grid_animated, "动图", false),
                media(R.drawable.jobs_avatar_second, "照片", false));
        if (state.items != null) {
            // Refresh localized labels without changing the user's selection or order.
            List<JobsMediaItem> restored = new ArrayList<>();
            for (JobsMediaItem item : state.items) {
                restored.add(items.stream().filter(sample -> sample.id.equals(item.id)).findFirst()
                        .orElseGet(() -> JobsMediaItem.local(item.source, panel.t(item.video ? "视频" : "照片"), item.video)));
            }
            items = restored;
        }
    }

    private JobsMediaItem media(int resource, String label, boolean video) {
        Uri uri = Uri.parse("android.resource://" + panel.activity.getPackageName() + "/" + resource);
        return JobsMediaItem.local(uri, panel.t(label), video);
    }

    private void show(boolean moments) {
        if (moments) {
            showMoments();
            return;
        }
        editing = new Switch(panel.activity);
        editing.setText(panel.t("编辑模式"));
        editing.setTextColor(panel.ui.text);
        editing.setChecked(state.editing);
        editing.setOnCheckedChangeListener((button, checked) -> renderGrid());
        panel.cleanup(() -> {
            if (panel.isRebuilding()) {
                state.items = items;
                state.editing = editing.isChecked();
            } else {
                state.drafts.forEach(File::delete);
            }
        });
        panel.add(editing);
        panel.add(grid);
        renderGrid();
    }

    private void renderGrid() {
        grid.bind(items, editing.isChecked(), () -> JobsPhotoSourceSheet.show(
                panel.activity, panel.ui.surface, panel.ui.text, panel.t("相册"),
                panel.t("相机"), panel.t("取消"), this::pickAlbum, this::takePicture),
                edited -> items = edited, null);
    }

    private void pickAlbum() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                .setType("*/*").putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"image/*", "video/*"})
                .putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        panel.launchForResult(intent, data -> {
            if (data == null) return;
            if (data.getClipData() != null) {
                for (int index = 0; index < data.getClipData().getItemCount(); index++) {
                    append(data.getClipData().getItemAt(index).getUri());
                }
            } else if (data.getData() != null) append(data.getData());
            renderGrid();
        });
    }

    private void append(Uri uri) {
        if (items.size() >= JobsMediaGrid.LIMIT) return;
        String mime = panel.activity.getContentResolver().getType(uri);
        boolean video = mime != null && mime.startsWith("video/");
        if (!video && (mime == null || !mime.startsWith("image/"))) return;
        add(JobsMediaItem.local(uri, panel.t(video ? "视频" : "照片"), video));
    }

    private void add(JobsMediaItem item) {
        if (items.size() >= JobsMediaGrid.LIMIT || items.stream().anyMatch(old -> old.id.equals(item.id))) return;
        ArrayList<JobsMediaItem> updated = new ArrayList<>(items);
        updated.add(item);
        items = updated;
    }

    private void takePicture() {
        panel.launchForResult(new Intent(MediaStore.ACTION_IMAGE_CAPTURE), data -> {
            if (data == null || data.getExtras() == null || !(data.getExtras().get("data") instanceof Bitmap)) return;
            Bitmap image = (Bitmap) data.getExtras().get("data");
            try {
                File file = File.createTempFile("grid-camera-", ".jpg", panel.activity.getCacheDir());
                state.drafts.add(file);
                try (FileOutputStream output = new FileOutputStream(file)) {
                    image.compress(Bitmap.CompressFormat.JPEG, 90, output);
                }
                add(JobsMediaItem.local(Uri.fromFile(file), panel.t("照片"), false));
                renderGrid();
            } catch (IOException unavailable) {
                android.widget.Toast.makeText(panel.activity, panel.t("无法载入媒体"), android.widget.Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showMoments() {
        panel.add(panel.ui.heading(panel.t("林  林晴"), 17));
        String content = panel.t("周末见了很久没见的朋友。吃过饭沿着河边散步，看见街灯倒映在水面上。我们拍了几张照片，也录了一段视频。临别的时候聊起了以前没能一起去的地方，约好了等下一次有空再去走走。");
        TextView body = panel.text(content);
        panel.add(body);
        MomentsInteractions.bindBody(body, content, panel.t("显示"), panel.t("收起"), panel.ui.accent);
        grid.bind(items, false, null, null, null);
        panel.add(grid);
        LinearLayout footer = panel.ui.row();
        footer.addView(panel.ui.text("10:09", 13, panel.ui.muted), new LinearLayout.LayoutParams(0, -2, 1));
        TextView more = panel.ui.text("⋯", 23, panel.ui.text);
        more.setContentDescription(panel.t("更多操作"));
        panel.ui.pad(more, 12, 4);
        footer.addView(more);
        panel.add(footer);
        TextView comments = panel.text("");
        panel.add(comments);
        EditText editor = panel.field("写一条评论", "");
        editor.setVisibility(View.GONE);
        panel.add(editor);
        android.widget.Button send = panel.action("发送", () -> { });
        send.setVisibility(View.GONE);
        send.setOnClickListener(v -> {
            String value = editor.getText().toString().trim();
            if (!value.isEmpty()) comments.append((comments.length() == 0 ? "" : "\n") + value);
            editor.getText().clear();
            ((InputMethodManager) panel.activity.getSystemService(android.content.Context.INPUT_METHOD_SERVICE))
                    .hideSoftInputFromWindow(editor.getWindowToken(), 0);
            editor.setVisibility(View.GONE);
            send.setVisibility(View.GONE);
        });
        more.setOnClickListener(v -> {
            if (popup != null) popup.dismiss();
            popup = MomentsInteractions.showMenu(more, panel.ui.surface, panel.ui.text, panel.ui.border,
                    panel.t(liked ? "取消点赞" : "点赞"), panel.t("评论"), () -> {
                        liked = !liked;
                        more.setText(liked ? "♥ 1  ⋯" : "⋯");
                    }, () -> {
                        editor.setVisibility(View.VISIBLE);
                        send.setVisibility(View.VISIBLE);
                        editor.requestFocus();
                        ((InputMethodManager) panel.activity.getSystemService(android.content.Context.INPUT_METHOD_SERVICE))
                                .showSoftInput(editor, InputMethodManager.SHOW_IMPLICIT);
                    });
        });
        panel.cleanup(() -> {
            if (popup != null) popup.dismiss();
        });

    }
}
