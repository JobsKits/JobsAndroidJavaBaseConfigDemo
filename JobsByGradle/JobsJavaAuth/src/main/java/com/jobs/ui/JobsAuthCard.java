package com.jobs.ui;

import android.annotation.SuppressLint;
import com.jobs.auth.R;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.text.Editable;
import android.text.InputType;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextWatcher;
import android.text.method.PasswordTransformationMethod;
import android.text.style.ForegroundColorSpan;
import android.view.Gravity;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.List;
import java.util.regex.Pattern;

/** Presentation and input validation. The host owns authentication and successful-account history. */
@SuppressLint("ViewConstructor")
public final class JobsAuthCard extends LinearLayout {
    public enum Mode { LOGIN, REGISTER, RECOVERY }
    public enum Field { USERNAME, PASSWORD, CONFIRMATION }
    public record Submission(Mode mode, String username, String password, boolean rememberPassword) { }

    public interface Host {
        List<String> usernameSuggestions(String query);
        void submit(Submission request, Feedback feedback);
        default String rememberedPassword(String username) { return null; }
        default void rememberChanged(String username, boolean enabled) { }
    }

    public interface Feedback {
        void reject(Field field, String message);
        void accept();
    }

    private static final Pattern USERNAME = Pattern.compile("[A-Za-z0-9_]{3,32}");
    private final JobsUiStyle style;
    private final Host host;
    private final int minimum;
    private final JobsFeedback modeFeedback = new JobsFeedback();
    private final LinearLayout suggestions, actions;
    private final FieldRow username, password, confirmation;
    private final CheckBox remember;
    private final Button submit;
    private final TextView title;
    private Mode mode = Mode.LOGIN;
    private long revision;
    private boolean selectingSuggestion;
    private boolean settingRemember;
    private String rememberedUsername;

    public JobsAuthCard(Context context, JobsUiStyle style, int passwordMinimum, Host host) {
        super(context);
        this.style = style;
        this.host = host;
        minimum = passwordMinimum;
        setOrientation(VERTICAL);
        setFocusableInTouchMode(true);
        setPadding(dp(15), dp(12), dp(15), dp(12));
        setBackground(style.background(context, style.surface, style.border, 14));
        setOnClickListener(view -> dismissKeyboard());
        title = text("", 22, style.foreground);
        row(title);
        username = new FieldRow("用户名", false);
        row(username);
        suggestions = new LinearLayout(context);
        suggestions.setOrientation(VERTICAL);
        row(suggestions);
        password = new FieldRow("密码", true);
        row(password);
        confirmation = new FieldRow("确认密码", true);
        row(confirmation);
        remember = new CheckBox(context);
        remember.setText(style.text("记住密码"));
        remember.setTextColor(style.foreground);
        remember.setOnCheckedChangeListener((button, checked) -> {
            if (!settingRemember) host.rememberChanged(user(), checked);
        });
        row(remember);
        submit = button("", true, this::submit);
        row(submit);
        actions = new LinearLayout(context);
        row(actions);
        updateMode();
    }

    public void setMode(Mode value) {
        if (value == mode) return;
        mode = value;
        revision++;
        clearPasswords();
        password.setRevealed(false);
        confirmation.setRevealed(false);
        username.clearError();
        updateMode();
        dismissKeyboard();
        modeFeedback.play(this);
    }

    public void setUsername(String value) {
        username.input.setText(value);
    }

    public void setFramed(boolean framed) {
        setBackground(framed ? style.background(getContext(), style.surface, style.border, 14) : null);
    }

    public void setRememberPassword(boolean enabled) {
        settingRemember = true;
        remember.setChecked(enabled);
        settingRemember = false;
    }

    public void clearPasswords() {
        rememberedUsername = null;
        password.input.setText("");
        confirmation.input.setText("");
    }

    private void updateMode() {
        String name = switch (mode) {
            case LOGIN -> "登录";
            case REGISTER -> "新用户注册";
            case RECOVERY -> "找回密码";
        };
        title.setText(style.text(name));
        submit.setText(style.text(mode == Mode.REGISTER ? "注册" : name));
        confirmation.setVisibility(mode == Mode.LOGIN ? GONE : VISIBLE);
        remember.setVisibility(mode == Mode.LOGIN ? VISIBLE : GONE);
        actions.removeAllViews();
        if (mode == Mode.LOGIN) {
            actions.addView(button("新用户注册", false, () -> setMode(Mode.REGISTER)), new LayoutParams(0, -2, 1));
            actions.addView(button("找回密码", false, () -> setMode(Mode.RECOVERY)), new LayoutParams(0, -2, 1));
        } else {
            Button back = button("返回登录", false, () -> setMode(Mode.LOGIN));
            back.setText(getResources().getString(R.string.jobs_auth_back, style.text("返回登录")));
            actions.addView(back, new LayoutParams(-1, -2));
        }
        validate();
        updateSuggestions();
    }

