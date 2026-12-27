package com.jobs.ui;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.AnimatedImageDrawable;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Build;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.media3.common.MediaItem;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.Player;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.exoplayer.DefaultRenderersFactory;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.mediacodec.MediaCodecInfo;
import androidx.media3.exoplayer.mediacodec.MediaCodecSelector;
import androidx.media3.ui.AspectRatioFrameLayout;
import androidx.media3.ui.PlayerView;

import com.jobs.photosource.JobsPhotoSourceSheet;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/** Avatar history with gesture-driven expansion and host-controlled playback policy. */
@SuppressLint("ViewConstructor")
@androidx.annotation.OptIn(markerClass = UnstableApi.class)
public final class JobsAvatarHistoryView extends LinearLayout {
    public record Media(Uri uri, boolean video, int thumbnail, Bitmap bitmap) {
        public Media(Uri uri, boolean video, int thumbnail) {
            this(uri, video, thumbnail, null);
        }

        public static Media photo(Bitmap bitmap) {
            return new Media(null, false, 0, bitmap);
        }
    }

    private final JobsUiStyle style;
    private final FrameLayout frame;
    private final ImageView image;
    private final PlayerView video;
    private final LinearLayout controls;
    private final TextView page;
    private final ImageButton mute;
    private final JobsFeedback feedback = new JobsFeedback();
    private final int collapsedHeight, expandedHeight, touchSlop;
    private final Runnable autoPage = () -> move(1);
    private static final ExecutorService IMAGE_WORKER = Executors.newSingleThreadExecutor();
    private List<Media> media = Collections.emptyList();
    private Future<?> imageLoad;
    private long imageRevision;
    private ExoPlayer player;
    private Runnable chooseSource;
    private int selected;
    private boolean expanded, autoEnabled = true, active = true, muted = true;
    private boolean gesture, horizontal, vertical;
    private float downX, downY;

    public JobsAvatarHistoryView(Context context, JobsUiStyle style) {
        super(context);
        this.style = style;
        collapsedHeight = dp(105);
        expandedHeight = dp(280);
        touchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        setOrientation(VERTICAL);
        setBackground(style.background(context, style.surface, style.border, 14));
        frame = new FrameLayout(context);
        frame.setContentDescription(style.text("头像历史"));
        frame.setBackground(style.background(context, style.surface, style.border, 14));
        frame.setClipToOutline(true);
        image = new ImageView(context);
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        frame.addView(image, new FrameLayout.LayoutParams(-1, -1, Gravity.CENTER));
        video = new PlayerView(context);
        video.setUseController(false);
        video.setShowBuffering(PlayerView.SHOW_BUFFERING_ALWAYS);
        video.setShutterBackgroundColor(android.graphics.Color.TRANSPARENT);
        video.setResizeMode(AspectRatioFrameLayout.RESIZE_MODE_ZOOM);
        video.setClickable(false);
        frame.addView(video, new FrameLayout.LayoutParams(-1, -1, Gravity.CENTER));
        video.setVisibility(GONE);
        frame.setOnClickListener(view -> {
            if (!expanded && chooseSource != null) {
                chooseSource.run();
            } else if (chooseSource == null) {
                setExpanded(!expanded, true);
            }
        });
        mute = new ImageButton(context);
        mute.setBackground(style.background(context, 0xcc191919, 0, 22));
        mute.setColorFilter(android.graphics.Color.WHITE);
        mute.setOnClickListener(view -> {
            muted = !muted;
            applyVolume();
            muteTitle();
        });
        FrameLayout.LayoutParams mutePosition = new FrameLayout.LayoutParams(dp(44), dp(44), Gravity.TOP | Gravity.END);
        mutePosition.setMargins(dp(8), dp(8), dp(8), 0);
        frame.addView(mute, mutePosition);
        addView(frame, new LayoutParams(-1, collapsedHeight));

        page = new TextView(context);
        page.setGravity(Gravity.CENTER);
        page.setTextColor(style.secondary);
        addView(page, new LayoutParams(-1, dp(24)));
        controls = new LinearLayout(context);
        addView(controls, new LayoutParams(-1, -2));
        button("上一张", () -> move(-1));
        button("下一张", () -> move(1));
        render();
    }

    public void setPhotoSourceActions(Activity host, Runnable album, Runnable camera) {
        chooseSource = () -> JobsPhotoSourceSheet.show(host, style.surface, style.foreground,
                style.text("相册"), style.text("照相"), style.text("取消"), album, camera);
    }

    public void addPhoto(Media photo) {
        List<Media> updated = new ArrayList<>(media);
        updated.add(0, photo);
        media = Collections.unmodifiableList(updated);
        selected = 0;
        muted = true;
        render();
    }

