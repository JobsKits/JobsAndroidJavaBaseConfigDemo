package com.jobs.ui;

import android.content.Context;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class JobsAvatarContractTest {
    @Test
    public void videoSuspendsAutomaticPaging() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            JobsUiStyle style = new JobsUiStyle(-1, 0xff222222, 0xff888888, 0xffaaaaaa, 0xff336699, -1, 0xffbb0000, key -> "·" + key);
            JobsAvatarHistoryView view = new JobsAvatarHistoryView(context, style);
            view.setActive(false);
            assertFalse(view.isExpanded());
            JobsAvatarHistoryView.Media photo = JobsAvatarHistoryView.Media.photo(
                    android.graphics.Bitmap.createBitmap(2, 2, android.graphics.Bitmap.Config.ARGB_8888));
            view.setMedia(java.util.Arrays.asList(photo, photo));
            assertTrue(view.isAutoPagingAllowed());
            view.setAutoPagingEnabled(false);
            assertFalse(view.isAutoPagingAllowed());
            view.setAutoPagingEnabled(true);
            view.setMedia(java.util.Arrays.asList(photo, new JobsAvatarHistoryView.Media(android.net.Uri.EMPTY, true, 0)));
            assertFalse(view.isAutoPagingAllowed());
        });
    }
}
