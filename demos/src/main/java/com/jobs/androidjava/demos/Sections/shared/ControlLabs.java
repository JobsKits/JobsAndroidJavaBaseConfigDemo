package com.jobs.androidjava.demos;

import com.jobs.clipboard.JobsClipboard;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import com.jobs.ui.JobsRefreshDemoView;
import com.jobs.ui.JobsUiStyle;

import java.util.Locale;

final class ControlLabs {
    static final String[] IDS = {
            "JobsButtonDemoVC", "UIButtonDemoVC", "UIButtonBackgroundColorDemoVC",
            "UITextFieldDemoVC", "UITextViewDemoVC", "EmptyTableViewDemoVC", "EmptyCollectionViewDemoVC",
            "UITableViewCellCornerDemoVC", "JobsSwiftCommentDemoVC", "JobsSwiftSearcherDemoVC", "JobsContextMenuDemoVC",
            "JobsButtonCoverCellDemoListVC.tableView", "JobsButtonCoverCellDemoListVC.collectionView",
            "JobsNavigationDemoVC", "JobsControlEventsDemoVC", "JobsSwiftNumberStepperDemoVC",
            "KeyboardDemoVC", "ToastDemoVC", "UIAlertDemoVC", "JobsSwiftRefresherDemoVC"
    };

    static void render(DemoPanel panel, String id) {
        switch (id) {
            case "UITextFieldDemoVC", "KeyboardDemoVC" -> input(panel, "KeyboardDemoVC".equals(id));
            case "UITextViewDemoVC", "JobsSwiftCommentDemoVC" -> draft(panel, "JobsSwiftCommentDemoVC".equals(id));
            case "JobsSwiftSearcherDemoVC" -> search(panel);
            case "JobsContextMenuDemoVC" -> menu(panel);
            case "EmptyTableViewDemoVC", "EmptyCollectionViewDemoVC", "UITableViewCellCornerDemoVC",
                    "JobsButtonCoverCellDemoListVC.tableView", "JobsButtonCoverCellDemoListVC.collectionView" -> list(panel, id);
            case "JobsNavigationDemoVC" -> navigation(panel);
            case "JobsSwiftNumberStepperDemoVC" -> stepper(panel);
            case "ToastDemoVC", "UIAlertDemoVC" -> message(panel, "UIAlertDemoVC".equals(id));
            case "JobsSwiftRefresherDemoVC" -> refresh(panel);
            default -> buttonPlayground(panel, id);
        }
    }

    private static void input(DemoPanel panel, boolean keyboard) {
        panel.add(panel.caption("输入框 · 实时状态、键盘和清空交互"));
        EditText name = panel.field(keyboard ? "输入文本" : "用户名", "");
        name.setSingleLine(true);
        panel.add(name);
        EditText secret = panel.field(keyboard ? "数字键盘" : "密码", "");
        int normal = keyboard ? InputType.TYPE_CLASS_NUMBER : InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD;
        secret.setInputType(normal);
        panel.add(secret);
        TextView status = panel.caption("尚未输入");
        panel.add(status);
        observe(name, () -> status.setText(panel.t("字符数") + " · " + name.getText().length()));
        if (!keyboard) {
            Switch visible = new Switch(panel.activity);
            visible.setText(panel.t("显示密码"));
            visible.setTextColor(panel.ui.text);
            visible.setOnCheckedChangeListener((view, checked) -> {
                secret.setInputType(checked ? InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD : normal);
                secret.setSelection(secret.length());
            });
            panel.add(visible);
        }
        panel.action("清空输入", () -> {
            name.setText("");
            secret.setText("");
        });
        panel.action("确认输入", () -> status.setText(name.length() == 0
                ? panel.t("请输入内容") : panel.t("已确认") + " · " + name.getText()));
    }

    private static void draft(DemoPanel panel, boolean comments) {
        panel.add(panel.caption(comments ? "点击发送会把评论加入当前页面。" : "字符计数与最大输入长度。"));
        EditText field = panel.field(comments ? "写评论" : "输入文本", "");
        field.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        field.setMinLines(4);
        field.setGravity(Gravity.TOP);
        field.setFilters(new InputFilter[]{new InputFilter.LengthFilter(140)});
        panel.add(field);
        TextView count = panel.caption("0 / 140");
        panel.add(count);
        observe(field, () -> count.setText(field.length() + " / 140"));
        LinearLayout list = panel.ui.column();
        panel.action(comments ? "发送评论" : "清空输入", () -> {
            String value = field.getText().toString().trim();
            if (comments) {
                if (value.isEmpty()) {
                    field.setError(panel.t("请输入评论"));
                    return;
                }
                panel.add(list, panel.ui.text(value, 16, panel.ui.text));
            }
            field.setText("");
        });
        panel.add(list);
    }

