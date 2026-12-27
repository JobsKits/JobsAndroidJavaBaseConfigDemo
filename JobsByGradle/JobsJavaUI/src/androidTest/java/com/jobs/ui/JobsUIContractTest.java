package com.jobs.ui;

import android.content.Context;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class JobsUIContractTest {
    @Test
    public void usesHostPaletteDensityAndTranslation() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            JobsUiStyle style = new JobsUiStyle(-1, 0xff222222, 0xff888888, 0xffaaaaaa, 0xff336699, -1, 0xffbb0000, key -> "·" + key);
            assertEquals("·登录", style.text("登录"));
            assertEquals(Math.round(8 * context.getResources().getDisplayMetrics().density), JobsUiStyle.dp(context, 8));
            assertEquals(style.surface, style.background(context, style.surface, style.border, 5).getColor().getDefaultColor());
        });
    }
}
