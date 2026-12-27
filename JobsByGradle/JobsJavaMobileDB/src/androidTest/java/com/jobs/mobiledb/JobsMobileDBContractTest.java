package com.jobs.mobiledb;

import android.content.Context;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class JobsMobileDBContractTest {
    @Test
    public void reopensAndAcknowledgesTheSameOfflineMessage() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        java.io.File dir = java.nio.file.Files.createTempDirectory(context.getCacheDir().toPath(), "queue").toFile();
        for (String action : new String[]{"seed", "send", "reopen", "ack"}) {
            org.json.JSONObject reply = Demo.execute(dir, "A", action, 0);
            assertTrue(reply.toString(), reply.getBoolean("ok") && reply.getBoolean("verified"));
        }
        assertThrows(IllegalArgumentException.class,
                () -> new JobsMobileDB(new java.io.File("relative"), new org.json.JSONObject()));
    }
}
