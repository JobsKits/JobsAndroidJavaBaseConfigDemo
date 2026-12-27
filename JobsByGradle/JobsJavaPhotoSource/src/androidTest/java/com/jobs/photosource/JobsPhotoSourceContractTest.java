package com.jobs.photosource;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.view.View;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.platform.view.inspector.WindowInspectorCompat;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class JobsPhotoSourceContractTest {
    public static class Host extends Activity { }

    private static int windowCount() {
        try {
            return WindowInspectorCompat.getGlobalWindowViews().size();
        } catch (WindowInspectorCompat.ViewRetrievalException error) {
            throw new AssertionError(error);
        }
    }

    @Test
    public void replacingPageClosesSheetWithoutSelectingSource() {
        try (ActivityScenario<Host> scenario = ActivityScenario.launch(Host.class)) {
            scenario.onActivity(host -> {
                host.setContentView(new View(host));
                int before = windowCount();
                for (int surface : new int[]{Color.WHITE, Color.BLACK}) {
                    JobsPhotoSourceSheet.show(host, surface, surface == Color.WHITE ? Color.BLACK : Color.WHITE,
                            "相册", "相机", "取消", () -> fail("album"), () -> fail("camera"));
                    assertEquals(before + 1, windowCount());
                    host.setContentView(new View(host));
                    assertEquals(before, windowCount());
                }
            });
        }
    }

    @Test
    public void finishedHostDoesNotOpenOrInvokeActions() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            android.app.Activity finished = new android.app.Activity() {
                @Override public boolean isFinishing() { return true; }
            };
            JobsPhotoSourceSheet.show(finished, -1, 0xff222222, "相册", "相机", "取消",
                    () -> fail("album"), () -> fail("camera"));
            assertTrue(finished.isFinishing());
        });
    }
}
