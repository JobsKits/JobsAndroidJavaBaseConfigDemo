package com.jobs.androidjava;

import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;
import android.view.PixelCopy;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.filters.LargeTest;
import androidx.test.platform.app.InstrumentationRegistry;

import com.jobs.androidjava.demos.DemoRegistry;
import com.jobs.androidjava.shell.Catalog;
import com.jobs.androidjava.shell.Preferences;

import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.io.FileOutputStream;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

@LargeTest
@RunWith(AndroidJUnit4.class)
public class RouteLanguageTest {
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private static void collect(View view, List<String> labels, List<WebView> pages) {
        if (!view.isShown()) return;
        if (view instanceof TextView text) {
            add(labels, text.getText());
            add(labels, text.getHint());
        }
        add(labels, view.getContentDescription());
        if (view instanceof WebView page) pages.add(page);
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) collect(group.getChildAt(i), labels, pages);
        }
    }

    private static void add(List<String> labels, CharSequence text) {
        if (text != null && text.length() > 0) labels.add(text.toString());
    }

    // Wait for layout and a submitted frame before reading the activity window.
    static void capture(ActivityScenario<MainActivity> scenario, String id,
                                List<String> labels, Bitmap frame, boolean open) throws Exception {
        CountDownLatch ready = new CountDownLatch(1);
        scenario.onActivity(activity -> {
            if (open) activity.open(id);
            View root = activity.getWindow().getDecorView();
            root.postOnAnimation(() -> root.postOnAnimation(ready::countDown));
        });
        assertTrue(id, ready.await(30, TimeUnit.SECONDS));
        List<WebView> pages = new ArrayList<>();
        scenario.onActivity(activity -> collect(activity.getWindow().getDecorView(), labels, pages));
        for (WebView web : pages) {
            if (id.equals("BaseWebViewDemoVC")) {
                // The local preview renders the input field with scripting disabled.
                int[] progress = {0};
                for (int i = 0; i < 100 && progress[0] < 100; i++) {
                    scenario.onActivity(activity -> progress[0] = web.getProgress());
                    if (progress[0] < 100) Thread.sleep(100);
                }
                assertEquals(id, 100, progress[0]);
            } else {
                String[] text = {""};
                for (int i = 0; i < 100 && text[0].isEmpty(); i++) {
                    CountDownLatch read = new CountDownLatch(1);
                    MAIN.post(() -> web.evaluateJavascript(
                            "document.readyState === 'complete' && document.body && !document.querySelector('#primary:disabled') ? document.body.innerText : ''",
                            result -> {
                                if (result != null && !result.equals("null") && !result.equals("\"\"")) text[0] = result;
                                read.countDown();
                            }));
                    assertTrue(id, read.await(10, TimeUnit.SECONDS));
                    if (text[0].isEmpty()) Thread.sleep(100);
                }
                assertFalse(id + " missing WebView text", text[0].isEmpty());
                labels.add(new JSONArray("[" + text[0] + "]").getString(0));
            }
            CountDownLatch painted = new CountDownLatch(1);
            MAIN.post(() -> web.postVisualStateCallback(0, new WebView.VisualStateCallback() {
                @Override public void onComplete(long requestId) {
                    web.postOnAnimation(() -> web.postOnAnimation(painted::countDown));
                }
            }));
            assertTrue(id, painted.await(15, TimeUnit.SECONDS));
        }
        if (frame == null) return;
        int[] result = {-1};
        for (int attempt = 0; attempt < 3; attempt++) {
            CountDownLatch copied = new CountDownLatch(1);
            scenario.onActivity(activity -> PixelCopy.request(activity.getWindow(), frame, status -> {
                result[0] = status;
                copied.countDown();
            }, MAIN));
            assertTrue(id, copied.await(30, TimeUnit.SECONDS));
            if (result[0] != PixelCopy.ERROR_TIMEOUT && result[0] != PixelCopy.ERROR_SOURCE_NO_DATA) break;
            Thread.sleep(150);
        }
        assertEquals(id, PixelCopy.SUCCESS, result[0]);
    }

    static void flatten(List<Catalog.Entry> items, List<Catalog.Entry> routes) {
        for (Catalog.Entry item : items) {
            routes.add(item);
            flatten(item.children, routes);
        }
    }

    @Test public void verifyRouteWindows() throws Exception {
        var context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        var args = InstrumentationRegistry.getArguments();
        var prefs = new Preferences(context);
        var catalog = new Catalog(context);
        List<Catalog.Entry> routes = new ArrayList<>();
        for (var group : catalog.groups) flatten(group.children, routes);
        int language = prefs.language();
        boolean splash = prefs.splash();
        List<String> recents = prefs.list("recents");
        List<String> errors = new ArrayList<>();
        boolean evidence = args.getString("jobsEvidence", "false").equals("true");
        Bitmap frame = evidence ? Bitmap.createBitmap(270, 480, Bitmap.Config.ARGB_8888) : null;
        try {
            prefs.splash(false);
            for (String locale : args.getString("jobsLocales", "en").split(",")) {
                int index = Arrays.asList(Preferences.LANGUAGES).indexOf(locale);
                assertTrue(locale, index > 0);
                prefs.language(index);
                File dir = new File(context.getFilesDir(), "route-audit/" + locale);
                if (evidence) assertTrue(dir.isDirectory() || dir.mkdirs());
                try (var scenario = ActivityScenario.launch(MainActivity.class);
                     var out = evidence ? new PrintWriter(new File(dir, "routes.jsonl"), "UTF-8") : null) {
                    for (int i = 0; i < routes.size(); i++) {
                        var entry = routes.get(i);
                        var labels = new ArrayList<String>();
                        capture(scenario, entry.id, labels, frame, true);
                        String expected = entry.navigationTitle.isEmpty() ? catalog.title(entry, locale)
                                : catalog.label(entry.navigationTitle, locale);
                        boolean pending = entry.children.isEmpty() && !DemoRegistry.routes().contains(entry.id);
                        boolean matched = labels.contains(expected) &&
                                pending == labels.contains(catalog.label("此 Demo 待移植", locale));
                        if (!locale.startsWith("zh") && !locale.equals("ja")) {
                            matched &= labels.stream().noneMatch(text -> text.matches("(?s).*[\\u3400-\\u9fff].*"));
                        }
                        if (!matched) errors.add(locale + "/" + entry.id);
                        if (out != null) {
                            try (var stream = new FileOutputStream(new File(dir, i + ".jpg"))) {
                                assertTrue(frame.compress(Bitmap.CompressFormat.JPEG, 82, stream));
                            }
                            out.println(new JSONObject().put("index", i).put("id", entry.id)
                                    .put("pending", pending).put("matched", matched).put("title", expected)
                                    .put("labels", new JSONArray(labels)));
                            assertFalse(out.checkError());
                        }
                    }
                }
            }
        } finally {
            prefs.splash(splash);
            prefs.language(language);
            prefs.list("recents", recents);
            if (frame != null) frame.recycle();
        }
        assertTrue(errors.toString(), errors.isEmpty());
    }
}

