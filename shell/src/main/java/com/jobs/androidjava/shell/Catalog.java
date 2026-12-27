package com.jobs.androidjava.shell;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class Catalog {
    public static final class Entry {
        public final String id;
        public final String title;
        public final String subtitle;
        public final String navigationTitle;
        public final String swiftType;
        public final String icon;
        public final String section;
        public final String source;
        public final List<Entry> children;
        public final List<String> ancestors;
        public final Map<String, String> localizedTitles;

        Entry(JSONObject json, List<String> ancestors, List<Entry> children) throws JSONException {
            id = json.getString("id");
            title = json.getString("title");
            subtitle = json.optString("subtitle");
            navigationTitle = json.optString("navigationTitle");
            swiftType = json.optString("swiftType");
            icon = json.optString("icon");
            section = json.optString("section");
            source = json.optString("source", json.optString("sourceRelativeToSwift"));
            this.ancestors = Collections.unmodifiableList(new ArrayList<>(ancestors));
            this.children = Collections.unmodifiableList(new ArrayList<>(children));
            JSONObject translations = json.optJSONObject("localizedTitles");
            localizedTitles = new LinkedHashMap<>();
            if (translations != null) translations.keys().forEachRemaining(key ->
                    localizedTitles.put(key, translations.optString(key)));
        }
    }

    private final Map<String, Entry> entries = new LinkedHashMap<>();
    private final JSONObject translations;
    private final JSONObject labels;
    public final List<Entry> groups;

    public Catalog(Context context) throws IOException, JSONException {
        translations = new JSONObject(asset(context, "titles.json"));
        JSONObject common;
        try {
            common = new JSONObject(asset(context, "ui-strings.json"));
        } catch (IOException missing) {
            common = new JSONObject();
        }
        labels = common;
        groups = parse(new JSONArray(asset(context, "catalog.json")), Collections.emptyList());
    }

    private List<Entry> parse(JSONArray source, List<String> ancestors) throws JSONException {
        List<Entry> result = new ArrayList<>();
        for (int index = 0; index < source.length(); index += 1) {
            JSONObject json = source.getJSONObject(index);
            JSONArray children = json.optJSONArray("children");
            List<String> lineage = new ArrayList<>(ancestors);
            lineage.add(json.getString("title"));
            List<Entry> descendants = children == null ? Collections.emptyList() : parse(children, lineage);
            Entry entry = new Entry(json, ancestors, descendants);
            entries.put(entry.id, entry);
            result.add(entry);
        }
        return Collections.unmodifiableList(result);
    }

    // The error screen must also work when the catalog could not be loaded.
    public static String loadError(Context context, String locale) {
        String key = "无法读取内置目录";
        try {
            JSONObject strings = new JSONObject(asset(context, "ui-strings.json"));
            return strings.getJSONObject(locale).getString(key);
        } catch (IOException | JSONException missing) {
            return locale.startsWith("zh") ? key : "Unable to load the catalog";
        }
    }

    public Entry find(String id) {
        return entries.get(id);
    }

    public String title(Entry entry, String locale) {
        String explicit = entry.localizedTitles.get(locale);
        return explicit == null || explicit.isEmpty() ? title(entry.title, locale) : explicit;
    }

    public String title(String source, String locale) {
        JSONObject dictionary = translations.optJSONObject(locale);
        return dictionary == null ? source : dictionary.optString(source, source);
    }

    public String label(String source, String locale) {
        JSONObject dictionary = labels.optJSONObject(locale);
        return dictionary == null ? title(source, locale) : dictionary.optString(source, title(source, locale));
    }

    public List<Entry> search(String query, String locale) {
        String normalized = normalize(query).trim();
        if (normalized.isEmpty()) return Collections.emptyList();
        String[] tokens = normalized.split("\\s+");
        List<Entry> result = new ArrayList<>();
        for (Entry entry : entries.values()) {
            String content = normalize(entry.id + " " + entry.title + " " + entry.swiftType + " "
                    + entry.subtitle + " " + label(entry.subtitle, locale) + " "
                    + entry.navigationTitle + " " + label(entry.navigationTitle, locale) + " "
                    + entry.section + " " + label(entry.section, locale) + " " + title(entry, locale) + " " + String.join(" ", entry.ancestors)
                    + " " + String.join(" ", entry.ancestors.stream().map(title -> title(title, locale)).toArray(String[]::new)));
            boolean matches = true;
            for (String token : tokens) {
                if (!content.contains(token)) { matches = false; break; }
            }
            if (matches) result.add(entry);
        }
        return result;
    }

    private static String normalize(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFKC).toLowerCase(Locale.ROOT);
    }

    private static String asset(Context context, String name) throws IOException {
        try (InputStream input = context.getAssets().open(name); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) output.write(buffer, 0, count);
            return new String(output.toByteArray(), StandardCharsets.UTF_8);
        }
    }
}
