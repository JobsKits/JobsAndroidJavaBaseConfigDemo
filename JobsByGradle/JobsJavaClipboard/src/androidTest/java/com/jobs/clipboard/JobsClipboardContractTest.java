package com.jobs.clipboard;

import android.content.Context;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class JobsClipboardContractTest {
    @Test
    public void missingServiceReturnsNoText() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            Context missing = new android.content.ContextWrapper(context) {
                @Override public Object getSystemService(String name) { return null; }
            };
            assertNull(JobsClipboard.read(missing));
            assertFalse(JobsClipboard.copy(missing, "test", "private"));
        });
    }
}
