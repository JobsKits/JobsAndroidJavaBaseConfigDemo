package com.jobs.androidjava.demos;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.text.InputType;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.view.View;

import com.jobs.messages.JobsMessageAction;
import com.jobs.messages.JobsMessageItem;
import com.jobs.messages.JobsMessagesDialog;
import com.jobs.ui.JobsAuthCard;
import com.jobs.ui.JobsAvatarHistoryView;
import com.jobs.ui.JobsUiStyle;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Locale;

final class BusinessLabs {
    static final String[] IDS = {"JobsPostDraftDemoVC", "LGOEditProfileDemoVC", "JobsAppDoorDemoVC",
            "JobsAvatarHistoryDemoVC", "MessageListDemoVC"};

    static void render(DemoPanel panel, String id) {
        switch (id) {
            case "JobsPostDraftDemoVC" -> draft(panel);
            case "LGOEditProfileDemoVC" -> profile(panel);
            case "JobsAppDoorDemoVC" -> account(panel);
            case "JobsAvatarHistoryDemoVC" -> avatarHistory(panel);
            default -> messages(panel);
        }
    }

    private static SharedPreferences store(DemoPanel panel, String scope) {
        return panel.activity.getSharedPreferences("jobs.demo." + scope, Context.MODE_PRIVATE);
    }

    private static void draft(DemoPanel panel) {
        SharedPreferences records = store(panel, "post");
        EditText draft = panel.field("分享此刻的想法", records.getString("text", ""));
        draft.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        draft.setMinLines(5);
        TextView output = panel.caption("");
        String[] media = {records.getString("media", "")};
        TextView attachment = panel.caption(media[0].isEmpty() ? "未附加媒体" : media[0]);
        panel.add(draft);
        panel.add(attachment);
        for (String type : new String[]{"image/*", "video/*"}) {
            panel.action(type.startsWith("image") ? "选择图片" : "选择视频", () -> {
                try {
                    Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT).setType(type).addCategory(Intent.CATEGORY_OPENABLE);
                    panel.launchForResult(intent, result -> {
                        Uri selected = result == null ? null : result.getData();
                        if (selected == null) return;
                        try {
                            panel.activity.getContentResolver().takePersistableUriPermission(selected, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        } catch (SecurityException ignored) { }
                        media[0] = selected.toString();
                        attachment.setText(media[0]);
                    });
                } catch (ActivityNotFoundException missing) {
                    output.setText(panel.t("设备没有可用的媒体选择器"));
                }
            });
        }
        panel.action("保存草稿", () -> {
            records.edit().putString("text", draft.getText().toString()).putString("media", media[0]).apply();
            output.setText(panel.t("已保存草稿"));
        });
        panel.action("发布", () -> {
            String text = draft.getText().toString().trim();
            if (text.isEmpty() && media[0].isEmpty()) {
                draft.setError(panel.t("请输入内容或选择媒体"));
                return;
            }
            records.edit().remove("text").remove("media").putString("published", text).putString("publishedMedia", media[0]).apply();
            draft.setText("");
            media[0] = "";
            attachment.setText(panel.t("未附加媒体"));
            output.setText(panel.t("已完成本地发布演示"));
        });
        panel.action("清空草稿", () -> panel.ui.dialog().setTitle(panel.t("清空草稿？"))
                .setNegativeButton(panel.t("取消"), null).setPositiveButton(panel.t("清空"), (dialog, button) -> {
                    records.edit().remove("text").remove("media").apply();
                    draft.setText("");
                    media[0] = "";
                    attachment.setText(panel.t("未附加媒体"));
                    output.setText(panel.t("已清空草稿"));
                }).show());
        panel.add(output);
    }

