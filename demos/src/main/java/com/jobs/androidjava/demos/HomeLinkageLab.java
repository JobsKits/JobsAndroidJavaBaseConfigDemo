package com.jobs.androidjava.demos;

import android.graphics.Typeface;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;

final class HomeLinkageLab {
    private static final String CASHBACK = "HomeLinkageDemoListVC.cashback";
    private static final String LINKAGE = "HomeLinkageDemoListVC.linkageMenu";
    private static final String CASHBACK_ALIAS = "CashbackRootVC";
    static final String[] IDS = {CASHBACK, LINKAGE, CASHBACK_ALIAS};
    private static final String[] TABS = {"活动", "任务", "VIP", "利息宝", "返水"};
    private static final String[] MENU = {"日常", "新人", "电子", "体育", "棋牌", "真人", "捕鱼", "钱包教程"};
    private static final String[] MODES = {"菜单固定", "内容固定", "比例"};

    private final DemoPanel panel;
    private final int accent;
    private final int selection;
    private final int cardColor;
    private final int supporting;

    private HomeLinkageLab(DemoPanel panel) {
        this.panel = panel;
        accent = panel.ui.dark ? 0xffffc58e : 0xff853c00;
        selection = panel.ui.dark ? 0xff482d1b : 0xfffff1df;
        cardColor = panel.ui.dark ? 0xff302639 : 0xfff4ecfa;
        supporting = panel.ui.dark ? 0xffd0c4d8 : 0xff594b65;
    }

    static boolean supports(String id) {
        return CASHBACK.equals(id) || LINKAGE.equals(id) || CASHBACK_ALIAS.equals(id);
    }

    static void render(DemoPanel panel, String id) {
        HomeLinkageLab screen = new HomeLinkageLab(panel);
        panel.root.setBackgroundColor(panel.ui.surface);
        if (LINKAGE.equals(id)) screen.linkage();
        else screen.cashback();
    }

    private int dp(int value) {
        return panel.ui.dp(value);
    }

    private String t(String value) {
        return panel.t(value);
    }

    private void cashback() {
        LinearLayout root = panel.root;
        root.setPadding(0, dp(10), 0, 0);
        LinearLayout tabs = panel.ui.row();
        root.addView(tabs, new LinearLayout.LayoutParams(-1, -2));
        List<TextView> titles = new ArrayList<>();
        List<View> indicators = new ArrayList<>();
        LinearLayout pages = panel.ui.row();
        Pager pager = new Pager(pages, index -> {
            for (int offset = 0; offset < titles.size(); offset++) {
                boolean active = offset == index;
                TextView title = titles.get(offset);
                title.setTextColor(active ? accent : panel.ui.text);
                title.setTypeface(Typeface.DEFAULT, active ? Typeface.BOLD : Typeface.NORMAL);
                ((View) title.getParent()).setSelected(active);
                indicators.get(offset).setVisibility(active ? View.VISIBLE : View.INVISIBLE);
            }
        });
        for (int index = 0; index < TABS.length; index++) {
            final int page = index;
            LinearLayout tab = panel.ui.column();
            tab.setGravity(Gravity.CENTER);
            tab.setPadding(dp(3), 0, dp(3), dp(3));
            tab.setBackground(panel.ui.ripple(panel.ui.surface, 0, 0));
            TextView title = panel.ui.text(t(TABS[index]), 16, panel.ui.text);
            title.setGravity(Gravity.CENTER);
            title.setMinHeight(dp(38));
            tab.addView(title, new LinearLayout.LayoutParams(-1, -2));
            View indicator = new View(panel.activity);
            indicator.setBackground(panel.ui.shape(accent, 0, 2));
            tab.addView(indicator, new LinearLayout.LayoutParams(dp(28), dp(3)));
            tabs.addView(tab, new LinearLayout.LayoutParams(0, -2, 1f));
            tab.setFocusable(true);
            tab.setContentDescription(title.getText());
            tab.setOnClickListener(view -> pager.show(page, true));
            titles.add(title);
            indicators.add(indicator);
            View content = index == TABS.length - 1 ? new SplitMenu(true) : placeholder(TABS[index]);
            pages.addView(content, new LinearLayout.LayoutParams(0, -1));
        }
        View separator = new View(panel.activity);
        separator.setBackgroundColor(panel.ui.border);
        root.addView(separator, new LinearLayout.LayoutParams(-1, 1));
        root.addView(pager, new LinearLayout.LayoutParams(-1, 0, 1f));
        pager.show(TABS.length - 1, false);
    }

    private View placeholder(String tab) {
        FrameLayout page = new FrameLayout(panel.activity);
        page.setBackgroundColor(panel.ui.surface);
        TextView message = panel.ui.text(t("这里是「%@」示例页面").replace("%@", t(tab)), 17, panel.ui.text);
        message.setGravity(Gravity.CENTER);
        panel.ui.pad(message, 24, 16);
        page.addView(message, new FrameLayout.LayoutParams(-1, -2, Gravity.CENTER));
        return page;
    }

