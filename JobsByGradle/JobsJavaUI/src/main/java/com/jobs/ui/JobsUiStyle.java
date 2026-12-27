package com.jobs.ui;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;

import java.util.function.Function;

/** Host palette and localization for the reusable views. */
public final class JobsUiStyle {
    public final int surface, foreground, secondary, border, accent, onAccent, danger;
    private final Function<String, String> translate;

    public JobsUiStyle(int surface, int foreground, int secondary, int border,
                       int accent, int onAccent, int danger, Function<String, String> translate) {
        this.surface = surface;
        this.foreground = foreground;
        this.secondary = secondary;
        this.border = border;
        this.accent = accent;
        this.onAccent = onAccent;
        this.danger = danger;
        this.translate = translate;
    }

    public String text(String key) {
        return translate.apply(key);
    }

    public static int dp(Context context, int amount) {
        return Math.round(amount * context.getResources().getDisplayMetrics().density);
    }

    public GradientDrawable background(Context context, int color, int outline, int radius) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(context, radius));
        drawable.setStroke(dp(context, 1), outline);
        return drawable;
    }
}