    private static void profile(DemoPanel panel) {
        SharedPreferences records = store(panel, "profile");
        EditText name = panel.field("昵称", records.getString("name", ""));
        EditText email = panel.field("电子邮件", records.getString("email", ""));
        EditText about = panel.field("个人简介", records.getString("about", ""));
        name.setSingleLine(true);
        email.setSingleLine(true);
        email.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        about.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        about.setMinLines(3);
        panel.add(name);
        panel.add(email);
        panel.add(about);
        LocalDate[] birthday = {LocalDate.parse(records.getString("birthday", "2000-01-01"))};
        TextView preview = panel.caption(birthday[0].toString());
        panel.add(preview);
        panel.action("选择生日", () -> new android.app.DatePickerDialog(panel.activity, (picker, year, month, day) -> {
            birthday[0] = LocalDate.of(year, month + 1, day);
            preview.setText(birthday[0].toString());
        }, birthday[0].getYear(), birthday[0].getMonthValue() - 1, birthday[0].getDayOfMonth()).show());
        TextView result = panel.caption("");
        panel.action("保存", () -> {
            String accountName = name.getText().toString().trim();
            String mail = email.getText().toString().trim();
            if (accountName.isEmpty()) {
                name.setError(panel.t("请输入昵称"));
                return;
            }
            if (!mail.isEmpty() && !android.util.Patterns.EMAIL_ADDRESS.matcher(mail).matches()) {
                email.setError(panel.t("电子邮件无效"));
                return;
            }
            records.edit().putString("name", accountName).putString("email", mail).putString("about", about.getText().toString())
                    .putString("birthday", birthday[0].toString()).apply();
            result.setText(panel.t("资料已保存"));
        });
        panel.add(result);
    }

    private static void account(DemoPanel panel) {
        SharedPreferences records = store(panel, "account-gate");
        Map<String, String> accounts = new HashMap<>();
        accounts.put("Jobs", "123456");
        Map<String, String> remembered = new HashMap<>();
        HashSet<String> history = new HashSet<>(records.getStringSet("history", new HashSet<>()));
        final JobsAuthCard[] card = new JobsAuthCard[1];
        final View[] signOut = new View[1];
        TextView state = panel.caption("");
        panel.add(panel.caption("演示账号 Jobs，密码 123456"));
        card[0] = new JobsAuthCard(panel.activity, reusableStyle(panel), 4, new JobsAuthCard.Host() {
            @Override public java.util.List<String> usernameSuggestions(String query) {
                return new ArrayList<>(history);
            }
            @Override public String rememberedPassword(String username) { return remembered.get(username); }
            @Override public void rememberChanged(String username, boolean enabled) {
                if (!enabled) remembered.remove(username);
            }
            @Override public void submit(JobsAuthCard.Submission request, JobsAuthCard.Feedback feedback) {
                String name = request.username();
                String old = accounts.get(name);
                if (request.mode() == JobsAuthCard.Mode.REGISTER && old != null) {
                    feedback.reject(JobsAuthCard.Field.USERNAME, panel.t("用户名已经被注册"));
                } else if (request.mode() != JobsAuthCard.Mode.REGISTER && old == null) {
                    feedback.reject(JobsAuthCard.Field.USERNAME, panel.t("用户名不存在"));
                } else if (request.mode() == JobsAuthCard.Mode.LOGIN && !request.password().equals(old)) {
                    feedback.reject(JobsAuthCard.Field.PASSWORD, panel.t("密码错误"));
                } else if (request.mode() == JobsAuthCard.Mode.LOGIN) {
                    history.add(name);
                    records.edit().putStringSet("history", new HashSet<>(history)).putString("user", name).apply();
                    if (request.rememberPassword()) remembered.put(name, request.password());
                    feedback.accept();
                    state.setText(panel.t("已登录") + " · " + name);
                    card[0].clearPasswords();
                    card[0].setVisibility(View.GONE);
                    signOut[0].setVisibility(View.VISIBLE);
                } else {
                    accounts.put(name, request.password());
                    remembered.remove(name);
                    feedback.accept();
                    card[0].setMode(JobsAuthCard.Mode.LOGIN);
                }
            }
        });
        panel.action("JobsAppDoor 1", () -> card[0].setFramed(false));
        panel.action("JobsAppDoor 2", () -> card[0].setFramed(true));
        panel.add(card[0]);
        panel.add(state);
        signOut[0] = panel.action("退出登录", () -> {
            records.edit().remove("user").apply();
            state.setText("");
            card[0].setUsername("");
            card[0].clearPasswords();
            card[0].setVisibility(View.VISIBLE);
            signOut[0].setVisibility(View.GONE);
        });
        String active = records.getString("user", "");
        if (!active.isEmpty()) state.setText(panel.t("已登录") + " · " + active);
        card[0].setVisibility(active.isEmpty() ? View.VISIBLE : View.GONE);
        signOut[0].setVisibility(active.isEmpty() ? View.GONE : View.VISIBLE);
        panel.cleanup(remembered::clear);
    }