    private void linkage() {
        LinearLayout root = panel.root;
        root.setPadding(0, dp(12), 0, 0);
        LinearLayout modes = panel.ui.row();
        modes.setBackground(panel.ui.shape(panel.ui.bg, 0, 9));
        LinearLayout.LayoutParams modeSize = new LinearLayout.LayoutParams(-1, -2);
        modeSize.setMargins(dp(16), 0, dp(16), dp(8));
        root.addView(modes, modeSize);
        TextView status = panel.ui.text("", 14, panel.ui.text);
        status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        LinearLayout.LayoutParams statusSize = new LinearLayout.LayoutParams(-1, -2);
        statusSize.setMargins(dp(16), 0, dp(16), dp(8));
        root.addView(status, statusSize);
        SplitMenu split = new SplitMenu(false);
        split.status = status;
        root.addView(split, new LinearLayout.LayoutParams(-1, 0, 1));
        List<TextView> buttons = new ArrayList<>();
        for (int index = 0; index < MODES.length; index++) {
            final int mode = index;
            TextView button = panel.ui.text(t(MODES[index]), 14, panel.ui.text);
            button.setGravity(Gravity.CENTER);
            button.setMinimumHeight(dp(36));
            panel.ui.pad(button, 4, 4);
            button.setFocusable(true);
            modes.addView(button, new LinearLayout.LayoutParams(0, -2, 1));
            buttons.add(button);
            button.setOnClickListener(view -> {
                split.mode = mode;
                split.requestLayout();
                split.select(0, false);
                split.menuScroll.scrollTo(0, 0);
                markMode(buttons, mode);
            });
        }
        markMode(buttons, 0);
        split.select(0, false);
    }

    private void markMode(List<TextView> buttons, int selected) {
        for (int index = 0; index < buttons.size(); index++) {
            TextView button = buttons.get(index);
            boolean active = index == selected;
            button.setSelected(active);
            button.setBackground(panel.ui.ripple(active ? panel.ui.surface : panel.ui.bg, 0, 8));
            button.setTypeface(Typeface.DEFAULT, active ? Typeface.BOLD : Typeface.NORMAL);
        }
    }

    private final class SplitMenu extends LinearLayout {
        private final boolean rebate;
        private final ScrollView menuScroll = new ScrollView(panel.activity);
        private final ScrollView listScroll = new ScrollView(panel.activity);
        private final LinearLayout cards = panel.ui.column();
        private final List<TextView> menuLabels = new ArrayList<>();
        private final List<View> markers = new ArrayList<>();
        private TextView status;
        private int mode;

        SplitMenu(boolean rebate) {
            super(panel.activity);
            this.rebate = rebate;
            setOrientation(HORIZONTAL);
            setPadding(0, rebate ? dp(8) : 0, 0, 0);
            LinearLayout rail = panel.ui.column();
            rail.setBackgroundColor(panel.ui.surface);
            menuScroll.setVerticalScrollBarEnabled(false);
            menuScroll.setFillViewport(true);
            menuScroll.addView(rail, new ScrollView.LayoutParams(-1, -2));
            addView(menuScroll, new LinearLayout.LayoutParams(dp(rebate ? 108 : 96), -1));
            View line = new View(panel.activity);
            line.setBackgroundColor(panel.ui.border);
            addView(line, new LinearLayout.LayoutParams(1, -1));
            listScroll.setBackgroundColor(panel.ui.bg);
            listScroll.setFillViewport(true);
            cards.setPadding(dp(12), dp(8), dp(12), dp(12));
            listScroll.addView(cards, new ScrollView.LayoutParams(-1, -2));
            addView(listScroll, new LinearLayout.LayoutParams(0, -1, 1));
            for (int index = 0; index < MENU.length; index++) {
                final int item = index;
                FrameLayout row = new FrameLayout(panel.activity);
                TextView label = panel.ui.text("", 14, panel.ui.text);
                label.setGravity(Gravity.CENTER);
                panel.ui.pad(label, 6, 8);
                label.setMinHeight(dp(index == 4 && !rebate ? 96 : rebate ? 66 : 78));
                row.addView(label, new FrameLayout.LayoutParams(-1, -2, Gravity.CENTER));
                View marker = new View(panel.activity);
                marker.setBackground(panel.ui.shape(accent, 0, 2));
                row.addView(marker, new FrameLayout.LayoutParams(dp(4), dp(56), Gravity.START | Gravity.CENTER_VERTICAL));
                row.setFocusable(true);
                row.setContentDescription(menuTitle(index));
                row.setOnClickListener(view -> select(item, true));
                rail.addView(row, new LinearLayout.LayoutParams(-1, -2));
                menuLabels.add(label);
                markers.add(marker);
            }
            select(rebate ? 4 : 0, false);
        }

