package com.jobs.androidjava;

import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.ParcelFileDescriptor;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.webkit.WebView;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.jobs.androidjava.shell.Catalog;
import com.jobs.androidjava.shell.Preferences;
import com.jobs.androidjava.shell.Ui;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class RouteThemeTest {
    // Only follow and state can change the dedicated emulator's system setting.
    private static String night(String mode) throws Exception {
        var automation = InstrumentationRegistry.getInstrumentation().getUiAutomation();
        var fd = automation.executeShellCommand("cmd uimode night" + mode);
        try (var reader = new BufferedReader(new InputStreamReader(new ParcelFileDescriptor.AutoCloseInputStream(fd)))) {
            return reader.readLine();
        }
    }

    private static boolean systemDark(MainActivity activity) {
        return (activity.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                == Configuration.UI_MODE_NIGHT_YES;
    }

    private static void switchSystem(ActivityScenario<MainActivity> scenario, boolean dark) throws Exception {
        night(dark ? " yes" : " no");
        boolean[] ready = {false};
        for (int i = 0; i < 150; i++) {
            scenario.onActivity(activity -> ready[0] = systemDark(activity) == dark);
            if (ready[0]) return;
            Thread.sleep(50);
        }
        fail("System theme not delivered");
    }

    private static int fill(Drawable drawable, int inherited) {
        if (drawable instanceof RippleDrawable ripple && ripple.getNumberOfLayers() > 0) {
            return fill(ripple.getDrawable(0), inherited);
        }
        int color = Color.TRANSPARENT;
        if (drawable instanceof ColorDrawable solid) color = solid.getColor();
        if (drawable instanceof GradientDrawable shape && shape.getColor() != null) {
            color = shape.getColor().getDefaultColor();
        }
        return Color.alpha(color) == 255 ? color : inherited;
    }

    private static void inspect(View view, int parent, JSONArray pairs, List<WebView> pages) {
        if (!view.isShown()) return;
        int background = fill(view.getBackground(), parent);
        if (view instanceof TextView text && text.length() > 0) {
            pairs.put(new JSONArray().put(text.getCurrentTextColor()).put(background));
        }
        if (view instanceof WebView web && web.getSettings().getJavaScriptEnabled()) pages.add(web);
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) inspect(group.getChildAt(i), background, pairs, pages);
        }
    }

    private static void verify(ActivityScenario<MainActivity> scenario, String id, String title,
                               boolean dark, boolean open, Bitmap frame, File dir, PrintWriter log, int index) throws Exception {
        var labels = new ArrayList<String>();
        RouteLanguageTest.capture(scenario, id, labels, frame, open);
        assertEquals(id, title, labels.get(1));
        var pairs = new JSONArray();
        var pages = new ArrayList<WebView>();
        boolean[] system = {false};
        scenario.onActivity(activity -> {
            system[0] = systemDark(activity);
            Ui expected = new Ui(activity, dark);
            TypedValue value = new TypedValue();
            assertTrue(activity.getTheme().resolveAttribute(android.R.attr.colorAccent, value, true));
            assertEquals(id, expected.accent, value.data);
            ViewGroup content = activity.findViewById(android.R.id.content);
            View root = content.getChildAt(0);
            int background = ((ColorDrawable) root.getBackground()).getColor();
            assertTrue(id, background == expected.bg || background == expected.plainBackground);
            inspect(root, background, pairs, pages);
            assertEquals(id, expected.text, pairs.optJSONArray(0).optInt(0));
            assertEquals(id, expected.surface, pairs.optJSONArray(0).optInt(1));
        });
        for (WebView page : pages) {
            CountDownLatch read = new CountDownLatch(1);
            String[] result = {null};
            scenario.onActivity(activity -> page.evaluateJavascript(
                    "getComputedStyle(document.documentElement).colorScheme", value -> {
                        result[0] = value;
                        read.countDown();
                    }));
            assertTrue(id, read.await(10, TimeUnit.SECONDS));
            assertEquals(id, dark ? "\"dark\"" : "\"light\"", result[0]);
        }
        if (frame == null) return;
        String file = index + (dark ? "-dark.jpg" : "-light.jpg");
        try (var stream = new FileOutputStream(new File(dir, file))) {
            assertTrue(frame.compress(Bitmap.CompressFormat.JPEG, 85, stream));
        }
        log.println(new JSONObject().put("id", id).put("title", title).put("index", index)
                .put("file", file).put("systemDark", system[0]).put("dark", dark).put("afterSwitch", !open)
                .put("web", pages.size()).put("pairs", pairs));
        assertFalse(log.checkError());
    }

    private static <T extends View> T find(View root, Class<T> type) {
        if (type.isInstance(root)) return type.cast(root);
        if (root instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                T match = find(group.getChildAt(i), type);
                if (match != null) return match;
            }
        }
        return null;
    }

    private static View described(MainActivity activity, String label) {
        var views = new ArrayList<View>();
        activity.getWindow().getDecorView().findViewsWithText(views, label, View.FIND_VIEWS_WITH_CONTENT_DESCRIPTION);
        assertEquals(label, 1, views.size());
        return views.get(0);
    }

    private static void verifyState(ActivityScenario<MainActivity> scenario) throws Exception {
        scenario.onActivity(activity -> described(activity, "侧滑菜单").performClick());
        switchSystem(scenario, true);
        RouteLanguageTest.capture(scenario, "drawer", new ArrayList<>(), null, false);
        scenario.onActivity(activity -> {
            ViewGroup drawer = (ViewGroup) described(activity, "关闭侧滑菜单");
            assertTrue(drawer.getWidth() > 0);
            float density = drawer.getResources().getDisplayMetrics().density;
            assertEquals(Math.min(drawer.getWidth() / 2, Math.round(360 * density)), drawer.getChildAt(0).getWidth());
            ViewGroup stage = (ViewGroup) drawer.getParent();
            assertEquals(Math.min(drawer.getWidth(), Math.round(840 * density)), stage.getChildAt(0).getWidth());
            drawer.performClick();
        });
        switchSystem(scenario, false);
        scenario.onActivity(activity -> {
            activity.open("media-grid");
            Switch edit = find(activity.findViewById(android.R.id.content), Switch.class);
            edit.setChecked(true);
        });
        switchSystem(scenario, true);
        int secure = WindowManager.LayoutParams.FLAG_SECURE;
        scenario.onActivity(activity -> {
            View content = activity.findViewById(android.R.id.content);
            assertTrue(find(content, Switch.class).isChecked());
            activity.open("JobsScreenshotProtectionDemoVC");
            var controls = new ArrayList<View>();
            content.findViewsWithText(controls, "切换截图保护", View.FIND_VIEWS_WITH_TEXT);
            assertEquals(1, controls.size());
            controls.get(0).performClick();
            assertEquals(secure, activity.getWindow().getAttributes().flags & secure);
        });
        switchSystem(scenario, false);
        scenario.onActivity(activity -> {
            assertEquals(secure, activity.getWindow().getAttributes().flags & secure);
            activity.open("JobsStringCompressionDemoVC");
            assertEquals(0, activity.getWindow().getAttributes().flags & secure);
            EditText field = find(activity.findViewById(android.R.id.content), EditText.class);
            field.setText("JobsTheme");
            field.requestFocus();
            field.setSelection(2, 5);
        });
        switchSystem(scenario, true);
        scenario.onActivity(activity -> {
            EditText field = find(activity.findViewById(android.R.id.content), EditText.class);
            assertEquals("JobsTheme", field.getText().toString());
            assertEquals(2, field.getSelectionStart());
            assertEquals(5, field.getSelectionEnd());
            assertTrue(field.hasFocus());
        });
    }

    @Test public void verifyRouteThemes() throws Exception {
        var context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        String mode = InstrumentationRegistry.getArguments().getString("jobsThemeAudit", "smoke");
        boolean state = mode.equals("state");
        boolean live = mode.equals("follow") || state;
        boolean full = !mode.equals("smoke");
        assertTrue(java.util.Arrays.asList("follow", "light", "dark", "smoke", "state").contains(mode));
        if (live) assertEquals("Night mode: no", night(""));
        var prefs = new Preferences(context);
        var catalog = new Catalog(context);
        var routes = new ArrayList<Catalog.Entry>();
        for (var group : catalog.groups) RouteLanguageTest.flatten(group.children, routes);
        int original = prefs.theme(), language = prefs.language();
        boolean splash = prefs.splash();
        List<String> recents = prefs.list("recents");
        Bitmap frame = full ? Bitmap.createBitmap(270, 480, Bitmap.Config.ARGB_8888) : null;
        try {
            prefs.language(1);
            prefs.splash(false);
            if (state) {
                prefs.theme(0);
                try (var scenario = ActivityScenario.launch(MainActivity.class)) {
                    verifyState(scenario);
                }
                return;
            }
            for (int theme : full ? new int[]{live ? 0 : mode.equals("dark") ? 2 : 1} : new int[]{1, 2}) {
                prefs.theme(theme);
                boolean dark = theme == 2;
                File dir = new File(context.getFilesDir(), "theme-audit/" + mode);
                if (full) assertTrue(dir.isDirectory() || dir.mkdirs());
                try (var scenario = ActivityScenario.launch(MainActivity.class);
                     var log = full ? new PrintWriter(new File(dir, "routes.jsonl"), "UTF-8") : null) {
                    for (int i = 0; i < (full ? routes.size() : 2); i++) {
                        var entry = routes.get(i);
                        String title = entry.navigationTitle.isEmpty() ? catalog.title(entry, "zh-Hans")
                                : catalog.label(entry.navigationTitle, "zh-Hans");
                        verify(scenario, entry.id, title, dark, true, frame, dir, log, i);
                        if (live) {
                            dark = !dark;
                            switchSystem(scenario, dark);
                            verify(scenario, entry.id, title, dark, false, frame, dir, log, i);
                        }
                    }
                }
            }
        } finally {
            prefs.theme(original);
            prefs.language(language);
            prefs.splash(splash);
            prefs.list("recents", recents);
            if (frame != null) frame.recycle();
            if (live) night(" no");
        }
    }
}

