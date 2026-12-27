package com.jobs.androidjava.demos;

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.jobs.androidjava.shell.Ui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;

public final class DemoPanel {
    /** Same-route appearance rebuilds only. Keep views and callbacks out of this state. */
    public static final class ThemeState {
        Boolean initialSecure;
        MediaGridLab.State mediaGrid;
    }

    public final ThemeState themeState;
    public final Activity activity;
    public final LinearLayout root;
    public final Ui ui;
    public final String locale;
    private final BiFunction<String, String, String> translate;
    private final Consumer<String> navigator;
    private final BiConsumer<Intent, Consumer<Intent>> launcher;
    private final List<Runnable> exitActions = new ArrayList<>();
    private Runnable localBack;
    private boolean closed;
    private boolean rebuilding;

    public DemoPanel(Activity activity, LinearLayout root, Ui ui, String locale,
                     BiFunction<String, String, String> translate, Consumer<String> navigator,
                     BiConsumer<Intent, Consumer<Intent>> launcher) {
        this(activity, root, ui, locale, translate, navigator, launcher, null);
    }

    public DemoPanel(Activity activity, LinearLayout root, Ui ui, String locale,
                     BiFunction<String, String, String> translate, Consumer<String> navigator,
                     BiConsumer<Intent, Consumer<Intent>> launcher, ThemeState retained) {
        this.themeState = retained == null ? new ThemeState() : retained;
        this.activity = activity;
        this.root = root;
        this.ui = ui;
        this.locale = locale;
        this.translate = translate;
        this.navigator = navigator;
        this.launcher = launcher;
    }

    public String t(String value) {
        return translate.apply(value, locale);
    }

    public String format(String template, Object... args) {
        return String.format(java.util.Locale.forLanguageTag(locale), t(template), args);
    }

    public TextView text(String value) {
        TextView text = ui.text(t(value), 16, ui.text);
        text.setTextIsSelectable(true);
        return text;
    }

    public TextView caption(String value) {
        return ui.text(t(value), 14, ui.muted);
    }

    public EditText field(String hint, String initial) {
        return ui.field(t(hint), initial);
    }

    public Button action(String title, Runnable run) {
        Button button = ui.button(t(title), true, run);
        add(button);
        return button;
    }

    public LinearLayout card() {
        LinearLayout card = ui.column();
        ui.pad(card, 13, 12);
        card.setBackground(ui.shape(ui.surface, ui.border, 12));
        add(card);
        return card;
    }

    public void add(View view) {
        add(root, view);
    }

    public void add(LinearLayout parent, View view) {
        LinearLayout.LayoutParams layout = new LinearLayout.LayoutParams(-1, -2);
        layout.topMargin = ui.dp(8);
        parent.addView(view, layout);
    }

    public void cleanup(Runnable action) {
        if (closed) action.run();
        else exitActions.add(action);
    }

    public ThemeState retainForRebuild() {
        rebuilding = true;
        return themeState;
    }

    public boolean isRebuilding() {
        return rebuilding;
    }

    public boolean active() {
        return !closed;
    }

    public void setLocalBack(Runnable action) {
        localBack = action;
    }

    public boolean handleLocalBack() {
        if (closed || localBack == null) return false;
        localBack.run();
        return true;
    }

    public void open(String id) {
        if (!closed) navigator.accept(id);
    }

    public void launchForResult(Intent intent, Consumer<Intent> callback) {
        if (closed) return;
        launcher.accept(intent, result -> { if (active()) callback.accept(result); });
    }

    public void close() {
        if (closed) return;
        closed = true;
        for (int index = exitActions.size() - 1; index >= 0; index -= 1) exitActions.get(index).run();
        exitActions.clear();
    }
}