    public void setMedia(List<Media> items) {
        stopPlayback();
        Media current = media.isEmpty() ? null : media.get(selected);
        media = Collections.unmodifiableList(new ArrayList<>(items));
        int retained = current == null ? -1 : media.indexOf(current);
        selected = retained >= 0 ? retained : Math.max(0, Math.min(selected, media.size() - 1));
        muted = true;
        render();
    }

    public void setAutoPagingEnabled(boolean enabled) {
        autoEnabled = enabled;
        schedule();
    }

    public boolean isAutoPagingAllowed() {
        return autoEnabled && media.size() > 1 && media.stream().noneMatch(Media::video);
    }

    public void setActive(boolean value) {
        active = value;
        render();
    }

    public boolean isExpanded() {
        return expanded;
    }

    private void move(int amount) {
        if (media.size() < 2) return;
        selected = Math.floorMod(selected + amount, media.size());
        muted = true;
        render();
    }

    private void setExpanded(boolean open, boolean fromUser) {
        resize(open ? expandedHeight : collapsedHeight);
        if (expanded == open) {
            schedule();
            return;
        }
        expanded = open;
        render();
        if (open && fromUser) feedback.play(this);
    }

    private void resize(int requested) {
        LayoutParams layout = (LayoutParams) frame.getLayoutParams();
        int height = Math.max(collapsedHeight, Math.min(expandedHeight, requested));
        if (layout.height == height) return;
        layout.height = height;
        frame.setLayoutParams(layout);
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            gesture = event.getY() < frame.getBottom();
            vertical = false;
            horizontal = false;
            downX = event.getX();
            downY = event.getY();
            if (gesture) {
                getParent().requestDisallowInterceptTouchEvent(true);
                removeCallbacks(autoPage);
            }
        }
        if (gesture && action == MotionEvent.ACTION_MOVE) {
            float dx = event.getX() - downX;
            float dy = event.getY() - downY;
            if (!vertical && !horizontal && Math.max(Math.abs(dx), Math.abs(dy)) > touchSlop) {
                vertical = Math.abs(dy) >= Math.abs(dx);
                horizontal = !vertical;
                MotionEvent cancelled = MotionEvent.obtain(event);
                cancelled.setAction(MotionEvent.ACTION_CANCEL);
                super.dispatchTouchEvent(cancelled);
                cancelled.recycle();
            }
            if (vertical) resize((expanded ? expandedHeight : collapsedHeight) + Math.round(dy));
            if (vertical || horizontal) return true;
        }
        if (gesture && (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL)) {
            gesture = false;
            getParent().requestDisallowInterceptTouchEvent(false);
            boolean accepted = action == MotionEvent.ACTION_UP;
            if (vertical) {
                float step = event.getY() - downY;
                boolean open = expanded ? step > -dp(46) : step > dp(46);
                setExpanded(accepted ? open : expanded, accepted);
                return true;
            }
            if (horizontal) {
                float step = event.getX() - downX;
                if (accepted && expanded && Math.abs(step) > dp(32)) move(step < 0 ? 1 : -1);
                else schedule();
                return true;
            }
            schedule();
        }
        return super.dispatchTouchEvent(event);
    }

    private void render() {
        stopPlayback();
        Media item = media.isEmpty() ? null : media.get(selected);
        controls.setVisibility(expanded ? VISIBLE : GONE);
        page.setText(item == null ? style.text("暂无头像") : (selected + 1) + " / " + media.size());
        mute.setVisibility(canPlayVideo() ? VISIBLE : GONE);
        muteTitle();
        showImage(item);
        if (canPlayVideo()) {
            playVideo(item, false);
        }
        schedule();
    }

    private void showImage(Media item) {
        cancelImageLoad();
        image.setVisibility(VISIBLE);
        Drawable old = image.getDrawable();
        if (Build.VERSION.SDK_INT >= 28 && old instanceof AnimatedImageDrawable animation) animation.stop();
        image.setImageDrawable(null);
        if (item == null) return;
        if (item.bitmap() != null) {
            image.setImageBitmap(item.bitmap());
            return;
        }
        if (item.thumbnail() != 0) image.setImageResource(item.thumbnail());
        if (item.video() || !visible()) return;
        long revision = imageRevision;
        Context context = getContext().getApplicationContext();
        imageLoad = IMAGE_WORKER.submit(() -> {
            Drawable drawable;
            try {
                drawable = decodeImage(context, item.uri());
            } catch (IOException | IllegalArgumentException | SecurityException ignored) {
                return;
            }
            post(() -> {
                if (drawable == null || revision != imageRevision || !visible()) return;
                image.setImageDrawable(drawable);
                if (Build.VERSION.SDK_INT >= 28 && drawable instanceof AnimatedImageDrawable animation) animation.start();
            });
        });
    }

    private static Drawable decodeImage(Context context, Uri uri) throws IOException {
        if (Build.VERSION.SDK_INT >= 28) {
            return ImageDecoder.decodeDrawable(ImageDecoder.createSource(context.getContentResolver(), uri),
                    (decoder, info, source) -> {
                        int longest = Math.max(info.getSize().getWidth(), info.getSize().getHeight());
                        if (longest > 960) decoder.setTargetSampleSize((longest + 959) / 960);
                    });
        }
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream source = context.getContentResolver().openInputStream(uri)) {
            BitmapFactory.decodeStream(source, null, bounds);
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        int longest = Math.max(bounds.outWidth, bounds.outHeight);
        options.inSampleSize = 1;
        while (longest / options.inSampleSize > 960) options.inSampleSize *= 2;
        try (InputStream source = context.getContentResolver().openInputStream(uri)) {
            Bitmap bitmap = BitmapFactory.decodeStream(source, null, options);
            return bitmap == null ? null : new BitmapDrawable(context.getResources(), bitmap);
        }
    }

    private void cancelImageLoad() {
        imageRevision++;
        if (imageLoad != null) imageLoad.cancel(true);
        imageLoad = null;
    }

    private void stopPlayback() {
        if (player != null) {
            ExoPlayer stopped = player;
            player = null;
            video.setPlayer(null);
            stopped.release();
        }
        video.setVisibility(GONE);
    }

    private void playVideo(Media item, boolean preferSoftwareDecoder) {
        DefaultRenderersFactory renderers = new DefaultRenderersFactory(getContext());
        if (preferSoftwareDecoder) {
            renderers.setMediaCodecSelector((mimeType, secure, tunneled) -> {
                List<MediaCodecInfo> decoders = MediaCodecSelector.DEFAULT.getDecoderInfos(mimeType, secure, tunneled);
                if (!mimeType.startsWith("video/")) {
                    return decoders;
                }
                List<MediaCodecInfo> softwareFirst = new ArrayList<>(decoders);
                softwareFirst.sort(Comparator.comparing(decoder -> !decoder.softwareOnly));
                return softwareFirst;
            });
        }
        ExoPlayer current = new ExoPlayer.Builder(getContext(), renderers).build();
        player = current;
        current.setMediaItem(MediaItem.fromUri(item.uri()));
        current.setRepeatMode(Player.REPEAT_MODE_ONE);
        current.addListener(new Player.Listener() {
            @Override public void onRenderedFirstFrame() {
                if (player == current) image.setVisibility(INVISIBLE);
            }

            @Override public void onPlayerError(PlaybackException error) {
                if (player != current) return;
                stopPlayback();
                if (!preferSoftwareDecoder && error.errorCode == PlaybackException.ERROR_CODE_DECODING_FAILED
                        && canPlayVideo()) {
                    playVideo(item, true);
                    return;
                }
                mute.setVisibility(GONE);
                image.setVisibility(VISIBLE);
            }
        });
        applyVolume();
        video.setVisibility(VISIBLE);
        video.setPlayer(current);
        current.prepare();
        current.play();
    }

    private void applyVolume() {
        if (player != null) {
            player.setVolume(muted ? 0f : 1f);
        }
    }

    private void muteTitle() {
        mute.setImageResource(muted ? android.R.drawable.ic_lock_silent_mode : android.R.drawable.ic_lock_silent_mode_off);
        mute.setContentDescription(style.text(muted ? "开启声音" : "关闭声音"));
    }

    private boolean visible() {
        return active && isAttachedToWindow() && isShown() && getWindowVisibility() == VISIBLE;
    }

    private boolean canPlayVideo() {
        return expanded && visible() && !media.isEmpty() && media.get(selected).video();
    }

    private void schedule() {
        removeCallbacks(autoPage);
        if (expanded && visible() && !gesture && isAutoPagingAllowed()) postDelayed(autoPage, 3200);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        feedback.attach(this);
        render();
    }

    @Override
    public void onVisibilityAggregated(boolean visible) {
        super.onVisibilityAggregated(visible);
        if (frame != null) render();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        removeCallbacks(autoPage);
        cancelImageLoad();
        stopPlayback();
        if (Build.VERSION.SDK_INT >= 28 && image.getDrawable() instanceof AnimatedImageDrawable animation) animation.stop();
        feedback.detach();
    }

    private Button button(String key, Runnable action) {
        Button button = new Button(getContext());
        button.setText(style.text(key));
        button.setTextColor(style.accent);
        button.setAllCaps(false);
        button.setBackground(style.background(getContext(), style.surface, style.border, 8));
        button.setOnClickListener(view -> action.run());
        LayoutParams layout = new LayoutParams(0, dp(45), 1);
        layout.setMargins(dp(3), 0, dp(3), dp(4));
        controls.addView(button, layout);
        return button;
    }

    private int dp(int amount) {
        return JobsUiStyle.dp(getContext(), amount);
    }
}
