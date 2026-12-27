package com.jobs.ui;

import static android.view.ViewGroup.LayoutParams.MATCH_PARENT;
import static android.view.ViewGroup.LayoutParams.WRAP_CONTENT;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.ColorStateList;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/** Shares the selected loading animation across four independently refreshing edges. */
@SuppressLint("ViewConstructor")
public final class JobsRefreshDemoView extends LinearLayout {
    private static final String[] ANIMATIONS = {"系统菊花", "双球动画"};

    private final JobsUiStyle style;
    private final Button animationToggle;
    private final RadioGroup choices;
    private final LinearLayout cards;
    private final LinearLayout rows;
    private final JobsEdgeRefreshLayout horizontal;
    private final JobsEdgeRefreshLayout vertical;
    private final TextView cardStatus;
    private final TextView rowStatus;
    private int animationIndex;
    private int cardCount = 12;
    private int rowCount;
    private final HorizontalScrollView carousel;
    private Runnable cardTask;
    private Runnable rowTask;

    public JobsRefreshDemoView(Context context, JobsUiStyle style) {
        super(context);
        this.style = style;
        setOrientation(VERTICAL);
        addView(label("左右侧拉可回退或添加卡片。下拉刷新列表，上拉加载更多。", 14, style.secondary));

        animationToggle = button("动画插件", this::toggleAnimationChoices);
        addSpaced(this, animationToggle, MATCH_PARENT, WRAP_CONTENT);
        choices = new RadioGroup(context);
        for (int index = 0; index < ANIMATIONS.length; index++) {
            RadioButton option = new RadioButton(context);
            option.setId(View.generateViewId());
            option.setText(style.text(ANIMATIONS[index]));
            option.setTextColor(style.foreground);
            option.setButtonTintList(ColorStateList.valueOf(style.accent));
            choices.addView(option);
        }
        choices.check(choices.getChildAt(0).getId());
        choices.setVisibility(GONE);
        addView(choices);
        updateAnimationLabel();

        addSpaced(this, label("横向刷新", 16, style.foreground), MATCH_PARENT, WRAP_CONTENT);
        cardStatus = label("", 13, style.secondary);
        addView(cardStatus);
        cards = new LinearLayout(context);
        carousel = new HorizontalScrollView(context);
        carousel.setHorizontalScrollBarEnabled(false);
        carousel.addView(cards, new FrameLayout.LayoutParams(WRAP_CONTENT, MATCH_PARENT));
        horizontal = new JobsEdgeRefreshLayout(carousel, style, true, this::loadCards);
        addSpaced(this, horizontal, MATCH_PARENT, dp(84));
        renderCards();

        addSpaced(this, label("竖向刷新", 16, style.foreground), MATCH_PARENT, WRAP_CONTENT);
        rowStatus = label("暂无数据", 13, style.secondary);
        addView(rowStatus);
        ScrollView list = new ScrollView(context);
        list.setFillViewport(true);
        rows = new LinearLayout(context);
        rows.setOrientation(VERTICAL);
        list.addView(rows, new FrameLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT));
        vertical = new JobsEdgeRefreshLayout(list, style, false, this::loadRows);
        addSpaced(this, vertical, MATCH_PARENT, dp(192));

