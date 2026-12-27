package com.jobs.messages;

import android.content.Context;
import android.view.View;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** Presentation options and actions for one stable message. */
public final class JobsMessageItem {
    @FunctionalInterface
    public interface RowFactory {
        View create(Context context, JobsMessageItem message);
    }

    @FunctionalInterface
    public interface SelectorFactory {
        View create(Context context, JobsMessageItem message, boolean selected);
    }

    final String id;
    final String title;
    String summary = "";
    RowFactory rowFactory;
    SelectorFactory selectorFactory;
    Consumer<JobsMessageItem> onTap;
    List<JobsMessageAction> swipeActions;
    boolean pinned;

    public JobsMessageItem(String id, String title) {
        this.id = id;
        this.title = title;
    }

    public String id() { return id; }
    public String title() { return title; }
    public String summary() { return summary; }
    public boolean isPinned() { return pinned; }

    public JobsMessageItem bySummary(String value) {
        summary = value;
        return this;
    }

    public JobsMessageItem byRow(RowFactory factory) {
        rowFactory = factory;
        return this;
    }

    public JobsMessageItem bySelector(SelectorFactory factory) {
        selectorFactory = factory;
        return this;
    }

    public JobsMessageItem onTap(Consumer<JobsMessageItem> action) {
        onTap = action;
        return this;
    }

    /** Missing actions keep the default delete button. An empty list disables the swipe tray. */
    public JobsMessageItem bySwipeActions(List<JobsMessageAction> actions) {
        swipeActions = new ArrayList<>(actions);
        return this;
    }

    public JobsMessageItem byPinned(boolean value) {
        pinned = value;
        return this;
    }
}
