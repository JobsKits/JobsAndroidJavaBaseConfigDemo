package com.jobs.androidjava.shell;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class Ui extends ShellColors {
    public final Activity activity;
    private final java.util.Set<AlertDialog> dialogs =
            java.util.Collections.newSetFromMap(new java.util.WeakHashMap<>());

    public Ui(Activity activity, boolean dark) {
        super(dark);
        this.activity = activity;
    }

    public int dp(float value) {
        return Math.round(value * activity.getResources().getDisplayMetrics().density);
    }

    public TextView text(CharSequence value, float size, int color) {
        TextView label = new TextView(activity);
        label.setText(value);
        label.setTextSize(size);
        label.setTextColor(color);
        label.setLineSpacing(dp(2), 1);
        return label;
    }

    public TextView heading(CharSequence value, float size) {
        TextView label = text(value, size, text);
        label.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        if (Build.VERSION.SDK_INT >= 28) label.setAccessibilityHeading(true);
        return label;
    }

    public Button button(CharSequence value, boolean primary, Runnable action) {
        Button button = new Button(activity);
        button.setAllCaps(false);
        button.setText(value);
        button.setTextSize(14);
        button.setTextColor(primary ? onAccent : accent);
        button.setMinHeight(dp(48));
        button.setMinimumHeight(dp(48));
        button.setMinimumWidth(0);
        button.setMinWidth(0);
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(10), dp(4), dp(10), dp(4));
        button.setStateListAnimator(null);
        button.setBackground(ripple(primary ? accent : surface, primary ? 0 : border, 10));
        button.setOnClickListener(view -> action.run());
        return button;
    }

    public LinearLayout column() {
        LinearLayout view = new LinearLayout(activity);
        view.setOrientation(LinearLayout.VERTICAL);
        return view;
    }

    public LinearLayout row() {
        LinearLayout view = new LinearLayout(activity);
        view.setOrientation(LinearLayout.HORIZONTAL);
        view.setGravity(Gravity.CENTER_VERTICAL);
        view.setBaselineAligned(false);
        return view;
    }

    public void pad(View view, int horizontal, int vertical) {
        view.setPadding(dp(horizontal), dp(vertical), dp(horizontal), dp(vertical));
    }

    public EditText field(String hint, String value) {
        EditText input = new EditText(activity);
        input.setTextColor(text);
        input.setHintTextColor(muted);
        input.setTextSize(16);
        input.setMinHeight(dp(48));
        input.setHint(hint);
        input.setText(value);
        input.setBackground(shape(surface, border, 10));
        pad(input, 12, 9);
        return input;
    }

    public GradientDrawable shape(int fill, int stroke, int radius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(fill);
        shape.setCornerRadius(dp(radius));
        if (stroke != 0) shape.setStroke(dp(1), stroke);
        return shape;
    }

    public RippleDrawable ripple(int fill, int stroke, int radius) {
        return new RippleDrawable(ColorStateList.valueOf(pressed), shape(fill, stroke, radius), null);
    }

    public AlertDialog.Builder dialog() {
        return new AlertDialog.Builder(activity,
                dark ? android.R.style.Theme_Material_Dialog_Alert : android.R.style.Theme_Material_Light_Dialog_Alert) {
            @Override public AlertDialog create() {
                AlertDialog dialog = super.create();
                dialogs.add(dialog);
                return dialog;
            }
        };
    }

    public void dismissDialogs() {
        for (AlertDialog dialog : dialogs) {
            if (dialog.isShowing()) dialog.dismiss();
        }
        dialogs.clear();
    }
}
