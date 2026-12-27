package com.jobs.ui;

import android.content.Context;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class JobsRefreshContractTest {
    @Test
    public void switchesAnimationWithoutRecreatingList() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            JobsUiStyle style = new JobsUiStyle(-1, 0xff222222, 0xff888888, 0xffaaaaaa, 0xff336699, -1, 0xffbb0000, key -> "·" + key);
            JobsRefreshDemoView view = new JobsRefreshDemoView(context, style);
            android.widget.RadioGroup choices = (android.widget.RadioGroup) view.getChildAt(2);
            assertEquals(android.view.View.GONE, choices.getVisibility());
            view.getChildAt(1).performClick();
            assertEquals(android.view.View.VISIBLE, choices.getVisibility());
            choices.check(choices.getChildAt(1).getId());
            assertTrue(((android.widget.Button) view.getChildAt(1)).getText().toString().contains("双球动画"));
            view.getChildAt(1).performClick();
            assertEquals(android.view.View.GONE, choices.getVisibility());
        });
    }

    @Test
    public void ignoresDuplicateRefreshUntilComplete() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
            JobsUiStyle style = new JobsUiStyle(-1, 0, 0, 0, 0, -1, 0, key -> key);
            java.util.List<Boolean> events = new java.util.ArrayList<>();
            JobsEdgeRefreshLayout layout = new JobsEdgeRefreshLayout(new android.view.View(context),
                    style, true, events::add);
            layout.refresh(true);
            layout.refresh(false);
            assertTrue(layout.isRefreshing());
            assertEquals(java.util.Collections.singletonList(true), events);
            layout.finishRefresh();
            layout.refresh(false);
            assertEquals(java.util.Arrays.asList(true, false), events);
            layout.finishRefresh();
            assertFalse(layout.isRefreshing());
        });
    }
}
