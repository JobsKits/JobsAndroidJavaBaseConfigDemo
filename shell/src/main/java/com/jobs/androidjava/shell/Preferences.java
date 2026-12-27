package com.jobs.androidjava.shell;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.LocaleList;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class Preferences {
    public static final String[] LANGUAGES = {"system", "zh-Hans", "zh-Hant", "bo", "en", "ja", "fr", "es", "de", "ru", "ko", "tl"};
    public static final String[] LANGUAGE_LABELS = {"◎", "🇨🇳 简体中文", "🇨🇳 繁體中文", "🇨🇳 བོད་ཡིག", "🇬🇧 English", "🇯🇵 日本語", "🇫🇷 Français", "🇪🇸 Español", "🇩🇪 Deutsch", "🇷🇺 Русский", "🇰🇷 한국어", "🇵🇭 Filipino"};
    private final SharedPreferences preferences;
    private final Context context;

    public Preferences(Context context) {
        this.context = context.getApplicationContext();
        preferences = context.getSharedPreferences("jobs-shell", Context.MODE_PRIVATE);
    }

    public int theme() {
        return Math.min(2, Math.max(0, preferences.getInt("theme", 0)));
    }

    public void theme(int mode) {
        preferences.edit().putInt("theme", mode).apply();
    }

    public boolean dark() {
        int uiMode = context.getResources().getConfiguration().uiMode;
        return theme() == 2 || (theme() == 0 && (uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES);
    }

    public int language() {
        return Math.min(LANGUAGES.length - 1, Math.max(0, preferences.getInt("language", 0)));
    }

    public void language(int selection) {
        preferences.edit().putInt("language", selection).apply();
    }

    public String locale() {
        if (language() > 0) return LANGUAGES[language()];
        LocaleList locales = context.getResources().getConfiguration().getLocales();
        for (int index = 0; index < locales.size(); index += 1) {
            Locale locale = locales.get(index);
            String language = locale.getLanguage();
            if (language.equals("fil")) return "tl";
            if (language.equals("zh")) {
                if ("Hans".equalsIgnoreCase(locale.getScript())) return "zh-Hans";
                return locale.getScript().equalsIgnoreCase("Hant") || java.util.Arrays.asList("TW", "HK", "MO").contains(locale.getCountry())
                        ? "zh-Hant" : "zh-Hans";
            }
            for (String supported : LANGUAGES) if (supported.equals(language)) return supported;
        }
        return "en";
    }

    public boolean splash() {
        return preferences.getBoolean("splash", true);
    }

    public void splash(boolean enabled) {
        preferences.edit().putBoolean("splash", enabled).apply();
    }

    public boolean showClock() {
        return preferences.getBoolean("showClock", true);
    }

    public void showClock(boolean visible) {
        preferences.edit().putBoolean("showClock", visible).apply();
    }

    public boolean returnToTop() {
        return preferences.getBoolean("returnToTop", true);
    }

    public void returnToTop(boolean enabled) {
        preferences.edit().putBoolean("returnToTop", enabled).apply();
    }

    public boolean collapseOnReturn() {
        return preferences.getBoolean("collapseOnReturn", true);
    }

    public void collapseOnReturn(boolean enabled) {
        preferences.edit().putBoolean("collapseOnReturn", enabled).apply();
    }

    public List<String> list(String key) {
        List<String> result = new ArrayList<>();
        try {
            JSONArray values = new JSONArray(preferences.getString(key, "[]"));
            for (int index = 0; index < values.length(); index += 1) {
                String value = values.optString(index);
                if (!value.isEmpty()) result.add(value);
            }
        } catch (JSONException ignored) {
            return result;
        }
        return result;
    }

    public void list(String key, List<String> values) {
        preferences.edit().putString(key, new JSONArray(values).toString()).apply();
    }

    public void remember(String key, String value, int limit) {
        if (value.trim().isEmpty()) return;
        List<String> previous = list(key);
        previous.remove(value);
        previous.add(0, value);
        list(key, previous.subList(0, Math.min(limit, previous.size())));
    }
}