    private void changed(FieldRow field) {
        revision++;
        field.clearError();
        if (field == username) {
            if (rememberedUsername != null && !rememberedUsername.equals(user())) {
                clearPasswords();
                setRememberPassword(false);
            }
            updateSuggestions();
        }
        validate();
    }

    private void validate() {
        String secret = password.text();
        boolean mismatch = mode != Mode.LOGIN && !confirmation.text().isEmpty()
                && !normalize(confirmation.text()).equals(normalize(secret));
        if (mismatch && confirmation.input.hasFocus()) {
            confirmation.error(style.text("两次输入内容不一致"), false);
        } else if (!mismatch && mode != Mode.LOGIN) {
            confirmation.clearError();
        }
        boolean enabled = mode == Mode.LOGIN || (USERNAME.matcher(user()).matches() && validSecret(secret)
                && !confirmation.text().isEmpty() && !mismatch);
        submit.setEnabled(enabled);
        submit.setAlpha(enabled ? 1f : 0.55f);
    }

    private void submit() {
        if (!USERNAME.matcher(user()).matches()) {
            username.error(style.text("请输入有效的用户名"), true);
            return;
        }
        if (password.text().isEmpty() || (mode != Mode.LOGIN && !validSecret(password.text()))) {
            password.error(style.text("请输入有效的密码"), true);
            return;
        }
        if (mode != Mode.LOGIN && !normalize(password.text()).equals(normalize(confirmation.text()))) {
            confirmation.error(style.text("两次输入内容不一致"), true);
            return;
        }
        dismissKeyboard();
        long sent = ++revision;
        host.submit(new Submission(mode, user(), normalize(password.text()), mode == Mode.LOGIN && remember.isChecked()),
                new Feedback() {
                    @Override public void reject(Field field, String message) {
                        post(() -> {
                            if (revision != sent || !isAttachedToWindow()) return;
                            switch (field) {
                                case USERNAME -> username.error(message, true);
                                case PASSWORD -> password.error(message, true);
                                case CONFIRMATION -> confirmation.error(message, true);
                            }
                        });
                    }
                    @Override public void accept() {
                        post(() -> {
                            if (revision == sent && isAttachedToWindow()) clearPasswords();
                        });
                    }
                });
    }

    private void updateSuggestions() {
        suggestions.removeAllViews();
        String query = user();
        if (mode != Mode.LOGIN || !username.input.hasFocus() || query.isEmpty() || selectingSuggestion) {
            suggestions.setVisibility(GONE);
            return;
        }
        for (String candidate : host.usernameSuggestions(query)) {
            if (candidate == null) continue;
            int start = indexIn(candidate, query);
            if (start < 0) continue;
            Button choice = button(candidate, false, () -> choose(candidate));
            SpannableString label = new SpannableString(candidate);
            label.setSpan(new ForegroundColorSpan(style.foreground), start, start + query.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            choice.setText(label);
            choice.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            suggestions.addView(choice, new LayoutParams(-1, -2));
            if (suggestions.getChildCount() == 5) break;
        }
        suggestions.setVisibility(suggestions.getChildCount() == 0 ? GONE : VISIBLE);
    }

    private int indexIn(String value, String query) {
        for (int index = 0; index <= value.length() - query.length(); index++) {
            if (value.regionMatches(true, index, query, 0, query.length())) return index;
        }
        return -1;
    }

    private void choose(String name) {
        selectingSuggestion = true;
        username.input.setText(name);
        username.input.setSelection(name.length());
        String saved = host.rememberedPassword(name);
        setRememberPassword(saved != null);
        password.input.setText(saved == null ? "" : saved);
        rememberedUsername = saved == null ? null : name;
        requestFocus();
        selectingSuggestion = false;
    }

    private String user() {
        return username.text().trim();
    }

    private static String normalize(String value) {
        return Normalizer.normalize(value, Normalizer.Form.NFC);
    }

    private boolean validSecret(String value) {
        String normalized = normalize(value);
        int length = normalized.codePointCount(0, normalized.length());
        return length >= minimum && length <= 128 && normalized.getBytes(StandardCharsets.UTF_8).length <= 512;
    }

    private void dismissKeyboard() {
        requestFocus();
        InputMethodManager keyboard = getContext().getSystemService(InputMethodManager.class);
        if (keyboard != null) keyboard.hideSoftInputFromWindow(getWindowToken(), 0);
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        modeFeedback.attach(this);
    }

    @Override protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        revision++;
        clearPasswords();
        modeFeedback.detach();
    }