    private static void search(DemoPanel panel) {
        String[] records = {"Jobs", "Android", "Swift", "Flutter", "React Native", "本地数据库", "系统控件"};
        SharedPreferences preferences = panel.activity.getSharedPreferences("jobs-control-search", Context.MODE_PRIVATE);
        EditText input = panel.field("输入关键词搜索", "");
        input.setSingleLine(true);
        panel.add(input);
        LinearLayout results = panel.ui.column();
        Runnable update = () -> {
            results.removeAllViews();
            String value = input.getText().toString().trim();
            if (value.isEmpty()) {
                String history = preferences.getString("lastSearch", "");
                panel.add(results, panel.caption(history.isEmpty() ? "暂无搜索历史" : panel.t("最近搜索") + " · " + history));
                return;
            }
            boolean found = false;
            for (String item : records) {
                String title = panel.t(item);
                String keyword = value.toLowerCase(Locale.ROOT);
                if (!item.toLowerCase(Locale.ROOT).contains(keyword) && !title.toLowerCase(Locale.ROOT).contains(keyword)) continue;
                found = true;
                panel.add(results, panel.ui.button(title, false, () -> input.setText(title)));
            }
            if (!found) panel.add(results, panel.caption("没有搜索结果"));
        };
        observe(input, update);
        panel.action("搜索", () -> {
            String value = input.getText().toString().trim();
            if (!value.isEmpty()) preferences.edit().putString("lastSearch", value).apply();
            update.run();
        });
        panel.action("清除搜索历史", () -> panel.ui.dialog()
                .setTitle(panel.t("确认清空搜索历史？"))
                .setNegativeButton(panel.t("清空"), (dialog, selected) -> {
                    preferences.edit().remove("lastSearch").apply();
                    input.setText("");
                    update.run();
                })
                .setPositiveButton(panel.t("取消"), null).show());
        panel.add(results);
        update.run();
    }

    private static void menu(DemoPanel panel) {
        TextView status = panel.caption("点击或长按弹出菜单");
        Button trigger = panel.action("弹出上下文菜单", () -> { });
        PopupMenu menu = new PopupMenu(panel.activity, trigger);
        panel.cleanup(menu::dismiss);
        for (String option : new String[]{"复制", "置顶", "删除"}) menu.getMenu().add(panel.t(option));
        menu.setOnMenuItemClickListener(item -> {
            status.setText(panel.t("已选择") + " · " + item.getTitle());
            if (item.getTitle().toString().equals(panel.t("复制"))) {
                JobsClipboard.copy(panel.activity, "Jobs", "Jobs Android");
            }
            return true;
        });
        trigger.setOnClickListener(view -> menu.show());
        trigger.setOnLongClickListener(view -> {
            menu.show();
            return true;
        });
        panel.add(status);
    }

    private static void list(DemoPanel panel, String id) {
        boolean grid = id.contains("Collection") || id.endsWith("collectionView");
        boolean overlay = id.startsWith("JobsButtonCoverCellDemoListVC");
        boolean rounded = id.equals("UITableViewCellCornerDemoVC");
        boolean[] loaded = {overlay || rounded};
        TextView status = panel.caption("");
        panel.add(status);
        LinearLayout content = panel.ui.column();
        Runnable refill = () -> {
            content.removeAllViews();
            if (!loaded[0]) {
                status.setText(panel.t("暂无数据"));
                panel.add(content, panel.ui.button(panel.t("重新加载"), false, () -> {
                    loaded[0] = true;
                    refreshList(panel, content, grid, overlay, rounded, status);
                }));
            } else {
                refreshList(panel, content, grid, overlay, rounded, status);
            }
        };
        panel.action("清空全部", () -> {
            loaded[0] = false;
            refill.run();
        });
        panel.action("加载示例数据", () -> {
            loaded[0] = true;
            refill.run();
        });
        panel.add(content);
        refill.run();
    }

    private static void refreshList(DemoPanel panel, LinearLayout content, boolean grid, boolean overlay,
                                    boolean rounded, TextView status) {
        content.removeAllViews();
        status.setText(panel.t(grid ? "网格数据" : "列表数据") + " · 6");
        GridLayout cards = grid ? new GridLayout(panel.activity) : null;
        if (cards != null) {
            cards.setColumnCount(2);
            panel.add(content, cards);
        }
        for (int i = 1; i <= 6; i += 1) {
            String label = panel.t("示例条目") + " " + i;
            View card;
            if (overlay) {
                LinearLayout row = panel.ui.row();
                row.setBackground(panel.ui.ripple(panel.ui.surface, panel.ui.border, 13));
                TextView text = panel.text(label);
                panel.ui.pad(text, 9, 8);
                text.setTextIsSelectable(false);
                row.addView(text, new LinearLayout.LayoutParams(0, -2, 1));
                View action = panel.ui.button(panel.t("操作"), false, () -> status.setText(panel.t("按钮触发") + " · " + label));
                row.addView(action);
                row.setOnClickListener(view -> status.setText(panel.t("单元格触发") + " · " + label));
                card = row;
            } else {
                Button button = panel.ui.button(label, false, () -> status.setText(panel.t("已选择") + " · " + label));
                if (rounded) button.setBackground(panel.ui.ripple(panel.ui.surface, panel.ui.border, 22));
                card = button;
            }
            if (cards == null) {
                panel.add(content, card);
            } else {
                GridLayout.LayoutParams params = new GridLayout.LayoutParams();
                params.width = 0;
                params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
                params.setMargins(panel.ui.dp(3), panel.ui.dp(4), panel.ui.dp(3), panel.ui.dp(4));
                cards.addView(card, params);
            }
        }
    }

