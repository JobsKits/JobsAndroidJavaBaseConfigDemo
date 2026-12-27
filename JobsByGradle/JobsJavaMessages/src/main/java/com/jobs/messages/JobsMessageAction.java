package com.jobs.messages;

import java.util.function.Consumer;

/** Appearance and callback for a horizontal swipe action. */
public final class JobsMessageAction {
    final String title;
    int background;
    int tint = android.graphics.Color.WHITE;
    int icon;
    Consumer<JobsMessageItem> callback;

    public JobsMessageAction(String title) {
        this.title = title;
    }

    public JobsMessageAction byBackground(int color) {
        background = color;
        return this;
    }

    public JobsMessageAction byTint(int color) {
        tint = color;
        return this;
    }

    public JobsMessageAction byIcon(int drawable) {
        icon = drawable;
        return this;
    }

    public JobsMessageAction onTap(Consumer<JobsMessageItem> action) {
        callback = action;
        return this;
    }
}
