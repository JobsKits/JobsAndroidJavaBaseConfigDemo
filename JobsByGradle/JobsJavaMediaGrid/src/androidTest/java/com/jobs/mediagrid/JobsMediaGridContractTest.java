package com.jobs.mediagrid;

import android.content.Context;
import android.view.View.MeasureSpec;
import android.view.ViewGroup;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class JobsMediaGridContractTest {
    @Test
    public void deduplicatesAndReservesLastSlot() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            JobsMediaGrid grid = new JobsMediaGrid(context);
            JobsMediaItem photo = JobsMediaItem.local(android.net.Uri.EMPTY, "a", false);
            int[] adds = {0};
            grid.bind(java.util.Arrays.asList(photo, photo), true, () -> adds[0]++, null, null);
            ViewGroup first = (ViewGroup) grid.getChildAt(0);
            ((ViewGroup) first.getChildAt(1)).getChildAt(0).performClick();
            assertEquals(1, adds[0]);
            grid.bind(java.util.Collections.emptyList(), false, null, null, null);
            assertEquals(0, grid.getChildCount());
        });
    }

    @Test
    public void emptySlotsDoNotStretchTheLastRow() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            JobsMediaGrid grid = new JobsMediaGrid(context);
            JobsMediaItem photo = JobsMediaItem.local(android.net.Uri.EMPTY, "photo", false);
            grid.bind(java.util.Collections.singletonList(photo), false, null, null, null);
            grid.measure(MeasureSpec.makeMeasureSpec(360, MeasureSpec.EXACTLY),
                    MeasureSpec.makeMeasureSpec(1200, MeasureSpec.AT_MOST));
            int tileHeight = ((ViewGroup) grid.getChildAt(0)).getChildAt(0).getMeasuredHeight();
            assertTrue(tileHeight > 0);
            assertTrue(grid.getMeasuredHeight() <= tileHeight + 1);
        });
    }
}