        LinearLayout controls = new LinearLayout(context);
        controls.addView(button("重新加载", () -> vertical.refresh(true)), new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1));
        LinearLayout.LayoutParams secondary = new LinearLayout.LayoutParams(0, WRAP_CONTENT, 1);
        secondary.setMarginStart(dp(8));
        controls.addView(button("加载更多", () -> vertical.refresh(false)), secondary);
        addSpaced(this, controls, MATCH_PARENT, WRAP_CONTENT);
        addSpaced(this, button("模拟加载失败", () -> {
            if (!vertical.isRefreshing()) rowStatus.setText(style.text("加载失败，保留当前显示的数据。"));
        }), MATCH_PARENT, WRAP_CONTENT);

        choices.setOnCheckedChangeListener((group, checkedId) -> {
            for (int index = 0; index < choices.getChildCount(); index++) {
                if (choices.getChildAt(index).getId() == checkedId) {
                    animationIndex = index;
                    updateAnimationLabel();
                    JobsEdgeRefreshLayout.IndicatorStyle indicator = JobsEdgeRefreshLayout.IndicatorStyle.values()[index];
                    horizontal.setIndicatorStyle(indicator);
                    vertical.setIndicatorStyle(indicator);
                    break;
                }
            }
        });
    }

    private void toggleAnimationChoices() {
        choices.setVisibility(choices.getVisibility() == VISIBLE ? GONE : VISIBLE);
        updateAnimationLabel();
    }

    private void updateAnimationLabel() {
        boolean expanded = choices.getVisibility() == VISIBLE;
        String title = (expanded ? "⌄ " : "› ") + style.text("动画插件") + " · " + style.text(ANIMATIONS[animationIndex]);
        animationToggle.setText(title);
        if (Build.VERSION.SDK_INT >= 30) {
            animationToggle.setStateDescription(style.text(expanded ? "已展开" : "已折叠"));
        }
    }

    private void renderCards() {
        cards.removeAllViews();
        for (int number = 1; number <= cardCount; number++) {
            TextView card = label(style.text("卡片") + " " + number, 16, style.foreground);
            card.setGravity(Gravity.CENTER);
            card.setBackground(style.background(getContext(), style.surface, style.border, 10));
            LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(dp(92), MATCH_PARENT);
            size.setMargins(dp(6), dp(7), 0, dp(7));
            cards.addView(card, size);
        }
        cardStatus.setText(countLabel("卡片", cardCount));
    }

    private void renderRows(boolean reset, int previousCount) {
        if (reset) rows.removeAllViews();
        for (int next = reset ? 1 : previousCount + 1; next <= rowCount; next++) {
            String item = style.text("示例条目") + " " + next;
            rows.addView(button(item, () -> Toast.makeText(getContext(), item, Toast.LENGTH_SHORT).show()),
                    new LinearLayout.LayoutParams(MATCH_PARENT, dp(44)));
        }
        rowStatus.setText(countLabel(reset ? "刷新完成" : "已加载", rowCount));
    }

    private TextView label(String title, int size, int color) {
        TextView label = new TextView(getContext());
        label.setText(style.text(title));
        label.setTextSize(size);
        label.setTextColor(color);
        return label;
    }

    private Button button(String title, Runnable action) {
        Button button = new Button(getContext());
        button.setText(style.text(title));
        button.setTextColor(style.accent);
        button.setAllCaps(false);
        button.setBackground(style.background(getContext(), style.surface, style.border, 8));
        button.setOnClickListener(view -> action.run());
        return button;
    }

    private void addSpaced(LinearLayout host, View child, int width, int height) {
        LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(width, height);
        size.topMargin = dp(8);
        host.addView(child, size);
    }

    private int dp(int value) { return JobsUiStyle.dp(getContext(), value); }

    private String countLabel(String key, int count) {
        return style.text(key) + " · " + count;
    }

    private void loadCards(boolean leading) {
        cardStatus.setText(style.text("加载中"));
        cardTask = () -> {
            cardTask = null;
            horizontal.finishRefresh();
            cardCount = leading ? Math.max(8, cardCount - 1) : cardCount + 1;
            renderCards();
            if (!leading) carousel.post(() -> carousel.fullScroll(FOCUS_RIGHT));
        };
        postDelayed(cardTask, 650);
    }

    private void loadRows(boolean reset) {
        rowStatus.setText(style.text("加载中"));
        rowTask = () -> {
            rowTask = null;
            vertical.finishRefresh();
            int previous = rowCount;
            rowCount = reset ? 4 : Math.min(20, rowCount + 4);
            renderRows(reset, previous);
        };
        postDelayed(rowTask, 650);
    }

    @Override protected void onDetachedFromWindow() {
        if (cardTask != null) {
            removeCallbacks(cardTask);
            cardTask = null;
            cardStatus.setText(countLabel("卡片", cardCount));
        }
        if (rowTask != null) {
            removeCallbacks(rowTask);
            rowTask = null;
            rowStatus.setText(rowCount == 0 ? style.text("暂无数据") : countLabel("已加载", rowCount));
        }
        super.onDetachedFromWindow();
    }
}