    private static void avatarHistory(DemoPanel panel) {
        JobsAvatarHistoryView view = new JobsAvatarHistoryView(panel.activity, reusableStyle(panel));
        String scheme = "android.resource://" + panel.activity.getPackageName() + "/";
        JobsAvatarHistoryView.Media first = new JobsAvatarHistoryView.Media(
                Uri.parse(scheme + R.drawable.jobs_avatar_first), false, R.drawable.jobs_avatar_first);
        JobsAvatarHistoryView.Media second = new JobsAvatarHistoryView.Media(
                Uri.parse(scheme + R.drawable.jobs_avatar_second), false, R.drawable.jobs_avatar_second);
        JobsAvatarHistoryView.Media video = new JobsAvatarHistoryView.Media(
                Uri.parse(scheme + R.raw.jobs_avatar_example), true, R.drawable.jobs_avatar_first);
        view.setMedia(Arrays.asList(first, video, second));
        view.setPhotoSourceActions(panel.activity, () -> {
            Intent album = new Intent(Intent.ACTION_OPEN_DOCUMENT).setType("image/*").addCategory(Intent.CATEGORY_OPENABLE);
            try {
                panel.launchForResult(album, result -> {
                    Uri uri = result == null ? null : result.getData();
                    if (uri != null) view.addPhoto(new JobsAvatarHistoryView.Media(uri, false, 0));
                });
            } catch (ActivityNotFoundException unavailable) {
                android.widget.Toast.makeText(panel.activity, panel.t("设备没有可用的媒体选择器"), android.widget.Toast.LENGTH_SHORT).show();
            }
        }, () -> {
            Intent camera = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
            try {
                panel.launchForResult(camera, result -> {
                    if (result != null && result.getExtras() != null &&
                            result.getExtras().get("data") instanceof android.graphics.Bitmap photo) {
                        view.addPhoto(JobsAvatarHistoryView.Media.photo(photo));
                    }
                });
            } catch (ActivityNotFoundException unavailable) {
                android.widget.Toast.makeText(panel.activity, panel.t("此设备不支持相机"), android.widget.Toast.LENGTH_SHORT).show();
            }
        });
        panel.add(view);
        panel.action("加入视频", () -> view.setMedia(Arrays.asList(first, video, second)));
        panel.action("移除视频", () -> view.setMedia(Arrays.asList(first, second)));
        panel.action("替换图片顺序", () -> view.setMedia(Arrays.asList(second, first)));
        android.widget.Switch auto = new android.widget.Switch(panel.activity);
        auto.setText(panel.t("自动翻页"));
        auto.setTextColor(panel.ui.text);
        auto.setChecked(true);
        auto.setOnCheckedChangeListener((button, checked) -> view.setAutoPagingEnabled(checked));
        panel.add(auto);
        panel.cleanup(() -> view.setActive(false));
    }

    private static JobsUiStyle reusableStyle(DemoPanel panel) {
        return new JobsUiStyle(panel.ui.surface, panel.ui.text, panel.ui.muted, panel.ui.border,
                panel.ui.accent, panel.ui.onAccent, panel.ui.danger, panel::t);
    }

    private static void messages(DemoPanel panel) {
        JobsMessagesDialog[] current = {null};
        panel.cleanup(() -> {
            if (current[0] != null) current[0].dismiss();
        });
        Runnable menu = new Runnable() {
            @Override public void run() {
                panel.setLocalBack(null);
                panel.root.removeAllViews();
                android.widget.Button ordinary = panel.ui.button(panel.t("一般站内信消息"), false, () -> {
                    panel.root.removeAllViews();
                    ordinaryMessages(panel);
                    panel.setLocalBack(this);
                });
                ordinary.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
                panel.add(ordinary);
                android.widget.Button advanced = panel.ui.button(panel.t("进阶系统消息页面"), false, () -> {
                    current[0] = advancedMessages(panel);
                    current[0].show();
                });
                advanced.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
                panel.add(advanced);
            }
        };
        menu.run();
    }

