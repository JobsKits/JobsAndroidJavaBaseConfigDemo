package com.jobs.androidjava;

import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.jobs.androidjava.shell.Catalog;
import com.jobs.androidjava.shell.Preferences;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class HomeLanguageTest {
    private void collect(View node, List<String> labels) {
        if (node instanceof TextView label) labels.add(label.getText().toString());
        if (node instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) collect(group.getChildAt(i), labels);
        }
    }

    @Test public void firstGroupUsesTheSelectedLanguage() throws Exception {
        var context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        var preferences = new Preferences(context);
        var catalog = new Catalog(context);
        int previous = preferences.language();
        boolean splash = preferences.splash();
        try {
            preferences.splash(false);
            for (int index = 1; index < Preferences.LANGUAGES.length; index++) {
                String locale = Preferences.LANGUAGES[index];
                preferences.language(index);
                try (var scenario = ActivityScenario.launch(MainActivity.class)) {
                    scenario.onActivity(activity -> {
                        List<String> labels = new ArrayList<>();
                        collect(activity.getWindow().getDecorView(), labels);
                        String page = String.join("\n", labels);
                        for (String source : new String[]{"基础功能与导航容器", "九宫格", "图片、动图与视频", "朋友圈", "图文和视频预览"}) {
                            String expected = catalog.label(source, locale);
                            assertTrue(locale + " " + expected, page.contains(expected));
                            if (!locale.startsWith("zh")) assertFalse(locale + " " + source, page.contains(source));
                        }
                        for (Catalog.Entry group : catalog.groups) {
                            String name = catalog.title(group, locale);
                            assertTrue(locale + " " + name, page.contains(name));
                        }
                        assertFalse(page.contains("JobsSwiftTimer") || page.contains("Pods"));
                        if ("zh-Hans".equals(locale)) {
                            assertTrue(page.contains("文本标签") && page.contains("计时器与动画"));
                        }
                        if ("en".equals(locale)) {
                            assertTrue(labels.contains("Media Grid") && labels.contains("Moments"));
                            assertFalse(page.matches("(?s).*[\\u3400-\\u9fff].*"));
                            assertTrue(catalog.search("GIFs", locale).stream().anyMatch(item -> item.id.equals("media-grid")));
                        }
                    });
                }
            }
        } finally {
            preferences.language(previous);
            preferences.splash(splash);
        }
    }
}
