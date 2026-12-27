package com.jobs.messages;

import android.app.Activity;
import android.app.Dialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.HorizontalScrollView;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

/** Modal list with app-owned message rows and optional actions. */
public final class JobsMessagesDialog {
    public record Palette(int background, int surface, int text, int secondary, int border, int accent) { }

    private static final int DELETE_RED = 0xffb42335;
    private static final int CHECK_GREEN = 0xff208345;

    private final Activity host;
    private final Palette palette;
    private final Function<String, String> localize;
    private final List<JobsMessageItem> messages;
    private final Set<String> selected = new LinkedHashSet<>();
    private final Dialog dialog;
    private Dialog confirmation;
    private boolean longPressEnabled = true;
    private boolean editing;
    private boolean grid;
    private Consumer<List<JobsMessageItem>> deleteAction;
    private BiConsumer<JobsMessageItem, Boolean> pinAction;
    private ScrollView scrolling;
    private LinearLayout rows;
    private ImageButton layoutButton;
    private ImageButton editButton;
    private ImageButton deleteButton;

    public JobsMessagesDialog(Activity host, Palette palette, Function<String, String> localize,
                              List<JobsMessageItem> messages) {
        this.host = host;
        this.palette = palette;
        this.localize = localize;
        this.messages = new ArrayList<>(messages);
        dialog = new Dialog(host);
        dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
    }

    public JobsMessagesDialog byLongPressEnabled(boolean value) {
        longPressEnabled = value;
        return this;
    }

    public JobsMessagesDialog onDelete(Consumer<List<JobsMessageItem>> action) {
        deleteAction = action;
        return this;
    }

    public JobsMessagesDialog onPin(BiConsumer<JobsMessageItem, Boolean> action) {
        pinAction = action;
        return this;
    }

