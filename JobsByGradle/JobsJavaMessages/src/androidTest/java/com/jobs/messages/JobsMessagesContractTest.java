package com.jobs.messages;

import android.content.Context;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class JobsMessagesContractTest {
    @Test
    public void swipeConfigurationAndPinAreIndependent() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            java.util.List<JobsMessageAction> actions = new java.util.ArrayList<>();
            actions.add(new JobsMessageAction("置顶").onTap(item -> item.byPinned(true)));
            JobsMessageItem item = new JobsMessageItem("id", "title").bySummary("text").bySwipeActions(actions);
            actions.clear();
            assertFalse(item.isPinned());
            item.swipeActions.get(0).callback.accept(item);
            assertTrue(item.isPinned());
            assertEquals("text", item.summary());
            assertTrue(item.bySwipeActions(actions).swipeActions.isEmpty());
        });
    }
}