    private static void navigation(DemoPanel panel) {
        TextView output = panel.text("导航样式可随内容变化");
        panel.add(output);
        panel.action("切换导航预览", () -> {
            boolean filled = output.getTag() == null;
            output.setTag(filled ? Boolean.TRUE : null);
            output.setBackground(panel.ui.shape(filled ? panel.ui.accent : panel.ui.surface, panel.ui.border, 12));
            output.setTextColor(filled ? panel.ui.onAccent : panel.ui.text);
        });
        panel.action("进入文本输入示例", () -> panel.open("UITextFieldDemoVC"));
    }

    private static void stepper(DemoPanel panel) {
        int[] value = {0};
        TextView status = panel.text("0");
        status.setTypeface(Typeface.MONOSPACE);
        status.setTextSize(30);
        status.setGravity(Gravity.CENTER);
        panel.add(status);
        LinearLayout row = panel.ui.row();
        row.addView(panel.ui.button("−", false, () -> {
            value[0] = Math.max(0, value[0] - 1);
            status.setText(Integer.toString(value[0]));
        }), new LinearLayout.LayoutParams(0, -2, 1));
        row.addView(panel.ui.button("+", false, () -> {
            value[0] = Math.min(99, value[0] + 1);
            status.setText(Integer.toString(value[0]));
        }), new LinearLayout.LayoutParams(0, -2, 1));
        panel.add(row);
        panel.action("归零", () -> {
            value[0] = 0;
            status.setText("0");
        });
    }

    private static void message(DemoPanel panel, boolean dialog) {
        TextView status = panel.caption("");
        EditText contents = panel.field("提示内容", "Jobs Android");
        panel.add(contents);
        panel.action(dialog ? "打开确认弹窗" : "显示 Toast", () -> {
            String value = contents.getText().toString();
            if (dialog) {
                panel.ui.dialog().setTitle(panel.t("提示")).setMessage(value)
                        .setNegativeButton(panel.t("取消"), (window, select) -> status.setText(panel.t("已取消")))
                        .setPositiveButton(panel.t("确定"), (window, select) -> status.setText(panel.t("已确认"))).show();
            } else {
                Toast.makeText(panel.activity, value, Toast.LENGTH_SHORT).show();
                status.setText(value);
            }
        });
        panel.add(status);
    }

    private static void refresh(DemoPanel panel) {
        JobsUiStyle style = new JobsUiStyle(panel.ui.surface, panel.ui.text, panel.ui.muted,
                panel.ui.border, panel.ui.accent, panel.ui.onAccent, panel.ui.danger, panel::t);
        panel.add(new JobsRefreshDemoView(panel.activity, style));
    }

    private static void buttonPlayground(DemoPanel panel, String id) {
        TextView status = panel.caption("等待按钮操作");
        int[] taps = {0};
        Button sample = panel.action("点击示例按钮", () -> {
            taps[0] += 1;
            status.setText(panel.t("点击") + " · " + taps[0]);
        });
        sample.setOnLongClickListener(view -> {
            status.setText(panel.t("收到长按事件"));
            return true;
        });
        Runnable applyColors = () -> {
            boolean warning = sample.getTag() != null;
            boolean raised = sample.isSelected() && !warning;
            int fill = warning ? panel.ui.danger : raised ? panel.ui.raised : panel.ui.accent;
            sample.setBackground(panel.ui.ripple(fill, panel.ui.border, 10));
            sample.setTextColor(raised ? panel.ui.text : panel.ui.onAccent);
        };
        panel.action("切换选中状态", () -> {
            boolean selected = !sample.isSelected();
            sample.setSelected(selected);
            sample.setText(panel.t(selected ? "已选中" : "点击示例按钮"));
            applyColors.run();
        });
        panel.action("启用 / 禁用", () -> {
            sample.setEnabled(!sample.isEnabled());
            sample.setAlpha(sample.isEnabled() ? 1 : .55f);
            status.setText(panel.t(sample.isEnabled() ? "已启用" : "已禁用"));
        });
        if (id.equals("UIButtonBackgroundColorDemoVC")) {
            panel.action("切换按钮背景", () -> {
                boolean colored = sample.getTag() == null;
                sample.setTag(colored ? Boolean.TRUE : null);
                applyColors.run();
            });
        }
        panel.add(status);
    }

    private static void observe(EditText input, Runnable update) {
        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence value, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence value, int start, int before, int count) { update.run(); }
            @Override public void afterTextChanged(Editable value) { }
        });
    }
}