    public void show() {
        if (host.isFinishing() || host.isDestroyed() || dialog.isShowing()) return;
        LinearLayout panel = column();
        panel.setBackground(shape(palette.background(), 0, 18));
        panel.setPadding(dp(12), dp(12), dp(12), dp(12));
        panel.addView(toolbar(), new LinearLayout.LayoutParams(-1, -2));
        scrolling = new ScrollView(host);
        rows = column();
        scrolling.addView(rows, new ScrollView.LayoutParams(-1, -2));
        panel.addView(scrolling, new LinearLayout.LayoutParams(-1, 0, 1));
        dialog.setContentView(panel);
        dialog.setCanceledOnTouchOutside(true);
        dialog.show();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
            int availableWidth = host.getResources().getDisplayMetrics().widthPixels;
            int availableHeight = host.getResources().getDisplayMetrics().heightPixels;
            dialog.getWindow().setLayout(Math.min(dp(700), availableWidth), Math.round(availableHeight * 0.86f));
        }
        renderRows();
    }

    public void dismiss() {
        if (confirmation != null) confirmation.dismiss();
        dialog.dismiss();
    }

    private LinearLayout toolbar() {
        LinearLayout bar = horizontal();
        TextView heading = label(text("进阶系统消息页面"), 18, palette.text());
        heading.setTypeface(null, Typeface.BOLD);
        heading.setMaxLines(2);
        heading.setEllipsize(TextUtils.TruncateAt.END);
        bar.addView(heading, new LinearLayout.LayoutParams(0, -2, 1));
        layoutButton = icon(android.R.drawable.ic_menu_gallery, "切换网格", palette.accent(), 0, () -> {
            grid = !grid;
            renderRows();
        });
        editButton = icon(android.R.drawable.ic_menu_edit, "编辑", palette.accent(), 0, () -> {
            editing = !editing;
            selected.clear();
            renderRows();
        });
        deleteButton = icon(R.drawable.jobs_message_delete, "删除所选", Color.WHITE, DELETE_RED, () -> {
            List<JobsMessageItem> targets = new ArrayList<>();
            for (JobsMessageItem message : messages) {
                if (selected.contains(message.id)) targets.add(message);
            }
            confirmDelete(targets);
        });
        for (ImageButton button : new ImageButton[]{layoutButton, editButton, deleteButton,
                icon(android.R.drawable.ic_menu_close_clear_cancel, "关闭", palette.secondary(), 0, this::dismiss)}) {
            LinearLayout.LayoutParams size = new LinearLayout.LayoutParams(dp(44), dp(48));
            size.setMarginStart(dp(2));
            bar.addView(button, size);
        }
        return bar;
    }

    private void refreshToolbar() {
        layoutButton.setImageResource(grid ? android.R.drawable.ic_menu_agenda : android.R.drawable.ic_menu_gallery);
        layoutButton.setContentDescription(text(grid ? "切换列表" : "切换网格"));
        editButton.setImageResource(editing ? R.drawable.jobs_message_done : android.R.drawable.ic_menu_edit);
        editButton.setContentDescription(text(editing ? "完成" : "编辑"));
        deleteButton.setVisibility(editing ? View.VISIBLE : View.GONE);
        deleteButton.setEnabled(!selected.isEmpty());
        deleteButton.setAlpha(selected.isEmpty() ? 0.5f : 1f);
    }

    private void renderRows() {
        int scrollPosition = scrolling.getScrollY();
        refreshToolbar();
        rows.removeAllViews();
        List<JobsMessageItem> ordered = new ArrayList<>(messages);
        ordered.sort((first, second) -> Boolean.compare(second.pinned, first.pinned));
        if (ordered.isEmpty()) {
            rows.addView(label(text("暂无数据"), 15, palette.secondary()));
        }
        LinearLayout lane = null;
        for (int index = 0; index < ordered.size(); index++) {
            JobsMessageItem item = ordered.get(index);
            if (!grid) {
                rows.addView(row(item), rowLayout(-1, 0));
                continue;
            }
            if (index % 2 == 0) {
                lane = horizontal();
                rows.addView(lane, rowLayout(-1, 0));
            }
            LinearLayout.LayoutParams size = rowLayout(0, 1);
            if (index % 2 != 0) size.setMarginStart(dp(8));
            lane.addView(row(item), size);
        }
        if (grid && lane != null && ordered.size() % 2 != 0) {
            LinearLayout.LayoutParams size = rowLayout(0, 1);
            size.setMarginStart(dp(8));
            lane.addView(new View(host), size);
        }
        scrolling.post(() -> scrolling.scrollTo(0, scrollPosition));
    }

    private View row(JobsMessageItem item) {
        LinearLayout content = horizontal();
        content.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        content.setMinimumHeight(dp(grid ? 108 : 72));
        content.setPadding(dp(12), dp(10), dp(12), dp(10));
        content.setBackground(shape(palette.surface(), palette.border(), 12));
        if (editing) {
            boolean checked = selected.contains(item.id);
            View selector = item.selectorFactory == null ? defaultSelector(item, checked)
                    : item.selectorFactory.create(host, item, checked);
            if (selector != null) {
                selector.setOnClickListener(ignored -> toggleSelection(item));
                LinearLayout.LayoutParams slot = new LinearLayout.LayoutParams(dp(40), dp(48));
                slot.setMarginEnd(dp(5));
                content.addView(selector, slot);
            }
        }
        View display = item.rowFactory == null ? defaultRow(item) : item.rowFactory.create(host, item);
        content.addView(display, new LinearLayout.LayoutParams(0, -2, 1));
        content.setClickable(true);
        content.setOnClickListener(ignored -> onRowTap(item));
        if (editing) return content;
        if (longPressEnabled) {
            content.setOnLongClickListener(anchor -> {
                showRowMenu(anchor, item);
                return true;
            });
        }
        List<JobsMessageAction> actions = item.swipeActions == null
                ? Collections.singletonList(new JobsMessageAction(text("删除")).byBackground(DELETE_RED)
                        .onTap(target -> requestDelete(target)))
                : item.swipeActions;
        if (actions.isEmpty()) return content;

        HorizontalScrollView tray = new HorizontalScrollView(host);
        LinearLayout buttons = horizontal();
        tray.addView(buttons, new HorizontalScrollView.LayoutParams(-2, -1));
        MessageSwipeRow row = new MessageSwipeRow(host, content, tray, dp(Math.min(244, actions.size() * 86)));
        for (JobsMessageAction action : actions) {
            Button button = action(action.title, action.tint, action.background == 0 ? DELETE_RED : action.background, () -> {
                row.closeTray();
                if (action.callback != null) {
                    action.callback.accept(item);
                    if (dialog.isShowing()) renderRows();
                }
            });
            if (action.icon != 0) {
                button.setCompoundDrawablesWithIntrinsicBounds(0, action.icon, 0, 0);
                button.setCompoundDrawableTintList(ColorStateList.valueOf(action.tint));
            }
            buttons.addView(button, new LinearLayout.LayoutParams(dp(86), -1));
        }
        return row;
    }

    private View defaultRow(JobsMessageItem item) {
        LinearLayout details = column();
        TextView title = label((item.pinned ? "📌 " : "") + item.title, 16, palette.text());
        title.setTypeface(null, Typeface.BOLD);
        details.addView(title);
        if (!item.summary.isEmpty()) {
            TextView summary = label(item.summary, 14, palette.secondary());
            summary.setMaxLines(3);
            summary.setEllipsize(TextUtils.TruncateAt.END);
            details.addView(summary);
        }
        return details;
    }

    private View defaultSelector(JobsMessageItem item, boolean checked) {
        CheckBox selector = new CheckBox(host);
        selector.setChecked(checked);
        selector.setContentDescription(text("选择") + " " + item.title);
        selector.setButtonTintList(new ColorStateList(
                new int[][]{{android.R.attr.state_checked}, {}},
                new int[]{CHECK_GREEN, palette.secondary()}));
        return selector;
    }

    private void toggleSelection(JobsMessageItem item) {
        if (!selected.add(item.id)) selected.remove(item.id);
        renderRows();
    }

    private void onRowTap(JobsMessageItem item) {
        if (editing) {
            toggleSelection(item);
        } else if (item.onTap != null) {
            item.onTap.accept(item);
        } else {
            Toast.makeText(host, item.summary.isEmpty() ? item.title : item.summary, Toast.LENGTH_SHORT).show();
        }
    }

    private void showRowMenu(View anchor, JobsMessageItem item) {
        PopupMenu menu = new PopupMenu(host, anchor);
        menu.getMenu().add(0, 1, 0, text(item.pinned ? "取消置顶" : "置顶"));
        menu.getMenu().add(0, 2, 1, text("删除"));
        menu.setOnMenuItemClickListener(option -> {
            if (option.getItemId() == 1) {
                item.pinned = !item.pinned;
                if (pinAction != null) pinAction.accept(item, item.pinned);
                renderRows();
            } else {
                requestDelete(item);
            }
            return true;
        });
        menu.show();
    }

    public void requestDelete(JobsMessageItem message) {
        if (dialog.isShowing() && messages.contains(message)) {
            confirmDelete(Collections.singletonList(message));
        }
    }

    private void confirmDelete(List<JobsMessageItem> targets) {
        if (targets.isEmpty() || confirmation != null) return;
        Dialog prompt = new Dialog(host);
        confirmation = prompt;
        prompt.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
        prompt.setOnDismissListener(ignored -> confirmation = null);
        LinearLayout content = column();
        content.setPadding(dp(16), dp(15), dp(16), dp(16));
        content.setBackground(shape(palette.surface(), 0, 14));
        TextView question = label(text("确认删除消息？"), 17, palette.text());
        question.setTypeface(null, Typeface.BOLD);
        content.addView(question);
        LinearLayout actions = horizontal();
        actions.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        actions.addView(action(text("删除"), Color.WHITE, DELETE_RED, () -> {
            prompt.dismiss();
            messages.removeAll(targets);
            for (JobsMessageItem message : targets) selected.remove(message.id);
            renderRows();
            if (deleteAction != null) deleteAction.accept(new ArrayList<>(targets));
        }), new LinearLayout.LayoutParams(0, dp(48), 1));
        LinearLayout.LayoutParams cancel = new LinearLayout.LayoutParams(0, dp(48), 1);
        cancel.setMarginStart(dp(10));
        actions.addView(action(text("取消"), palette.text(), palette.background(), prompt::dismiss), cancel);
        content.addView(actions, rowLayout(-1, 0));
        prompt.setContentView(content);
        prompt.show();
        if (prompt.getWindow() != null) {
            prompt.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            prompt.getWindow().setLayout(Math.min(dp(320), host.getResources().getDisplayMetrics().widthPixels - dp(24)), -2);
        }
    }

    private String text(String key) { return localize.apply(key); }

    private int dp(int size) {
        return Math.round(size * host.getResources().getDisplayMetrics().density);
    }

    private LinearLayout column() {
        LinearLayout layout = new LinearLayout(host);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    private LinearLayout horizontal() {
        LinearLayout layout = new LinearLayout(host);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.setGravity(Gravity.CENTER_VERTICAL);
        return layout;
    }

    private LinearLayout.LayoutParams rowLayout(int width, float weight) {
        LinearLayout.LayoutParams layout = new LinearLayout.LayoutParams(width, -2, weight);
        layout.topMargin = dp(8);
        return layout;
    }

    private TextView label(String text, int size, int color) {
        TextView label = new TextView(host);
        label.setText(text);
        label.setTextSize(size);
        label.setTextColor(color);
        return label;
    }

    private ImageButton icon(int resource, String label, int color, int background, Runnable run) {
        ImageButton button = new ImageButton(host);
        button.setImageResource(resource);
        button.setColorFilter(color);
        button.setContentDescription(text(label));
        button.setBackground(shape(background, 0, 9));
        button.setOnClickListener(ignored -> run.run());
        return button;
    }

    private Button action(String title, int color, int background, Runnable run) {
        Button button = new Button(host);
        button.setAllCaps(false);
        button.setText(title);
        button.setTextColor(color);
        button.setPadding(dp(3), dp(2), dp(3), dp(2));
        button.setMaxLines(2);
        button.setBackground(shape(background, 0, 8));
        button.setOnClickListener(ignored -> run.run());
        return button;
    }

    private GradientDrawable shape(int color, int border, int radius) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(dp(radius));
        if (border != 0) background.setStroke(dp(1), border);
        return background;
    }
}