    private void row(android.view.View child) {
        LayoutParams layout = new LayoutParams(-1, -2);
        layout.topMargin = dp(4);
        addView(child, layout);
    }

    private TextView text(String value, int size, int color) {
        TextView result = new TextView(getContext());
        result.setText(value);
        result.setTextSize(size);
        result.setTextColor(color);
        return result;
    }

    private Button button(String value, boolean filled, Runnable action) {
        Button result = new Button(getContext());
        result.setText(style.text(value));
        result.setTextColor(filled ? style.onAccent : style.accent);
        result.setAllCaps(false);
        result.setMinimumHeight(dp(44));
        result.setMinHeight(dp(44));
        result.setBackground(style.background(getContext(), filled ? style.accent : style.surface, style.border, 9));
        result.setOnClickListener(view -> action.run());
        return result;
    }

    private int dp(int amount) {
        return JobsUiStyle.dp(getContext(), amount);
    }

    private final class FieldRow extends LinearLayout {
        private final EditText input;
        private final TextView error;
        private final LinearLayout border;
        private final Button clear;
        private Button eye;
        private boolean revealed;

        FieldRow(String hint, boolean secret) {
            super(JobsAuthCard.this.getContext());
            setOrientation(VERTICAL);
            error = JobsAuthCard.this.text("", 13, style.danger);
            error.setVisibility(GONE);
            addView(error, new LayoutParams(-1, -2));
            border = new LinearLayout(getContext());
            border.setGravity(Gravity.CENTER_VERTICAL);
            addView(border, new LayoutParams(-1, -2));
            input = new EditText(getContext());
            input.setHint(style.text(hint));
            input.setTextColor(style.foreground);
            input.setHintTextColor(style.secondary);
            input.setSingleLine(true);
            input.setSaveEnabled(false);
            input.setInputType(InputType.TYPE_CLASS_TEXT | (secret ? InputType.TYPE_TEXT_VARIATION_PASSWORD
                    : InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS));
            input.setBackground(null);
            input.setPadding(dp(12), dp(8), 0, dp(8));
            border.addView(input, new LayoutParams(0, dp(48), 1));
            clear = button("×", false, () -> input.setText(""));
            clear.setContentDescription(style.text("清除"));
            border.addView(clear, new LayoutParams(dp(46), dp(44)));
            if (secret) {
                eye = button("◉", false, () -> setRevealed(!revealed));
                border.addView(eye, new LayoutParams(dp(46), dp(44)));
                setRevealed(false);
            }
            clearError();
            updateClear();
            input.setOnFocusChangeListener((view, hasFocus) -> {
                updateClear();
                if (this == username) updateSuggestions();
            });
            input.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
                @Override public void afterTextChanged(Editable s) {
                    updateClear();
                    changed(FieldRow.this);
                }
            });
        }

        String text() {
            return input.getText().toString();
        }

        void setRevealed(boolean value) {
            if (eye == null) return;
            revealed = value;
            int selection = input.getSelectionStart();
            input.setTransformationMethod(value ? null : PasswordTransformationMethod.getInstance());
            input.setSelection(Math.max(0, Math.min(selection, input.length())));
            eye.setText(value ? "⊘" : "◉");
            eye.setContentDescription(style.text(value ? "隐藏密码" : "显示密码"));
        }

        void clearError() {
            if (error.getVisibility() != GONE) error.setVisibility(GONE);
            border.setBackground(style.background(getContext(), style.surface, style.border, 9));
        }

        void error(String message, boolean shake) {
            error.setText(message);
            error.setVisibility(VISIBLE);
            border.setBackground(style.background(getContext(), style.surface, style.danger, 9));
            if (shake && ValueAnimator.areAnimatorsEnabled()) {
                ObjectAnimator.ofFloat(border, "translationX", 0, dp(5), -dp(5), dp(3), 0)
                        .setDuration(225).start();
            }
        }

        private void updateClear() {
            clear.setVisibility(input.hasFocus() && input.length() > 0 ? VISIBLE : GONE);
        }
    }
}
