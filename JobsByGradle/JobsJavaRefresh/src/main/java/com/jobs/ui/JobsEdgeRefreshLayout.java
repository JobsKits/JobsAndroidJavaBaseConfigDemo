package com.jobs.ui;

import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.FrameLayout;
import android.widget.ProgressBar;

/** 为已有滚动视图增加双端刷新。数据加载和清理由宿主控制。 */
@SuppressLint("ViewConstructor")
public final class JobsEdgeRefreshLayout extends FrameLayout {
    public enum IndicatorStyle { SYSTEM, DOUBLE_DOT }

    @FunctionalInterface
    public interface OnRefreshListener {
        /** true 表示从起点拉动，false 表示从末尾拉动。 */
        void onRefresh(boolean leading);
    }

    private final View content;
    private final JobsUiStyle style;
    private final boolean horizontal;
    private final OnRefreshListener listener;
    private float startX;
    private float startY;
    private boolean atStart;
    private boolean atEnd;
    private boolean refreshing;
    private boolean leading;
    private View indicator;
    private IndicatorStyle indicatorStyle = IndicatorStyle.SYSTEM;

    public JobsEdgeRefreshLayout(View content, JobsUiStyle style, boolean horizontal, OnRefreshListener listener) {
        super(content.getContext());
        this.content = content;
        this.style = style;
        this.horizontal = horizontal;
        this.listener = listener;
        setBackground(style.background(getContext(), style.surface, style.border, 10));
        addView(content, new FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT));
    }

    public void setIndicatorStyle(IndicatorStyle value) {
        if (value == indicatorStyle) return;
        indicatorStyle = value;
        updateIndicator();
    }

    public boolean isRefreshing() {
        return refreshing;
    }

    public void refresh(boolean leading) {
        if (refreshing) return;
        this.leading = leading;
        refreshing = true;
        updateIndicator();
        listener.onRefresh(leading);
    }

    /** 主线程加载完成或取消加载后移除指示器，允许下次刷新。 */
    public void finishRefresh() {
        refreshing = false;
        updateIndicator();
    }

    @Override protected void onDetachedFromWindow() {
        finishRefresh();
        super.onDetachedFromWindow();
    }

    @Override public boolean dispatchTouchEvent(MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            startX = event.getX();
            startY = event.getY();
            atStart = !canScroll(-1);
            atEnd = !canScroll(1);
            if (!horizontal && getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
        }
        super.dispatchTouchEvent(event);
        if (event.getActionMasked() == MotionEvent.ACTION_UP) {
            float dx = event.getX() - startX;
            float dy = event.getY() - startY;
            float distance = horizontal ? dx : dy;
            float crossAxis = horizontal ? dy : dx;
            if (Math.abs(distance) > Math.max(dp(52), Math.abs(crossAxis))) {
                if (distance > 0 && atStart) refresh(true);
                if (distance < 0 && atEnd) refresh(false);
            }
        }
        if (!horizontal && getParent() != null &&
                (event.getActionMasked() == MotionEvent.ACTION_UP || event.getActionMasked() == MotionEvent.ACTION_CANCEL)) {
            getParent().requestDisallowInterceptTouchEvent(false);
        }
        return true;
    }

    private boolean canScroll(int direction) {
        return horizontal ? content.canScrollHorizontally(direction) : content.canScrollVertically(direction);
    }

    private void updateIndicator() {
        if (indicator != null) {
            removeView(indicator);
            indicator = null;
        }
        if (!refreshing) return;
        if (indicatorStyle == IndicatorStyle.SYSTEM) {
            ProgressBar spinner = new ProgressBar(getContext());
            spinner.setIndeterminateTintList(ColorStateList.valueOf(style.accent));
            indicator = spinner;
        } else {
            indicator = new DoubleDotIndicator(getContext());
        }
        indicator.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        indicator.setBackground(style.background(getContext(), style.surface, style.border, 9));
        int gravity = horizontal ? Gravity.CENTER_VERTICAL | (leading ? Gravity.LEFT : Gravity.RIGHT)
                : Gravity.CENTER_HORIZONTAL | (leading ? Gravity.TOP : Gravity.BOTTOM);
        FrameLayout.LayoutParams size = new FrameLayout.LayoutParams(dp(40), dp(40), gravity);
        size.setMargins(dp(8), dp(8), dp(8), dp(8));
        addView(indicator, size);
    }

    private int dp(int value) {
        return JobsUiStyle.dp(getContext(), value);
    }

    private final class DoubleDotIndicator extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final ValueAnimator animation = ValueAnimator.ofFloat(0, 1);
        private float offset;

        DoubleDotIndicator(Context context) {
            super(context);
            animation.setDuration(620);
            animation.setRepeatCount(ValueAnimator.INFINITE);
            animation.setInterpolator(new LinearInterpolator());
            animation.addUpdateListener(animator -> {
                offset = (float) Math.cos((float) animator.getAnimatedValue() * Math.PI * 2);
                invalidate();
            });
        }

        @Override protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            animation.start();
        }

        @Override protected void onDetachedFromWindow() {
            animation.cancel();
            super.onDetachedFromWindow();
        }

        @Override protected void onDraw(Canvas canvas) {
            float centerX = getWidth() / 2f;
            float centerY = getHeight() / 2f;
            paint.setColor(style.accent);
            canvas.drawCircle(centerX + offset * dp(9), centerY, dp(4), paint);
            paint.setColor(style.danger);
            canvas.drawCircle(centerX - offset * dp(9), centerY, dp(4), paint);
        }
    }
}