    private static JobsMessagesDialog advancedMessages(DemoPanel panel) {
        JobsMessageItem reminder = new JobsMessageItem("notification", panel.t("系统通知"))
                .bySummary(panel.t("这是消息正文示例") + " #1");
        JobsMessageItem update = new JobsMessageItem("update", panel.t("更新消息"))
                .bySummary(panel.t("这是消息正文示例") + " #2")
                .bySwipeActions(Arrays.asList(quickAction(panel, "详情"), quickAction(panel, "标为已读"),
                        quickAction(panel, "收藏"), quickAction(panel, "复制标题"), quickAction(panel, "查看摘要")));
        JobsMessageItem security = new JobsMessageItem("security", panel.t("安全提醒"))
                .bySummary(panel.t("这是消息正文示例") + " #3")
                .byRow((context, message) -> {
                    LinearLayout custom = panel.ui.column();
                    custom.addView(panel.ui.heading((message.isPinned() ? "📌 " : "") + message.title(), 16));
                    custom.addView(panel.ui.text(message.summary(), 14, panel.ui.muted));
                    return custom;
                })
                .onTap(message -> panel.ui.dialog().setTitle(message.title()).setMessage(message.summary())
                        .setPositiveButton(panel.t("关闭"), null).show());
        return new JobsMessagesDialog(panel.activity,
                new JobsMessagesDialog.Palette(panel.ui.bg, panel.ui.surface, panel.ui.text,
                        panel.ui.muted, panel.ui.border, panel.ui.accent),
                panel::t, Arrays.asList(reminder, update, security));
    }

    private static JobsMessageAction quickAction(DemoPanel panel, String title) {
        return new JobsMessageAction(panel.t(title)).byBackground(0xff255e96)
                .onTap(message -> {
                    switch (title) {
                        case "详情" -> panel.ui.dialog().setTitle(message.title()).setMessage(message.summary())
                                .setPositiveButton(panel.t("关闭"), null).show();
                        case "标为已读" -> {
                            if (!message.summary().contains("✓ ")) message.bySummary("✓ " + message.summary());
                        }
                        case "收藏" -> {
                            if (!message.summary().contains("★ ")) message.bySummary("★ " + message.summary());
                        }
                        case "复制标题" -> {
                            android.content.ClipboardManager clipboard =
                                    panel.activity.getSystemService(android.content.ClipboardManager.class);
                            if (clipboard != null) clipboard.setPrimaryClip(
                                    android.content.ClipData.newPlainText(message.title(), message.title()));
                        }
                        default -> android.widget.Toast.makeText(panel.activity,
                                message.summary(), android.widget.Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private static void ordinaryMessages(DemoPanel panel) {
        SharedPreferences records = store(panel, "messages");
        String[] names = {"Jobs", "Demo 小组", "本地通知"};
        String[] previews = {"你好，欢迎浏览 Demo！", "本日演示已更新。", "应用功能列表随本地版本更新。"};
        EditText query = panel.field("搜索会话", "");
        query.setSingleLine(true);
        panel.add(query);
        LinearLayout rows = panel.ui.column();
        TextView output = panel.caption("");
        Runnable refresh = () -> {
            rows.removeAllViews();
            String keyword = query.getText().toString().trim().toLowerCase(Locale.ROOT);
            for (int index = 0; index < names.length; index += 1) {
                String name = names[index];
                String preview = previews[index];
                if (records.getBoolean(name + ".hidden", false) || !name.toLowerCase(Locale.ROOT).contains(keyword)) continue;
                boolean read = records.getBoolean(name + ".read", false);
                android.widget.Button row = panel.ui.button(name + (read ? "" : " · " + panel.t("未读")) + "\n" + preview, false, () -> {
                    records.edit().putBoolean(name + ".read", true).apply();
                    output.setText(name + "\n" + preview);
                    ((TextView) rows.findViewWithTag(name)).setText(name + "\n" + preview);
                    panel.ui.dialog().setTitle(name).setMessage(preview).setPositiveButton(panel.t("关闭"), null).show();
                });
                row.setTag(name);
                row.setOnLongClickListener(view -> {
                    panel.ui.dialog().setTitle(name).setItems(new String[]{panel.t("隐藏"), panel.t("标为未读")}, (window, selected) -> {
                        records.edit().putBoolean(name + (selected == 0 ? ".hidden" : ".read"), selected == 0).apply();
                        row.setVisibility(selected == 0 ? View.GONE : View.VISIBLE);
                        if (selected != 0) row.setText(name + " · " + panel.t("未读") + "\n" + preview);
                    }).show();
                    return true;
                });
                panel.add(rows, row);
            }
            if (rows.getChildCount() == 0) panel.add(rows, panel.caption("暂无会话"));
        };
        panel.action("搜索", refresh);
        panel.action("恢复隐藏会话", () -> {
            SharedPreferences.Editor edit = records.edit();
            for (String name : names) edit.remove(name + ".hidden");
            edit.apply();
            refresh.run();
        });
        panel.add(rows);
        panel.add(output);
        refresh.run();
    }
}
