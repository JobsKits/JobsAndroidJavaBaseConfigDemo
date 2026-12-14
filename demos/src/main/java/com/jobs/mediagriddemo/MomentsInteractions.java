package com.jobs.mediagriddemo;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.icu.text.BreakIterator;
import android.os.Build;
import android.text.Layout;
import android.text.SpannableString;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.view.Gravity;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

/** Demo-only text and action menu, adapted to the host's active palette. */
public final class MomentsInteractions {
    private MomentsInteractions() { }

    public static void bindBody(TextView view, String content, String more, String less, int linkColor) {
        view.setTextIsSelectable(false);
        view.setMovementMethod(LinkMovementMethod.getInstance());
        boolean[] expanded = {false};
        int[] lastWidth = {0};
        Runnable update = new Runnable() {
            @Override public void run() {
                int width = view.getWidth() - view.getCompoundPaddingLeft() - view.getCompoundPaddingRight();
                if (width <= 0) {
                    view.setText(content);
                    return;
                }
                lastWidth[0] = width;
                Layout full = layout(view, content, width);
                if (full.getLineCount() <= 3) {
                    view.setText(content);
                    return;
                }
                String display;
                String action;
                if (expanded[0]) {
                    action = less;
                    display = content + " " + action;
                } else {
                    action = more;
                    String suffix = "…" + action;
                    BreakIterator cluster = BreakIterator.getCharacterInstance();
                    cluster.setText(content);
                    int end = cluster.preceding(Math.min(content.length(), full.getLineEnd(2) + 1));
                    if (end == BreakIterator.DONE) end = 0;
                    display = content.substring(0, end).trim() + suffix;
                    while (layout(view, display, width).getLineCount() > 3 && end > 0) {
                        end = cluster.preceding(end);
                        display = content.substring(0, Math.max(0, end)).trim() + suffix;
                    }
                }
                SpannableString styled = new SpannableString(display);
                Runnable refresh = this;
                styled.setSpan(new ClickableSpan() {
                    @Override public void onClick(View widget) {
                        expanded[0] = !expanded[0];
                        refresh.run();
                    }
                    @Override public void updateDrawState(TextPaint ds) {
                        ds.setColor(linkColor);
                    }
                }, display.length() - action.length(), display.length(), 0);
                view.setText(styled);
            }
        };
        view.addOnLayoutChangeListener((v, l, t, r, b, oldL, oldT, oldR, oldB) -> {
            int width = r - l - view.getCompoundPaddingLeft() - view.getCompoundPaddingRight();
            if (width > 0 && lastWidth[0] != width) view.post(update);
        });
        view.post(update);
    }

    private static Layout layout(TextView view, String value, int width) {
        return StaticLayout.Builder.obtain(value, 0, value.length(), view.getPaint(), width)
                .setIncludePad(view.getIncludeFontPadding())
                .setBreakStrategy(view.getBreakStrategy())
                .setHyphenationFrequency(view.getHyphenationFrequency())
                .build();
    }

    public static PopupWindow showMenu(View anchor, int surface, int textColor, int lineColor,
                                       String like, String comment, Runnable onLike, Runnable onComment) {
        FrameLayout panel = new FrameLayout(anchor.getContext());
        int width = dp(anchor, 207);
        int height = dp(anchor, 44);
        PopupWindow popup = new PopupWindow(panel, width, height, true);
        popup.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        popup.setOutsideTouchable(true);
        if (Build.VERSION.SDK_INT >= 29) popup.setTouchModal(false);
        LinearLayout row = new LinearLayout(anchor.getContext());
        row.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable background = new GradientDrawable();
        background.setColor(surface);
        background.setCornerRadius(dp(anchor, 8));
        row.setBackground(background);
        panel.addView(row, new FrameLayout.LayoutParams(-1, dp(anchor, 36), Gravity.CENTER));
        addAction(row, "♡  " + like, textColor, popup, onLike);
        View separator = new View(anchor.getContext());
        separator.setBackgroundColor(lineColor);
        row.addView(separator, new LinearLayout.LayoutParams(dp(anchor, 1), dp(anchor, 16)));
        addAction(row, "▢  " + comment, textColor, popup, onComment);
        ViewTreeObserver observer = anchor.getViewTreeObserver();
        ViewTreeObserver.OnScrollChangedListener close = popup::dismiss;
        observer.addOnScrollChangedListener(close);
        popup.setOnDismissListener(() -> {
            if (observer.isAlive()) observer.removeOnScrollChangedListener(close);
        });
        popup.showAsDropDown(anchor, -width - dp(anchor, 4), -(anchor.getHeight() + height) / 2);
        return popup;
    }

    private static void addAction(LinearLayout row, String title, int color, PopupWindow popup, Runnable action) {
        TextView button = new TextView(row.getContext());
        button.setText(title);
        button.setTextColor(color);
        button.setGravity(Gravity.CENTER);
        button.setFocusable(true);
        button.setOnClickListener(v -> {
            popup.dismiss();
            action.run();
        });
        row.addView(button, new LinearLayout.LayoutParams(0, -1, 1));
    }

    private static int dp(View view, int points) {
        return Math.round(points * view.getResources().getDisplayMetrics().density);
    }
}
