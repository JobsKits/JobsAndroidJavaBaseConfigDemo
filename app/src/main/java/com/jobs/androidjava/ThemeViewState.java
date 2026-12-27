package com.jobs.androidjava;

import android.text.InputType;
import android.text.TextUtils;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ScrollView;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

/** One synchronous page rebuild only. Never persist field values or copy password fields. */
final class ThemeViewState {
    private final Map<String, Consumer<View>> actions = new HashMap<>();

    static ThemeViewState capture(View root) {
        ThemeViewState state = new ThemeViewState();
        state.walk(root, "", true);
        return state;
    }

    void restore(View root) {
        walk(root, "", false);
        actions.clear();
    }

    private void walk(View view, String path, boolean saving) {
        if (view.getVisibility() != View.VISIBLE) return;
        String key = path + "/" + view.getClass().getName();
        if (saving) {
            if (view instanceof EditText field && !password(field)) {
                String text = field.getText().toString();
                String hint = String.valueOf(field.getHint());
                int type = field.getInputType();
                int start = field.getSelectionStart(), end = field.getSelectionEnd();
                boolean focused = field.hasFocus();
                actions.put(key, target -> {
                    EditText input = (EditText) target;
                    if (input.getInputType() != type || !hint.equals(String.valueOf(input.getHint()))) return;
                    if (!TextUtils.equals(input.getText(), text)) input.setText(text);
                    if (focused) input.requestFocus();
                    if (start >= 0 && end >= 0 && Math.max(start, end) <= input.length()) {
                        input.setSelection(start, end);
                    }
                });
            } else if (view instanceof ScrollView && view.getScrollY() > 0) {
                int y = view.getScrollY();
                actions.put(key, target -> target.post(() -> target.scrollTo(0, y)));
            }
        } else {
            Consumer<View> action = actions.get(key);
            if (action != null) action.accept(view);
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) walk(group.getChildAt(i), key + i, saving);
        }
    }

    private static boolean password(EditText input) {
        if (input.getTransformationMethod() instanceof PasswordTransformationMethod) return true;
        int type = input.getInputType();
        int variation = type & InputType.TYPE_MASK_VARIATION;
        return (type & InputType.TYPE_MASK_CLASS) == InputType.TYPE_CLASS_NUMBER
                ? variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD
                : variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                  variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
                  variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD;
    }
}

