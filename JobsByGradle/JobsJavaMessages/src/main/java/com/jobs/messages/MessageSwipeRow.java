package com.jobs.messages;

import android.content.Context;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;

/** Keeps the exposed actions independently scrollable once the row is open. */
final class MessageSwipeRow extends FrameLayout {
    private final View content;
    private final HorizontalScrollView tray;
    private final int maximumReveal;
    private final int slop;
    private boolean tracking;
    private float downX;
    private float downY;
    private float startReveal;

    MessageSwipeRow(Context context, View content, HorizontalScrollView tray, int maximumReveal) {
        super(context);
        this.content = content;
        this.tray = tray;
        this.maximumReveal = maximumReveal;
        slop = ViewConfiguration.get(context).getScaledTouchSlop();
        tray.setOverScrollMode(OVER_SCROLL_IF_CONTENT_SCROLLS);
        tray.setFillViewport(true);
        LayoutParams trayLayout = new LayoutParams(maximumReveal, LayoutParams.MATCH_PARENT, Gravity.RIGHT);
        addView(tray, trayLayout);
        addView(content, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        setReveal(0);
    }

    @Override protected void onSizeChanged(int width, int height, int previousWidth, int previousHeight) {
        super.onSizeChanged(width, height, previousWidth, previousHeight);
        int shownWidth = revealLimit();
        if (tray.getLayoutParams().width != shownWidth) {
            tray.getLayoutParams().width = shownWidth;
            tray.requestLayout();
        }
    }

    @Override public boolean onInterceptTouchEvent(MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            downX = event.getX();
            downY = event.getY();
            startReveal = -content.getTranslationX();
            tracking = downX < getWidth() - startReveal;
        }
        if (tracking && event.getActionMasked() == MotionEvent.ACTION_MOVE) {
            float dx = event.getX() - downX;
            float dy = event.getY() - downY;
            if (Math.abs(dx) > slop && Math.abs(dx) > Math.abs(dy)
                    && (dx < 0 || startReveal > 0)) {
                getParent().requestDisallowInterceptTouchEvent(true);
                return true;
            }
        }
        return false;
    }

    @Override public boolean onTouchEvent(MotionEvent event) {
        if (!tracking) return false;
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_MOVE -> setReveal(Math.min(revealLimit(),
                    Math.max(0, startReveal + downX - event.getX())));
            case MotionEvent.ACTION_UP -> {
                setReveal(-content.getTranslationX() >= revealLimit() / 2f ? revealLimit() : 0);
                getParent().requestDisallowInterceptTouchEvent(false);
                tracking = false;
            }
            case MotionEvent.ACTION_CANCEL -> {
                setReveal(startReveal);
                getParent().requestDisallowInterceptTouchEvent(false);
                tracking = false;
            }
            default -> { }
        }
        return true;
    }

    void closeTray() { setReveal(0); }

    private int revealLimit() { return Math.min(maximumReveal, Math.round(getWidth() * 0.84f)); }

    private void setReveal(float width) {
        content.setTranslationX(-width);
        tray.setVisibility(width > 0 ? VISIBLE : INVISIBLE);
    }
}
