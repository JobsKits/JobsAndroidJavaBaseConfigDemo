package com.jobs.barcode;

import com.google.zxing.BinaryBitmap;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.RGBLuminanceSource;
import com.google.zxing.common.HybridBinarizer;
import com.jobs.barcode.JobsBarcode.Format;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

public class JobsBarcodeTest {
    @Test public void qrRoundTripsUtf8() throws Exception {
        roundTrip("Jobs · 二维码", Format.QR);
    }

    @Test public void markedQrToleratesCoveredCenter() throws Exception {
        roundTrip("https://www.google.com", Format.QR_MARKED);
    }

    @Test public void code128RoundTrips() throws Exception {
        roundTrip("JOBS-2025-10-18", Format.CODE_128);
    }

    @Test public void rejectsInvalidValues() {
        assertThrows(IllegalArgumentException.class, () -> JobsBarcode.encode("", Format.QR));
        assertThrows(IllegalArgumentException.class, () -> JobsBarcode.encode("中文", Format.CODE_128));
    }

    private void roundTrip(String text, Format format) throws Exception {
        JobsBarcode.Pixels image = JobsBarcode.encode(text, format);
        assertEquals(format == Format.CODE_128 ? 520 : 360, image.width);
        assertEquals(format == Format.CODE_128 ? 164 : 360, image.height);
        if (format == Format.QR_MARKED) {
            // 在 JVM 测试中用实心遮罩覆盖中心标识区域，避开对 Android Canvas 的依赖。
            for (int y = -32; y <= 32; y++) {
                for (int x = -32; x <= 32; x++) {
                    if (x * x + y * y <= 32 * 32) {
                        image.colors[(180 + y) * image.width + 180 + x] = 0xffffffff;
                    }
                }
            }
        }
        RGBLuminanceSource source = new RGBLuminanceSource(image.width, image.height, image.colors);
        BinaryBitmap binary = new BinaryBitmap(new HybridBinarizer(source));
        assertEquals(text, new MultiFormatReader().decode(binary).getText());
    }
}