        @Override protected void onMeasure(int widthSpec, int heightSpec) {
            int width = MeasureSpec.getSize(widthSpec);
            int ideal = rebate ? dp(108) : switch (mode) {
                case 1 -> width - dp(260);
                case 2 -> Math.round(width * .26f);
                default -> dp(96);
            };
            int menuWidth = Math.min(Math.max(dp(88), ideal), Math.max(0, width / 2));
            menuScroll.getLayoutParams().width = menuWidth;
            super.onMeasure(widthSpec, heightSpec);
        }

        private String menuTitle(int index) {
            return t(MENU[index] + (rebate ? ".5" : ".1"));
        }

        private void select(int index, boolean interactive) {
            for (int offset = 0; offset < menuLabels.size(); offset++) {
                boolean active = offset == index;
                TextView label = menuLabels.get(offset);
                View row = (View) label.getParent();
                label.setText((active ? "★" : "☆") + "\n" + menuTitle(offset));
                label.setTextColor(active ? accent : panel.ui.text);
                row.setBackground(panel.ui.ripple(active ? selection : panel.ui.surface, 0, 0));
                row.setSelected(active);
                markers.get(offset).setVisibility(active ? VISIBLE : INVISIBLE);
            }
            boolean hasContent = rebate || index < MENU.length - 1;
            String title = menuTitle(index);
            if (status != null) status.setText(t("当前菜单：%@").replace("%@", title));
            cards.removeAllViews();
            if (hasContent) {
                for (int item = 1; item <= 5; item++) {
                    String headline = t(rebate ? "返水" : "活动") + " - " + title + " " + t("活动") + " " + item;
                    LinearLayout.LayoutParams margin = new LinearLayout.LayoutParams(-1, -2);
                    margin.bottomMargin = dp(10);
                    cards.addView(card(headline), margin);
                }
            } else if (interactive) {
                String notice = t("点击了没有内容区的菜单：%@").replace("%@", title);
                Toast.makeText(panel.activity, notice, Toast.LENGTH_SHORT).show();
            }
            listScroll.scrollTo(0, 0);
        }
    }

    private View card(String headline) {
        LinearLayout card = panel.ui.row();
        card.setMinimumHeight(dp(64));
        panel.ui.pad(card, 12, 12);
        card.setBackground(panel.ui.shape(cardColor, 0, 16));
        TextView badge = panel.ui.text("✉", 20, accent);
        badge.setGravity(Gravity.CENTER);
        badge.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        badge.setBackground(panel.ui.shape(selection, 0, 9));
        LinearLayout.LayoutParams badgeSize = new LinearLayout.LayoutParams(dp(36), dp(36));
        badgeSize.setMarginEnd(dp(10));
        card.addView(badge, badgeSize);
        LinearLayout copy = panel.ui.column();
        TextView title = panel.ui.heading(headline, 16);
        copy.addView(title);
        TextView subtitle = panel.ui.text(t("神秘彩金等你来拿"), 14, supporting);
        LinearLayout.LayoutParams subtitleSize = new LinearLayout.LayoutParams(-1, -2);
        subtitleSize.topMargin = dp(5);
        copy.addView(subtitle, subtitleSize);
        card.addView(copy, new LinearLayout.LayoutParams(0, -2, 1));
        return card;
    }

    private final class Pager extends HorizontalScrollView {
        private final LinearLayout pages;
        private final IntConsumer onSelect;
        private int selected;

        Pager(LinearLayout pages, IntConsumer onSelect) {
            super(panel.activity);
            this.pages = pages;
            this.onSelect = onSelect;
            setHorizontalScrollBarEnabled(false);
            setOverScrollMode(OVER_SCROLL_NEVER);
            addView(pages, new FrameLayout.LayoutParams(-2, -1));
        }

        @Override protected void onMeasure(int widthSpec, int heightSpec) {
            int width = MeasureSpec.getSize(widthSpec);
            for (int index = 0; index < pages.getChildCount(); index++) {
                pages.getChildAt(index).getLayoutParams().width = width;
            }
            super.onMeasure(widthSpec, heightSpec);
        }

        @Override protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
            super.onSizeChanged(width, height, oldWidth, oldHeight);
            post(() -> scrollTo(selected * getWidth(), 0));
        }

        @Override public boolean onTouchEvent(MotionEvent motion) {
            boolean handled = super.onTouchEvent(motion);
            if (motion.getActionMasked() == MotionEvent.ACTION_UP) {
                int delta = getScrollX() - selected * getWidth();
                int threshold = Math.min(dp(48), getWidth() / 5);
                int next = Math.abs(delta) > threshold ? selected + Integer.signum(delta) : selected;
                show(next, true);
            } else if (motion.getActionMasked() == MotionEvent.ACTION_CANCEL) {
                show(selected, true);
            }
            return handled;
        }

        @Override public void fling(int velocityX) {
            // Release snaps to one page so the selected tab and the content stay coupled.
        }

        void show(int index, boolean animated) {
            selected = Math.max(0, Math.min(index, pages.getChildCount() - 1));
            onSelect.accept(selected);
            if (animated) smoothScrollTo(selected * getWidth(), 0);
            else scrollTo(selected * getWidth(), 0);
        }
    }
}
