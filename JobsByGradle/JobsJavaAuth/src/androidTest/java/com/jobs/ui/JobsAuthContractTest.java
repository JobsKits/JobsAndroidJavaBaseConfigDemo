package com.jobs.ui;

import android.content.Context;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class JobsAuthContractTest {
    @Test
    public void modeChangesPreserveTheHostAndDoNotSubmit() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        InstrumentationRegistry.getInstrumentation().runOnMainSync(() -> {
            JobsUiStyle style = new JobsUiStyle(-1, 0xff222222, 0xff888888, 0xffaaaaaa, 0xff336699, -1, 0xffbb0000, key -> "·" + key);
            JobsAuthCard form = new JobsAuthCard(context, style, 6, new JobsAuthCard.Host() {
                public java.util.List<String> usernameSuggestions(String key) { return java.util.Collections.emptyList(); }
                public void submit(JobsAuthCard.Submission data, JobsAuthCard.Feedback result) { fail("Unexpected submit"); }
            });
            form.setUsername("Jobs");
            form.setMode(JobsAuthCard.Mode.REGISTER);
            assertEquals("·新用户注册", ((android.widget.TextView) form.getChildAt(0)).getText().toString());
            form.setMode(JobsAuthCard.Mode.RECOVERY);
            assertEquals("·找回密码", ((android.widget.TextView) form.getChildAt(0)).getText().toString());
            form.setMode(JobsAuthCard.Mode.LOGIN);
            assertEquals("·登录", ((android.widget.TextView) form.getChildAt(0)).getText().toString());
        });
    }
}
