package com.jobs.androidjava;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Insets;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.window.OnBackInvokedDispatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListPopupWindow;
import android.widget.ScrollView;
import android.widget.TextView;

import com.jobs.androidjava.demos.DemoPanel;
import com.jobs.androidjava.demos.DemoRegistry;
import com.jobs.androidjava.shell.Catalog;
import com.jobs.androidjava.shell.CatalogIcon;
import com.jobs.androidjava.shell.CatalogFloatingClock;
import com.jobs.androidjava.shell.Preferences;
import com.jobs.androidjava.shell.Ui;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class MainActivity extends Activity {
    private static final String HOME = "@home";
    private static final String SEARCH = "@search";
    private static final String SETTINGS = "@settings";
    private static final String RECENT = "@recent";
    private static final String PINNED = "@pinned";
    private static final String CLOCK = "@clock";
    private static final String REORDER = "@reorder";
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final ArrayList<String> pages = new ArrayList<>();
    private final Set<String> expanded = new HashSet<>();
    private final CatalogFloatingClock.Position clockPosition = new CatalogFloatingClock.Position();
    private Preferences preferences;
    private Catalog catalog;
    private Ui ui;
    private String locale = "en";
    private FrameLayout windowRoot;
    private FrameLayout drawer;
    private ListPopupWindow navigationMenu;
    private ScrollView scroll;
    private LinearLayout layout;
    private Runnable cleanup;
    private DemoPanel currentDemo;
    private java.util.function.Consumer<Intent> pendingResult;
    private boolean homeRendered;
    private boolean showingSplash;
    private boolean settingsLanguagesExpanded;
    private int homeScroll;
    private String query = "";
    private boolean focusSearch;

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        preferences = new Preferences(this);
        setTheme(preferences.dark() ? R.style.JobsThemeNight : R.style.JobsThemeDay);
        if (Build.VERSION.SDK_INT >= 30) getWindow().setDecorFitsSystemWindows(false);
        if (Build.VERSION.SDK_INT >= 29) getWindow().setNavigationBarContrastEnforced(false);
        pages.add(HOME);
        try {
            catalog = new Catalog(this);
        } catch (Exception failure) {
            Ui errorUi = new Ui(this, preferences.dark());
            TextView message = errorUi.text(Catalog.loadError(this, preferences.locale()) + "\n" + failure.getMessage(), 16, errorUi.text);
            errorUi.pad(message, 24, 36);
            message.setBackgroundColor(errorUi.bg);
            setContentView(message);
            return;
        }
        if (saved != null) {
            ArrayList<String> restoredPages = saved.getStringArrayList("pages");
            if (restoredPages != null && !restoredPages.isEmpty()) {
                pages.clear();
                pages.addAll(restoredPages);
            }
            ArrayList<String> restoredExpanded = saved.getStringArrayList("expanded");
            if (restoredExpanded != null) expanded.addAll(restoredExpanded);
            query = saved.getString("query", "");
            homeScroll = saved.getInt("homeScroll");
        } else if (!catalog.groups.isEmpty()) {
            expanded.add(catalog.groups.get(0).id);
        }
        showingSplash = saved == null && preferences.splash();
        render();
        if (Build.VERSION.SDK_INT >= 33) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT,
                    () -> { if (!navigateBack()) moveTaskToBack(false); });
        }
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putStringArrayList("pages", new ArrayList<>(pages));
        out.putStringArrayList("expanded", new ArrayList<>(expanded));
        out.putString("query", query);
        out.putInt("homeScroll", homeRendered && scroll != null ? scroll.getScrollY() : homeScroll);
    }

    @Override public void onConfigurationChanged(Configuration configuration) {
        super.onConfigurationChanged(configuration);
        refreshAppearance();
    }

    private void refreshAppearance() {
        // The external picker still owns a callback into the current panel.
        if (pendingResult != null) return;
        if (catalog != null && (!locale.equals(preferences.locale()) || ui.dark != preferences.dark())) {
            boolean wasOpen = drawer != null;
            ThemeViewState state = ThemeViewState.capture(windowRoot);
            stashHomeScroll();
            render(currentDemo == null ? null : currentDemo.retainForRebuild());
            state.restore(windowRoot);
            if (wasOpen) showDrawer();
        }
    }

    // Earlier releases deliver system back through the Activity override.
    @SuppressLint("GestureBackNavigation")
    @Override public void onBackPressed() {
        if (!navigateBack()) super.onBackPressed();
    }

    private boolean navigateBack() {
        if (navigationMenu != null && navigationMenu.isShowing()) {
            navigationMenu.dismiss();
        } else if (drawer != null) {
            windowRoot.removeView(drawer);
            drawer = null;
        } else if (showingSplash) {
            finishSplash();
        } else if (currentDemo != null && currentDemo.handleLocalBack()) {
            hideKeyboard();
        } else if (pages.size() > 1) {
            hideKeyboard();
            String departed = pages.remove(pages.size() - 1);
            if (SETTINGS.equals(departed)) settingsLanguagesExpanded = false;
            if (HOME.equals(pages.get(pages.size() - 1)) && catalog.find(departed) != null) {
                if (preferences.returnToTop()) homeScroll = 0;
                if (preferences.collapseOnReturn()) expanded.clear();
            }
            render();
        } else {
            return false;
        }
        return true;
    }

    private void launchDemoActivity(Intent intent, java.util.function.Consumer<Intent> callback) {
        pendingResult = callback;
        try {
            startActivityForResult(intent, 4026);
        } catch (RuntimeException failure) {
            pendingResult = null;
            throw failure;
        }
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        super.onActivityResult(request, result, data);
        if (request != 4026) return;
        java.util.function.Consumer<Intent> callback = pendingResult;
        pendingResult = null;
        if (callback != null) callback.accept(result == RESULT_OK ? data : null);
        refreshAppearance();
    }

    @Override protected void onDestroy() {
        pendingResult = null;
        closeContent();
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    private String t(String value) {
        return catalog.label(value, locale);
    }

    private void closeContent() {
        if (ui != null) ui.dismissDialogs();
        currentDemo = null;
        if (cleanup == null) return;
        cleanup.run();
        cleanup = null;
    }

    private void stashHomeScroll() {
        if (homeRendered && scroll != null) homeScroll = scroll.getScrollY();
    }

    private void go(String target) {
        stashHomeScroll();
        hideKeyboard();
        query = "";
        focusSearch = target.equals(SEARCH);
        pages.add(target);
        render();
    }

    void open(String id) {
        Catalog.Entry entry = catalog.find(id);
        if (entry == null) return;
        if (pages.get(pages.size() - 1).equals(SEARCH)) preferences.remember("queries", query.trim(), 20);
        if (entry.children.isEmpty()) preferences.remember("recents", id, 30);
        stashHomeScroll();
        hideKeyboard();
        pages.add(id);
        render();
    }

    private void hideKeyboard() {
        View focused = getCurrentFocus();
        if (focused != null) {
            ((InputMethodManager) getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(focused.getWindowToken(), 0);
            focused.clearFocus();
        }
    }

    private void render() {
        render(null);
    }

    private void render(DemoPanel.ThemeState retained) {
        if (navigationMenu != null) navigationMenu.dismiss();
        closeContent();
        boolean dark = preferences.dark();
        if (ui != null && ui.dark != dark) setTheme(dark ? R.style.JobsThemeNight : R.style.JobsThemeDay);
        ui = new Ui(this, dark);
        getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(ui.bg));
        locale = preferences.locale();
        drawer = null;
        scroll = null;
        homeRendered = false;
        String active = pages.get(pages.size() - 1);
        boolean constrainColumn = !showingSplash && active.startsWith("@");
        LinearLayout content = ui.column();
        layout = content;
        windowRoot = new FrameLayout(this) {
            @Override protected void onMeasure(int widthSpec, int heightSpec) {
                if (constrainColumn && content.getParent() == this) {
                    int available = MeasureSpec.getSize(widthSpec) - getPaddingLeft() - getPaddingRight();
                    content.getLayoutParams().width = Math.max(0, Math.min(available, ui.dp(840)));
                }
                super.onMeasure(widthSpec, heightSpec);
            }
        };
        Catalog.Entry containerGroup = catalog.find("micro-apps");
        boolean lesson = containerGroup != null && containerGroup.children.contains(catalog.find(active));
        boolean plainPage = HOME.equals(active) || SEARCH.equals(active) || lesson;
        windowRoot.setBackgroundColor(plainPage ? (ui.plainBackground) : ui.bg);
        setContentView(windowRoot);
        applyInsets();
        windowRoot.requestApplyInsets();
        if (showingSplash) {
            splash();
            return;
        }
        windowRoot.addView(layout, new FrameLayout.LayoutParams(-1, -1, Gravity.CENTER_HORIZONTAL));
        String current = pages.get(pages.size() - 1);
        switch (current) {
            case HOME -> home();
            case SEARCH -> search();
            case SETTINGS -> settings();
            case RECENT -> savedList("最近浏览", "recents");
            case PINNED -> savedList("已置顶", "pins");
            case CLOCK -> clocks();
            case REORDER -> reorder();
            default -> demo(catalog.find(current), retained);
        }
    }

    private void applyInsets() {
        if (Build.VERSION.SDK_INT >= 30) {
            int appearance = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                    | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
            windowRoot.setOnApplyWindowInsetsListener((view, insets) -> {
                WindowInsetsController controller = view.getWindowInsetsController();
                if (controller != null) controller.setSystemBarsAppearance(ui.dark ? 0 : appearance, appearance);
                Insets safe = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout() | WindowInsets.Type.ime());
                view.setPadding(safe.left, safe.top, safe.right, safe.bottom);
                return insets;
            });
        } else {
            getWindow().setStatusBarColor(ui.bg);
            getWindow().setNavigationBarColor(ui.bg);
            int light = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            getWindow().getDecorView().setSystemUiVisibility(ui.dark ? 0 : light);
        }
    }

    private void splash() {
        ImageView art = new ImageView(this);
        art.setContentDescription(t("本地图片"));
        art.setImageResource(R.drawable.jobs_splash);
        art.setScaleType(ImageView.ScaleType.CENTER_CROP);
        windowRoot.addView(art, new FrameLayout.LayoutParams(-1, -1));
        Button skip = ui.button(t("跳过"), false, this::finishSplash);
        FrameLayout.LayoutParams position = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.END);
        position.setMargins(ui.dp(12), ui.dp(12), ui.dp(12), 0);
        windowRoot.addView(skip, position);
        handler.postDelayed(this::finishSplash, 1200);
    }

    private void finishSplash() {
        if (!showingSplash || isFinishing()) return;
        showingSplash = false;
        render();
    }

    private void toolbar(String title, boolean home, boolean hasFunctionMenu) {
        LinearLayout bar = ui.row();
        bar.setPadding(ui.dp(6), 0, ui.dp(6), 0);
        bar.setBackgroundColor(ui.surface);
        bar.setMinimumHeight(ui.dp(home ? 50 : 48));
        ImageButton lead = navigationButton(home ? R.drawable.jobs_nav_drawer : R.drawable.jobs_nav_back,
                t(home ? "侧滑菜单" : "返回"), home ? ui.text : ui.accent);
        lead.setOnClickListener(view -> {
            if (home) showDrawer();
            else onBackPressed();
        });
        bar.addView(lead, new LinearLayout.LayoutParams(ui.dp(44), ui.dp(44)));
        LinearLayout titles = ui.column();
        titles.setGravity(Gravity.CENTER);
        LinearLayout titleRow = ui.row();
        titleRow.setGravity(Gravity.CENTER);
        if (home) {
            ImageView icon = new ImageView(this);
            icon.setImageResource(R.drawable.jobs_logo);
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            icon.setBackground(ui.shape(ui.surface, 0, 5));
            icon.setClipToOutline(true);
            icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams iconSize = new LinearLayout.LayoutParams(ui.dp(22), ui.dp(22));
            iconSize.setMarginEnd(ui.dp(5));
            titleRow.addView(icon, iconSize);
        }
        TextView label = ui.text(title, 17, ui.text);
        label.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
        label.setIncludeFontPadding(false);
        label.setGravity(Gravity.CENTER);
        label.setMaxLines(home ? 1 : 2);
        label.setEllipsize(TextUtils.TruncateAt.END);
        titleRow.addView(label, new LinearLayout.LayoutParams(-2, -2));
        titles.addView(titleRow, new LinearLayout.LayoutParams(-1, -2));
        if (home) {
            TextView subtitle = ui.text("JobsAndroidJavaBaseConfigDemo", 10, ui.muted);
            subtitle.setGravity(Gravity.CENTER);
            subtitle.setIncludeFontPadding(false);
            subtitle.setSingleLine();
            subtitle.setEllipsize(TextUtils.TruncateAt.MIDDLE);
            LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(-1, -2);
            size.topMargin = ui.dp(1);
            titles.addView(subtitle, size);
        }
        bar.addView(titles, new LinearLayout.LayoutParams(0, -2, 1));
        if (hasFunctionMenu) {
            ImageButton more = navigationButton(R.drawable.jobs_nav_more, t("功能菜单"), ui.text);
            more.setOnClickListener(this::functionMenu);
            bar.addView(more, new LinearLayout.LayoutParams(ui.dp(44), ui.dp(44)));
        } else {
            bar.addView(new View(this), new LinearLayout.LayoutParams(ui.dp(44), 1));
        }
        layout.addView(bar, new LinearLayout.LayoutParams(-1, -2));
    }

    private ImageButton navigationButton(int icon, String description, int color) {
        ImageButton button = new ImageButton(this);
        int shade = ui.pressed;
        button.setBackground(new android.graphics.drawable.RippleDrawable(
                android.content.res.ColorStateList.valueOf(shade), ui.shape(0x00000000, ui.border, 22), ui.shape(0xffffffff, 0, 22)));
        button.setScaleType(ImageView.ScaleType.CENTER);
        button.setImageResource(icon);
        button.setColorFilter(color);
        button.setContentDescription(description);
        return button;
    }

    private void functionMenu(View anchor) {
        boolean expanded = anyGroupsExpanded();
        String[] labels = {t("搜索 Demo"), t(expanded ? "全部收缩" : "全部展开"), t("设置")};
        int[] icons = {R.drawable.jobs_nav_search,
                expanded ? R.drawable.jobs_nav_up : R.drawable.jobs_nav_down, R.drawable.jobs_nav_setting};
        dropdown(anchor, labels, -1, icons, choice -> {
            switch (choice) {
                case 0 -> go(SEARCH);
                case 1 -> toggleAllGroups();
                case 2 -> go(SETTINGS);
            }
        });
    }

    private LinearLayout body() {
        scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        LinearLayout body = ui.column();
        boolean catalogPage = homeRendered || pages.get(pages.size() - 1).equals(SEARCH);
        ui.pad(body, catalogPage ? 26 : 14, 8);
        body.setFocusableInTouchMode(true);
        scroll.addView(body, new ScrollView.LayoutParams(-1, -2));
        if (homeRendered && preferences.showClock()) {
            FrameLayout directory = new FrameLayout(this);
            directory.addView(scroll, new FrameLayout.LayoutParams(-1, -1));
            CatalogFloatingClock clock = new CatalogFloatingClock(directory, clockPosition, t("当前时间"),
                    Locale.forLanguageTag(locale), ui, () -> go(CLOCK), () -> {
                        preferences.showClock(false);
                        ui.pad(body, 26, 8);
                    });
            // 只给首组留位，滚动时列表仍可从浮钟下方经过。
            clock.addOnLayoutChangeListener((view, l, t, r, b, oldL, oldT, oldR, oldB) ->
                    body.setPadding(body.getPaddingLeft(), b - t + ui.dp(8), body.getPaddingRight(), body.getPaddingBottom()));
            layout.addView(directory, new LinearLayout.LayoutParams(-1, 0, 1));
        } else layout.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        return body;
    }

    private void home() {
        homeRendered = true;
        toolbar(t("功能实验室"), true, true);
        LinearLayout body = body();
        List<Catalog.Entry> groups = orderedGroups();
        List<String> pins = preferences.list("pins");
        List<Catalog.Entry> pinned = new ArrayList<>();
        for (String id : pins) {
            Catalog.Entry entry = catalog.find(id);
            if (entry != null) pinned.add(entry);
        }
        int number = 0;
        if (!pinned.isEmpty()) groupCard(body, t("已置顶"), ++number, pinned, true, "", null, true);
        for (Catalog.Entry group : groups) {
            List<Catalog.Entry> items = new ArrayList<>();
            for (Catalog.Entry entry : group.children) if (!pins.contains(entry.id)) items.add(entry);
            if (items.isEmpty()) continue;
            groupCard(body, catalog.title(group, locale), ++number, items, expanded.contains(group.id), "", () -> {
                stashHomeScroll();
                if (!expanded.add(group.id)) expanded.remove(group.id);
                render();
            }, false);
        }
        if (homeScroll > 0) {
            ScrollView home = scroll;
            home.post(() -> home.scrollTo(0, homeScroll));
        }
    }

    private boolean anyGroupsExpanded() {
        return !expanded.isEmpty();
    }

    private void toggleAllGroups() {
        stashHomeScroll();
        if (anyGroupsExpanded()) expanded.clear();
        else for (Catalog.Entry group : catalog.groups) expanded.add(group.id);
        render();
    }

    private void groupCard(LinearLayout body, String title, int number, List<Catalog.Entry> entries,
                           boolean open, String keyword, Runnable toggle, boolean pinned) {
        LinearLayout card = ui.column();
        card.setBackground(ui.shape(ui.groupBackground, 0, 14));
        card.setClipToOutline(true);
        LinearLayout header = ui.row();
        header.setMinimumHeight(ui.dp(64));
        ui.pad(header, 16, 10);
        LinearLayout copy = ui.column();
        LinearLayout main = ui.row();
        TextView badge = ui.text(Integer.toString(number), 13, ui.accent);
        badge.setGravity(Gravity.CENTER);
        badge.setBackground(ui.shape(android.graphics.Color.TRANSPARENT, ui.accent, 22));
        main.addView(badge, new LinearLayout.LayoutParams(ui.dp(22), ui.dp(22)));
        CharSequence heading = TextUtils.concat(highlight(title, keyword), "   (" + entries.size() + ")");
        TextView name = ui.text(heading, 17, ui.text);
        name.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
        LinearLayout.LayoutParams nameSize = new LinearLayout.LayoutParams(0, -2, 1);
        nameSize.setMarginStart(ui.dp(8));
        main.addView(name, nameSize);
        copy.addView(main, new LinearLayout.LayoutParams(-1, -2));
        String count = t("示例数：%d").replace("%d", Integer.toString(entries.size()));
        TextView state = ui.text(count + " · " + t(pinned ? "已置顶" : open ? "已展开" : "点击展开"), 13, ui.muted);
        state.setPadding(ui.dp(30), ui.dp(4), 0, 0);
        copy.addView(state);
        header.addView(copy, new LinearLayout.LayoutParams(0, -2, 1));
        TextView arrow = ui.text(open ? "⌄" : "›", 22, ui.muted);
        arrow.setPadding(ui.dp(12), 0, 0, 0);
        header.addView(arrow);
        if (toggle != null) {
            header.setOnClickListener(v -> toggle.run());
            header.setFocusable(true);
        }
        card.addView(header);
        if (open) {
            String section = "";
            for (Catalog.Entry entry : entries) {
                if (!entry.section.isEmpty() && !section.equals(entry.section)) {
                    section = entry.section;
                    TextView label = ui.text(t(section), 13, ui.muted);
                    ui.pad(label, 18, 5);
                    card.addView(label);
                }
                if (card.getChildCount() > 1 && entry.section.isEmpty()) {
                    View divider = new View(this);
                    divider.setBackgroundColor(ui.border);
                    LinearLayout.LayoutParams line = new LinearLayout.LayoutParams(-1, ui.dp(1));
                    line.setMarginStart(ui.dp(50));
                    line.setMarginEnd(ui.dp(8));
                    card.addView(divider, line);
                }
                card.addView(catalogRow(entry, keyword, true));
            }
            card.setPadding(0, 0, 0, ui.dp(6));
        }
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.bottomMargin = ui.dp(12);
        body.addView(card, params);
    }

    private CharSequence highlight(String label, String keyword) {
        android.text.SpannableString value = new android.text.SpannableString(label);
        for (String token : java.text.Normalizer.normalize(keyword, java.text.Normalizer.Form.NFKC).trim().split("\\s+")) {
            if (token.isEmpty()) continue;
            for (int index = 0; index <= label.length() - token.length();) {
                if (!label.regionMatches(true, index, token, 0, token.length())) {
                    index++;
                    continue;
                }
                int end = index + token.length();
                value.setSpan(new android.text.style.BackgroundColorSpan(ui.matchBackground), index, end, 0);
                value.setSpan(new android.text.style.ForegroundColorSpan(ui.matchText), index, end, 0);
                index = end;
            }
        }
        return value;
    }

    private void search() {
        LinearLayout controls = ui.row();
        controls.setBackgroundColor(ui.surface);
        ui.pad(controls, 16, 5);
        EditText input = ui.field(t("输入关键词搜索 Demo"), query);
        input.setSingleLine(true);
        input.setSelectAllOnFocus(false);
        android.graphics.drawable.Drawable magnifier = getDrawable(R.drawable.jobs_nav_search);
        if (magnifier != null) {
            magnifier.setTint(ui.muted);
            input.setCompoundDrawablesRelativeWithIntrinsicBounds(magnifier, null, null, null);
            input.setCompoundDrawablePadding(ui.dp(8));
        }
        input.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        controls.addView(input, new LinearLayout.LayoutParams(0, -2, 1));
        TextView cancel = ui.text(t("取消"), 15, ui.accent);
        cancel.setGravity(Gravity.CENTER);
        cancel.setMinHeight(ui.dp(48));
        cancel.setPadding(ui.dp(12), 0, 0, 0);
        cancel.setOnClickListener(view -> {
            hideKeyboard();
            navigateBack();
        });
        controls.addView(cancel);
        layout.addView(controls, new LinearLayout.LayoutParams(-1, -2));
        LinearLayout results = body();
        Runnable refresh = () -> {
            results.removeAllViews();
            if (query.trim().isEmpty()) {
                List<String> history = preferences.list("queries");
                if (history.isEmpty()) {
                    LinearLayout empty = ui.column();
                    empty.setGravity(Gravity.CENTER);
                    empty.setPadding(0, ui.dp(24), 0, ui.dp(16));
                    CatalogIcon icon = new CatalogIcon(this, "magnifyingglass", ui.muted);
                    empty.addView(icon, new LinearLayout.LayoutParams(ui.dp(30), ui.dp(30)));
                    TextView title = ui.heading(t("暂无搜索历史"), 18);
                    title.setGravity(Gravity.CENTER);
                    empty.addView(title, new LinearLayout.LayoutParams(-1, -2));
                    TextView hint = ui.text(t("输入关键词，查找 Demo。"), 15, ui.accent);
                    hint.setGravity(Gravity.CENTER);
                    empty.addView(hint, new LinearLayout.LayoutParams(-1, -2));
                    empty.setOnClickListener(view -> {
                        input.requestFocus();
                        getSystemService(InputMethodManager.class).showSoftInput(input, InputMethodManager.SHOW_IMPLICIT);
                    });
                    results.addView(empty);
                    return;
                }
                LinearLayout historyHeader = ui.row();
                historyHeader.addView(ui.heading(t("搜索历史"), 15), new LinearLayout.LayoutParams(0, -2, 1));
                TextView clear = ui.text(t("清空"), 15, ui.danger);
                clear.setMinHeight(ui.dp(48));
                clear.setGravity(Gravity.CENTER);
                clear.setOnClickListener(view -> ui.dialog().setTitle(t("确认清空搜索历史？"))
                        .setNegativeButton(t("清空"), (dialog, which) -> {
                            preferences.list("queries", new ArrayList<>());
                            render();
                        })
                        .setPositiveButton(t("取消"), null).show());
                historyHeader.addView(clear);
                results.addView(historyHeader);
                for (String old : history) {
                    LinearLayout row = ui.row();
                    row.addView(item(old, "", "", () -> input.setText(old)), new LinearLayout.LayoutParams(0, -2, 1));
                    android.widget.ImageButton delete = new android.widget.ImageButton(this);
                    delete.setImageResource(android.R.drawable.ic_menu_delete);
                    delete.setColorFilter(ui.danger);
                    delete.setBackgroundColor(android.graphics.Color.TRANSPARENT);
                    delete.setContentDescription(t("删除") + " " + old);
                    delete.setOnClickListener(view -> {
                        List<String> retained = new ArrayList<>(preferences.list("queries"));
                        retained.remove(old);
                        preferences.list("queries", retained);
                        render();
                    });
                    row.addView(delete, new LinearLayout.LayoutParams(ui.dp(48), ui.dp(48)));
                    addSpaced(results, null, row);
                }
                return;
            }
            List<Catalog.Entry> groups = orderedGroups();
            Set<Catalog.Entry> matches = new HashSet<>(catalog.search(query, locale));
            Set<String> pins = new HashSet<>(preferences.list("pins"));
            List<Catalog.Entry> pinned = new ArrayList<>();
            for (String id : preferences.list("pins")) {
                Catalog.Entry entry = catalog.find(id);
                if (matches.contains(entry)) pinned.add(entry);
            }
            int number = 0;
            if (!pins.isEmpty()) {
                number++;
                if (!pinned.isEmpty()) groupCard(results, t("已置顶"), number, pinned, true, query, null, true);
            }
            for (Catalog.Entry group : groups) {
                if (group.children.stream().allMatch(entry -> pins.contains(entry.id))) continue;
                number++;
                List<Catalog.Entry> found = new ArrayList<>();
                collectMatches(group.children, matches, pins, found);
                if (!found.isEmpty()) groupCard(results, catalog.title(group, locale), number, found, true, query, null, false);
            }
            if (results.getChildCount() == 0) heading(results, t("没有搜索结果"));
        };
        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence text, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence text, int start, int before, int count) {
                query = text.toString();
                refresh.run();
            }
            @Override public void afterTextChanged(Editable value) { }
        });
        input.setOnEditorActionListener((view, action, event) -> {
            if (action != EditorInfo.IME_ACTION_SEARCH) return false;
            preferences.remember("queries", query.trim(), 20);
            hideKeyboard();
            return true;
        });
        refresh.run();
        if (focusSearch) {
            focusSearch = false;
            input.requestFocus();
            input.post(() -> {
                if (input.isAttachedToWindow()) {
                    getSystemService(InputMethodManager.class).showSoftInput(input, InputMethodManager.SHOW_IMPLICIT);
                }
            });
        }
    }

    private void collectMatches(List<Catalog.Entry> entries, Set<Catalog.Entry> matches,
                                Set<String> pins, List<Catalog.Entry> result) {
        for (Catalog.Entry entry : entries) {
            if (matches.contains(entry) && !pins.contains(entry.id)) result.add(entry);
            else collectMatches(entry.children, matches, pins, result);
        }
    }

    private void savedList(String title, String key) {
        toolbar(t(title), false, false);
        LinearLayout body = body();
        if ("recents".equals(key) && !preferences.list(key).isEmpty()) {
            addSpaced(body, null, ui.button(t("清空"), false, () ->
                    ui.dialog().setMessage(t("清空") + " " + t(title) + "?")
                            .setNegativeButton(t("取消"), null)
                            .setPositiveButton(t("清空"), (dialog, which) -> {
                                preferences.list(key, new ArrayList<>());
                                render();
                            }).show()));
        }
        renderSaved(body, key);
    }

    private void renderSaved(LinearLayout body, String key) {
        int count = 0;
        for (String id : preferences.list(key)) {
            Catalog.Entry entry = catalog.find(id);
            if (entry == null) continue;
            entryRow(body, entry);
            count += 1;
        }
        if (count == 0) heading(body, t("暂无记录"));
    }

    private void demo(Catalog.Entry entry, DemoPanel.ThemeState retained) {
        if (entry == null) {
            toolbar(t("功能实验室"), false, false);
            heading(body(), t("暂无数据"));
            return;
        }
        toolbar(entry.navigationTitle.isEmpty() ? catalog.title(entry, locale) : t(entry.navigationTitle), false, false);
        LinearLayout stage = ui.column();
        if (DemoRegistry.isStandalone(entry.id)) {
            layout.addView(stage, new LinearLayout.LayoutParams(-1, 0, 1));
        } else {
            LinearLayout body = body();
            if (!entry.children.isEmpty()) {
                for (Catalog.Entry child : entry.children) entryRow(body, child);
                return;
            }
            addSpaced(body, null, stage);
        }
        DemoPanel panel = new DemoPanel(this, stage, ui, locale, catalog::label, this::open, this::launchDemoActivity, retained);
        currentDemo = panel;
        cleanup = panel::close;
        if (!DemoRegistry.render(panel, entry.id)) {
            panel.add(panel.caption(t("此 Demo 待移植")));
            if (!entry.source.isEmpty()) {
                panel.action("源文件路径", () -> ui.dialog().setTitle(t("源文件路径"))
                        .setMessage(entry.source)
                        .setPositiveButton(t("关闭"), null).show());
            }
        }
    }

    private void settings() {
        toolbar(t("设置"), false, false);
        LinearLayout body = body();
        LinearLayout general = settingsCard(body);
        settingsRow(general, t(preferences.splash() ? "下次开屏：开" : "下次开屏：关"), "", () -> {
            preferences.splash(!preferences.splash());
            refreshSettings();
        });
        settingsRow(general, t(preferences.returnToTop() ? "返回：回顶部并刷新" : "返回：保持原样"), "", () -> {
            preferences.returnToTop(!preferences.returnToTop());
            refreshSettings();
        });
        String[] themes = {"主题切换：跟随系统", "主题切换：白天", "主题切换：黑夜"};
        settingsRow(general, t(themes[preferences.theme()]), "", () -> {
            preferences.theme((preferences.theme() + 1) % 3);
            refreshSettings();
        });
        settingsRow(general, t("返回首页时收缩分组"), preferences.collapseOnReturn() ? "✓" : "", () -> {
            preferences.collapseOnReturn(!preferences.collapseOnReturn());
            refreshSettings();
        });

        settingsRow(general, t(preferences.showClock() ? "悬浮时间：开" : "悬浮时间：关"), "", () -> {
            preferences.showClock(!preferences.showClock());
            refreshSettings();
        });
        LinearLayout language = settingsCard(body);
        String[] labels = languages();
        settingsRow(language, t("应用语言：%@").replace("%@", labels[preferences.language()]),
                t(settingsLanguagesExpanded ? "收起" : "展开"), () -> {
                    settingsLanguagesExpanded = !settingsLanguagesExpanded;
                    refreshSettings();
                });
        if (settingsLanguagesExpanded) {
            for (int index = 0; index < labels.length; index++) {
                int choice = index;
                settingsRow(language, labels[index], index == preferences.language() ? "✓" : "", () -> {
                    preferences.language(choice);
                    refreshSettings();
                });
            }
        }
        LinearLayout catalogSettings = settingsCard(body);
        settingsRow(catalogSettings, t("功能菜单"), "›", () -> go(REORDER));
        settingsRow(catalogSettings, t("已置顶"), "›", () -> go(PINNED));
        settingsRow(catalogSettings, t("世界时钟"), "›", () -> go(CLOCK));
    }

    private void refreshSettings() {
        int offset = scroll == null ? 0 : scroll.getScrollY();
        render();
        ScrollView refreshed = scroll;
        if (refreshed != null) refreshed.post(() -> refreshed.scrollTo(0, offset));
    }

    private LinearLayout settingsCard(LinearLayout body) {
        LinearLayout card = ui.column();
        card.setBackground(ui.shape(ui.surface, 0, 12));
        card.setClipToOutline(true);
        LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(-1, -2);
        size.topMargin = ui.dp(6);
        size.bottomMargin = ui.dp(12);
        body.addView(card, size);
        return card;
    }

    private void settingsRow(LinearLayout card, String title, String detail, Runnable action) {
        if (card.getChildCount() > 0) {
            View line = new View(this);
            line.setBackgroundColor(ui.border);
            LinearLayout.LayoutParams inset = new LinearLayout.LayoutParams(-1, 1);
            inset.setMarginStart(ui.dp(16));
            card.addView(line, inset);
        }
        LinearLayout row = ui.row();
        row.setMinimumHeight(ui.dp(52));
        row.setBackground(ui.ripple(ui.surface, 0, 0));
        ui.pad(row, 16, 9);
        row.addView(ui.text(title, 15, ui.text), new LinearLayout.LayoutParams(0, -2, 1));
        if (!detail.isEmpty()) {
            LinearLayout.LayoutParams trailing = new LinearLayout.LayoutParams(-2, -2);
            trailing.setMarginStart(ui.dp(10));
            row.addView(ui.text(detail, 13, ui.accent), trailing);
        }
        row.setContentDescription(detail.isEmpty() ? title : title + ", " + detail);
        row.setFocusable(true);
        row.setOnClickListener(view -> action.run());
        card.addView(row);
    }

    private String[] languages() {
        String[] labels = Arrays.copyOf(Preferences.LANGUAGE_LABELS, Preferences.LANGUAGE_LABELS.length);
        labels[0] += " " + t("跟随系统");
        return labels;
    }

    private void dropdown(View anchor, String[] labels, int selected, int[] icons, java.util.function.IntConsumer choose) {
        if (navigationMenu != null) navigationMenu.dismiss();
        ListPopupWindow menu = new ListPopupWindow(this);
        navigationMenu = menu;
        menu.setAnchorView(anchor);
        menu.setDropDownGravity(Gravity.END);
        float labelWidth = 0;
        TextView measure = ui.text("", 16, ui.text);
        for (String title : labels) labelWidth = Math.max(labelWidth, measure.getPaint().measureText(title));
        menu.setWidth(Math.min((int) Math.ceil(labelWidth) + ui.dp(58), windowRoot.getWidth() - ui.dp(16)));
        menu.setBackgroundDrawable(ui.shape(ui.surface, ui.border, 12));
        menu.setInputMethodMode(ListPopupWindow.INPUT_METHOD_NOT_NEEDED);
        menu.setModal(true);
        menu.setOnDismissListener(() -> navigationMenu = null);
        menu.setAdapter(new android.widget.BaseAdapter() {
            @Override public int getCount() { return labels.length; }
            @Override public Object getItem(int index) { return labels[index]; }
            @Override public long getItemId(int index) { return index; }
            @Override public View getView(int index, View reusable, android.view.ViewGroup group) {
                LinearLayout row = ui.row();
                ui.pad(row, 12, 5);
                row.setMinimumHeight(ui.dp(44));
                if (icons != null) {
                    ImageView icon = new ImageView(MainActivity.this);
                    icon.setImageResource(icons[index]);
                    icon.setColorFilter(ui.text);
                    icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
                    LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(ui.dp(18), ui.dp(18));
                    size.setMarginEnd(ui.dp(10));
                    row.addView(icon, size);
                }
                TextView item = ui.text((selected == index ? "✓  " : "") + labels[index], 16,
                        selected == index ? ui.accent : ui.text);
                row.addView(item, new LinearLayout.LayoutParams(-1, -2));
                return row;
            }
        });
        menu.setOnItemClickListener((parent, view, index, id) -> {
            menu.dismiss();
            choose.accept(index);
        });
        menu.show();
        if (selected >= 0) menu.setSelection(selected);
    }

    private int drawerWidth(int available) {
        return Math.min(available / 2, ui.dp(360));
    }

    private void showDrawer() {
        if (drawer != null) return;
        LinearLayout menu = ui.column();
        ScrollView panel = new ScrollView(this);
        panel.setFillViewport(true);
        panel.addView(menu);
        // During a theme rebuild the new window root has not been laid out yet.
        drawer = new FrameLayout(this) {
            @Override protected void onMeasure(int widthSpec, int heightSpec) {
                panel.getLayoutParams().width = drawerWidth(MeasureSpec.getSize(widthSpec));
                super.onMeasure(widthSpec, heightSpec);
            }
        };
        drawer.setBackgroundColor(0x55000000);
        drawer.setContentDescription(t("关闭侧滑菜单"));
        drawer.setOnClickListener(view -> onBackPressed());
        menu.setBackgroundColor(ui.surface);
        menu.setClickable(true);
        LinearLayout header = ui.column();
        header.setGravity(Gravity.CENTER_HORIZONTAL);
        header.setPadding(ui.dp(8), ui.dp(16), ui.dp(8), 0);
        ImageView logo = new ImageView(this);
        logo.setImageResource(R.drawable.jobs_logo);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        logo.setBackground(ui.shape(ui.surface, 0, 12));
        logo.setClipToOutline(true);
        logo.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        header.addView(logo, new LinearLayout.LayoutParams(ui.dp(52), ui.dp(52)));
        try {
            long installTime = getPackageManager().getPackageInfo(getPackageName(), 0).firstInstallTime;
            String date = new java.text.SimpleDateFormat("yyyy.MM.dd HH:mm:ss", Locale.ROOT)
                    .format(new java.util.Date(installTime));
            TextView installed = ui.text(date, 12, ui.muted);
            installed.setTypeface(android.graphics.Typeface.MONOSPACE);
            installed.setGravity(Gravity.CENTER);
            installed.setSingleLine();
            installed.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams dateSize = new LinearLayout.LayoutParams(-1, -2);
            dateSize.topMargin = ui.dp(8);
            header.addView(installed, dateSize);
        } catch (android.content.pm.PackageManager.NameNotFoundException ignored) {
            // The installation timestamp can be omitted if package metadata is unavailable.
        }
        menu.addView(header, new LinearLayout.LayoutParams(-1, ui.dp(110)));
        drawerRow(menu, t("最近浏览"), R.drawable.jobs_nav_recent, () -> go(RECENT));
        drawerRow(menu, t("设置"), R.drawable.jobs_nav_setting, () -> go(SETTINGS));
        int width = drawerWidth(windowRoot.getWidth() - windowRoot.getPaddingLeft() - windowRoot.getPaddingRight());
        drawer.addView(panel, new FrameLayout.LayoutParams(0, -1, Gravity.START));
        windowRoot.addView(drawer, new FrameLayout.LayoutParams(-1, -1));
        if (width > 0) {
            panel.setTranslationX(-width);
            panel.animate().translationX(0).setDuration(210).start();
        }
    }

    private void drawerRow(LinearLayout menu, String title, int iconResource, Runnable action) {
        LinearLayout row = ui.row();
        row.setMinimumHeight(ui.dp(64));
        row.setPadding(ui.dp(16), ui.dp(5), ui.dp(12), ui.dp(5));
        row.setBackground(ui.ripple(ui.surface, 0, 0));
        ImageView icon = new ImageView(this);
        icon.setImageResource(iconResource);
        icon.setColorFilter(ui.accent);
        icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(ui.dp(22), ui.dp(22));
        size.setMarginEnd(ui.dp(10));
        row.addView(icon, size);
        row.addView(ui.text(title, 15, ui.text), new LinearLayout.LayoutParams(0, -2, 1));
        row.addView(ui.text("›", 21, ui.muted));
        row.setContentDescription(title);
        row.setFocusable(true);
        row.setOnClickListener(view -> action.run());
        menu.addView(row, new LinearLayout.LayoutParams(-1, -2));
    }

    private void clocks() {
        toolbar(t("世界时钟"), false, false);
        LinearLayout body = body();
        List<String> zones = java.util.stream.Stream.of(ZoneId.systemDefault().getId(), "Asia/Shanghai",
                "Asia/Tokyo", "Europe/Paris", "America/New_York").distinct().collect(java.util.stream.Collectors.toList());
        var names = android.icu.text.TimeZoneNames.getInstance(Locale.forLanguageTag(locale));
        List<String> cities = new ArrayList<>();
        List<TextView> rows = new ArrayList<>();
        for (String zone : zones) {
            String name = names.getExemplarLocationName(zone);
            String city = name == null ? zone : name;
            cities.add(city);
            TextView label = item(city, "", "", null);
            rows.add(label);
            addSpaced(body, null, label);
        }
        DateTimeFormatter format = DateTimeFormatter.ofPattern("HH:mm:ss", Locale.forLanguageTag(locale));
        Runnable tick = new Runnable() {
            @Override public void run() {
                for (int i = 0; i < zones.size(); i++) {
                    String time = LocalDateTime.now(ZoneId.of(zones.get(i))).format(format);
                    rows.get(i).setText(getString(R.string.world_clock_entry, cities.get(i), time));
                }
                handler.postDelayed(this, 1000);
            }
        };
        tick.run();
        cleanup = () -> handler.removeCallbacks(tick);
    }

    private List<Catalog.Entry> orderedGroups() {
        List<Catalog.Entry> result = new ArrayList<>();
        for (String id : preferences.list("group-order")) {
            Catalog.Entry group = catalog.find(id);
            if (group != null && catalog.groups.contains(group) && !result.contains(group)) result.add(group);
        }
        for (Catalog.Entry group : catalog.groups) if (!result.contains(group)) result.add(group);
        return result;
    }

    private void reorder() {
        toolbar(t("功能菜单"), false, false);
        LinearLayout body = body();
        List<Catalog.Entry> groups = orderedGroups();
        for (int index = 0; index < groups.size(); index += 1) {
            int current = index;
            Catalog.Entry group = groups.get(index);
            heading(body, catalog.title(group, locale));
            pair(body, t("上移"), () -> move(groups, current, -1), t("下移"), () -> move(groups, current, 1));
        }
    }

    private void move(List<Catalog.Entry> groups, int index, int offset) {
        int next = index + offset;
        if (next < 0 || next >= groups.size()) return;
        java.util.Collections.swap(groups, index, next);
        List<String> ids = new ArrayList<>();
        for (Catalog.Entry entry : groups) ids.add(entry.id);
        preferences.list("group-order", ids);
        int position = scroll.getScrollY();
        render();
        ScrollView list = scroll;
        list.post(() -> list.scrollTo(0, position));
    }

    private void heading(LinearLayout parent, String title) {
        TextView heading = ui.heading(title, 15);
        ui.pad(heading, 3, 5);
        addSpaced(parent, null, heading);
    }

    private void entryRow(LinearLayout parent, Catalog.Entry entry) {
        parent.addView(catalogRow(entry, "", false));
    }

    private LinearLayout catalogRow(Catalog.Entry entry, String keyword, boolean inGroup) {
        LinearLayout row = ui.row();
        row.setMinimumHeight(ui.dp(56));
        ui.pad(row, inGroup ? 16 : 12, 8);
        row.setBackground(ui.ripple(inGroup ? (ui.groupBackground) : ui.surface, 0, 0));
        CatalogIcon icon = new CatalogIcon(this, entry.icon, ui.accent);
        row.addView(icon, new LinearLayout.LayoutParams(ui.dp(22), ui.dp(22)));
        LinearLayout copy = ui.column();
        copy.setPadding(ui.dp(12), 0, ui.dp(10), 0);
        TextView name = ui.text(highlight(catalog.title(entry, locale), keyword), 17, ui.text);
        name.setMaxLines(1);
        name.setEllipsize(TextUtils.TruncateAt.END);
        copy.addView(name);
        if (!entry.subtitle.isEmpty() && !entry.subtitle.equals(entry.swiftType) && !entry.subtitle.equals(entry.id)) {
            copy.addView(ui.text(highlight(t(entry.subtitle), keyword), 13, ui.muted));
        }
        row.addView(copy, new LinearLayout.LayoutParams(0, -2, 1));
        row.addView(ui.text("›", 22, ui.muted));
        row.setFocusable(true);
        row.setOnClickListener(view -> open(entry.id));
        if (inGroup) row.setOnLongClickListener(view -> {
            boolean pinned = preferences.list("pins").contains(entry.id);
            ui.dialog().setItems(new String[]{t(pinned ? "取消置顶" : "置顶")}, (dialog, which) -> {
                List<String> current = preferences.list("pins");
                if (current.remove(entry.id)) {
                    for (Catalog.Entry group : catalog.groups) {
                        if (group.children.contains(entry)) expanded.add(group.id);
                    }
                } else current.add(0, entry.id);
                preferences.list("pins", current);
                stashHomeScroll();
                if (!pinned && homeRendered) homeScroll = 0;
                render();
            }).show();
            return true;
        });
        return row;
    }

    private TextView item(String title, String subtitle, String tail, Runnable action) {
        android.text.SpannableStringBuilder text = new android.text.SpannableStringBuilder(title);
        if (!tail.isEmpty()) text.append("   ").append(tail);
        if (!subtitle.isEmpty()) {
            int start = text.length();
            text.append('\n').append(subtitle);
            text.setSpan(new android.text.style.ForegroundColorSpan(ui.muted), start + 1, text.length(), 0);
            text.setSpan(new android.text.style.RelativeSizeSpan(.80f), start + 1, text.length(), 0);
        }
        TextView view = ui.text(text, 16, ui.text);
        view.setMinHeight(ui.dp(51));
        view.setGravity(Gravity.CENTER_VERTICAL);
        view.setBackground(action == null ? ui.shape(ui.surface, ui.border, 10) : ui.ripple(ui.surface, ui.border, 10));
        ui.pad(view, 13, 8);
        if (action != null) {
            view.setOnClickListener(v -> action.run());
            view.setFocusable(true);
        }
        return view;
    }

    private void pair(LinearLayout parent, String left, Runnable first, String right, Runnable second) {
        LinearLayout row = ui.row();
        row.addView(ui.button(left, false, first), new LinearLayout.LayoutParams(0, -2, 1));
        LinearLayout.LayoutParams rightPosition = new LinearLayout.LayoutParams(0, -2, 1);
        rightPosition.leftMargin = ui.dp(8);
        row.addView(ui.button(right, false, second), rightPosition);
        addSpaced(parent, null, row);
    }

    private void addSpaced(LinearLayout parent, View before, View child) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = ui.dp(8);
        if (before == null) parent.addView(child, params);
        else parent.addView(child, parent.indexOfChild(before), params);
    }
}
