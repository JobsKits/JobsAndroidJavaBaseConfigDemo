package com.jobs.androidjava.shell;

import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.ViewConfiguration;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class CatalogFloatingClock extends TextView {
    public static final class Position {
        private boolean atEnd;
        private float y;
    }

    private final FrameLayout host;
    private final Position position;
    private final int inset;
    private final int touchSlop;
    private final Runnable tick;
    private final OnLayoutChangeListener hostLayoutListener;
    private float startX, startY, baseX, baseY;
    private boolean dragging;
    private boolean tracking;

    public CatalogFloatingClock(FrameLayout host, Position position, String label, Locale locale, ShellColors colors,
                                Runnable open, Runnable hide) {
        super(host.getContext());
        this.host = host;
        this.position = position;
        inset = dp(8);
        touchSlop = ViewConfiguration.get(getContext()).getScaledTouchSlop();
        GradientDrawable plate = new GradientDrawable();
        plate.setColor(colors.accent);
        plate.setCornerRadius(dp(10));
        setBackground(plate);
        setTextColor(colors.onAccent);
        setTextSize(17);
        setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        setGravity(Gravity.CENTER);
        setPadding(dp(15), dp(7), dp(15), dp(7));
        setFocusable(true);
        setOnClickListener(view -> open.run());
        setOnLongClickListener(view -> {
            hide.run();
            host.removeView(this);
            return true;
        });
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss", locale);
        tick = new Runnable() {
            @Override public void run() {
                setText(label + "\n" + LocalTime.now().format(formatter));
                if (isAttachedToWindow() && getWindowVisibility() == VISIBLE) postDelayed(this, 1000);
            }
        };
        tick.run();
        hostLayoutListener = (view, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            if (!dragging) place();
        };
        addOnLayoutChangeListener(hostLayoutListener);
        host.addView(this, new FrameLayout.LayoutParams(-2, -2));
    }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        int limit = Math.round(MeasureSpec.getSize(widthSpec) * .68f);
        super.onMeasure(MeasureSpec.makeMeasureSpec(limit, MeasureSpec.AT_MOST), heightSpec);
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        host.addOnLayoutChangeListener(hostLayoutListener);
        updateTicker(getWindowVisibility());
    }

    @Override protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        updateTicker(visibility);
    }

    @Override protected void onDetachedFromWindow() {
        host.removeOnLayoutChangeListener(hostLayoutListener);
        tracking = dragging = false;
        removeCallbacks(tick);
        super.onDetachedFromWindow();
    }

    private void updateTicker(int visibility) {
        if (tick == null) return;
        removeCallbacks(tick);
        if (visibility == VISIBLE && isAttachedToWindow()) tick.run();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void place() {
        setX(position.atEnd ? Math.max(inset, host.getWidth() - getWidth() - inset) : inset);
        setY(Math.max(0, host.getHeight() - getHeight() - inset) * position.y);
    }

    @Override public boolean onTouchEvent(MotionEvent event) {
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN -> {
                tracking = true;
                dragging = false;
                startX = event.getRawX();
                startY = event.getRawY();
                baseX = getX();
                baseY = getY();
            }
            case MotionEvent.ACTION_MOVE, MotionEvent.ACTION_UP -> {
                if (!tracking) return true;
                float dx = event.getRawX() - startX;
                float dy = event.getRawY() - startY;
                // 一旦超过移动阈值，即便拖回起点也只执行吸边。
                if (Math.hypot(dx, dy) > touchSlop) dragging = true;
                if (dragging) {
                    setX(Math.max(0, Math.min(baseX + dx, host.getWidth() - getWidth())));
                    setY(Math.max(0, Math.min(baseY + dy, host.getHeight() - getHeight() - inset)));
                }
                if (event.getActionMasked() != MotionEvent.ACTION_UP) return true;
                tracking = false;
                if (!dragging) {
                    long held = event.getEventTime() - event.getDownTime();
                    return held >= ViewConfiguration.getLongPressTimeout() ? performLongClick() : performClick();
                }
                position.atEnd = getX() + getWidth() / 2f > host.getWidth() / 2f;
                position.y = getY() / Math.max(1f, host.getHeight() - getHeight() - inset);
                dragging = false;
                place();
            }
            case MotionEvent.ACTION_POINTER_DOWN, MotionEvent.ACTION_CANCEL -> {
                tracking = false;
                dragging = false;
                place();
            }
            default -> { }
        }
        return true;
    }
}
