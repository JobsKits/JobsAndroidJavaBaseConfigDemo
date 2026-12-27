package com.jobs.pdf;

import android.content.Context;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;

@RunWith(AndroidJUnit4.class)
public class JobsPDFContractTest {
    @Test
    public void rendersBothPagesRejectsInvalidIndex() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        try (JobsPDF book = JobsPDF.create(context.getCacheDir(), 80, 100, 2, (canvas, n) ->
                canvas.drawColor(n == 1 ? android.graphics.Color.RED : android.graphics.Color.BLUE))) {
            assertEquals(2, book.getPageCount());
            assertEquals(160, book.render(0, 2).getWidth());
            assertEquals(android.graphics.Color.BLUE, book.render(1, 1).getPixel(20, 20));
            assertThrows(IllegalArgumentException.class, () -> book.render(2, 1));
        }
    }
}
