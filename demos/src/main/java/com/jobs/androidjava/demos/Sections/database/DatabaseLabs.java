package com.jobs.androidjava.demos;

import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.text.InputFilter;
import android.text.InputType;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

final class DatabaseLabs {
    static final String[] IDS = {"JobsCoreDataDemoVC", "FMDBDemoVC", "JobsRealmDemoVC", "WCDBDemoVC", "ObjectBoxDemoVC"};

    private static final class User {
        final long id;
        final String name;
        final int age;

        User(long id, String name, int age) {
            this.id = id;
            this.name = name;
            this.age = age;
        }
    }

    private static final class MissingRecord extends IllegalStateException {
        MissingRecord() { super("没有找到原记录"); }
    }

    private static final class Store extends SQLiteOpenHelper {
        Store(Context context, String route) {
            super(context.getApplicationContext(), "demo-" + route + ".db", null, 2);
        }

        @Override public void onCreate(SQLiteDatabase db) {
            db.execSQL("CREATE TABLE users (_id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL,"
                    + " age INTEGER NOT NULL CHECK(age BETWEEN 0 AND 150))");
        }

        @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            if (oldVersion != 1 || newVersion != 2) throw new IllegalStateException("Unsupported SQLite migration");
            db.execSQL("ALTER TABLE users RENAME TO users_v1");
            onCreate(db);
            db.execSQL("INSERT INTO users (_id, name, age) SELECT _id, name, age FROM users_v1");
            db.execSQL("DROP TABLE users_v1");
        }

        List<User> load() {
            List<User> result = new ArrayList<>();
            try (Cursor rows = getReadableDatabase().query("users", new String[]{"_id", "name", "age"},
                    null, null, null, null, "_id DESC")) {
                while (rows.moveToNext()) result.add(new User(rows.getLong(0), rows.getString(1), rows.getInt(2)));
            }
            return result;
        }

        void save(User previous, String name, int age) {
            ContentValues values = new ContentValues();
            values.put("name", name);
            values.put("age", age);
            if (previous == null) {
                getWritableDatabase().insertOrThrow("users", null, values);
            } else if (getWritableDatabase().update("users", values, "_id = ?", new String[]{Long.toString(previous.id)}) != 1) {
                throw new MissingRecord();
            }
        }

        void delete(User previous) {
            if (previous == null) {
                getWritableDatabase().delete("users", null, null);
            } else {
                getWritableDatabase().delete("users", "_id = ?", new String[]{Long.toString(previous.id)});
            }
        }
    }

    static void render(DemoPanel panel, String id) {
        new DatabaseLabs(panel, id).show();
    }

    private final DemoPanel panel;
    private final Store store;
    private final LinearLayout rows;
    private final TextView status;

    private DatabaseLabs(DemoPanel panel, String id) {
        this.panel = panel;
        store = new Store(panel.activity, id);
        panel.cleanup(store::close);
        panel.add(panel.caption("Android SQLite 本地数据库 · 各演示独立保存用户记录"));
        panel.action("新增用户", () -> edit(null));
        panel.action("重新读取", this::reload);
        panel.add(panel.ui.button(panel.t("清空用户"), false, () -> confirmDelete(null)));
        status = panel.caption("");
        panel.add(status);
        rows = panel.ui.column();
        panel.add(rows);
    }

    private void show() {
        reload();
    }

    private void reload() {
        rows.removeAllViews();
        try {
            List<User> users = store.load();
            status.setText(users.isEmpty() ? panel.t("暂无用户，可新增一条记录。") : panel.t("用户记录") + " · " + users.size());
            for (User user : users) {
                String text = user.name + "  ·  " + user.age + "  ·  #" + user.id;
                panel.add(rows, panel.ui.button(text, false, () -> edit(user)));
            }
        } catch (RuntimeException error) {
            status.setText(failureText(error));
        }
    }

    private void edit(User user) {
        LinearLayout box = panel.ui.column();
        panel.ui.pad(box, 20, 12);
        EditText name = panel.field("姓名", user == null ? "" : user.name);
        name.setSingleLine(true);
        name.setFilters(new InputFilter[]{new InputFilter.LengthFilter(60)});
        EditText age = panel.field("年龄", user == null ? "18" : Integer.toString(user.age));
        age.setInputType(InputType.TYPE_CLASS_NUMBER);
        age.setFilters(new InputFilter[]{new InputFilter.LengthFilter(3)});
        box.addView(panel.caption("姓名"));
        panel.add(box, name);
        panel.add(box, panel.caption("年龄"));
        panel.add(box, age);
        AlertDialog.Builder builder = panel.ui.dialog().setView(box)
                .setTitle(panel.t(user == null ? "新增用户" : "编辑用户"))
                .setNegativeButton(panel.t("取消"), null).setPositiveButton(panel.t("保存"), null);
        if (user != null) builder.setNeutralButton(panel.t("删除"), (dialog, which) -> confirmDelete(user));
        AlertDialog dialog = builder.create();
        dialog.setOnShowListener(ignored -> {
            Button save = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            save.setOnClickListener(button -> {
                String value = name.getText().toString().trim();
                if (value.isEmpty()) {
                    name.setError(panel.t("请输入姓名"));
                    return;
                }
                int years;
                try {
                    years = Integer.parseInt(age.getText().toString());
                    if (years < 0 || years > 150) throw new NumberFormatException();
                } catch (NumberFormatException invalid) {
                    age.setError(panel.t("请输入 0–150 的年龄"));
                    return;
                }
                try {
                    store.save(user, value, years);
                    dialog.dismiss();
                    reload();
                } catch (RuntimeException error) {
                    age.setError(failureText(error));
                }
            });
        });
        dialog.show();
    }

    private void confirmDelete(User user) {
        panel.ui.dialog().setTitle(panel.t(user == null ? "清空全部用户？" : "删除用户？"))
                .setNegativeButton(panel.t("取消"), null)
                .setPositiveButton(panel.t("删除"), (dialog, choice) -> {
                    try {
                        store.delete(user);
                        reload();
                    } catch (RuntimeException error) {
                        status.setText(failureText(error));
                    }
                }).show();
    }

    private String failureText(RuntimeException error) {
        if (error instanceof MissingRecord) return panel.t("没有找到原记录");
        Log.e("DatabaseLabs", "SQLite", error);
        return panel.t("数据库操作失败");
    }
}
