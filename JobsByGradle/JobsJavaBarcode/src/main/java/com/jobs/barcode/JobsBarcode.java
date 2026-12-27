package com.jobs.barcode;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import java.util.EnumMap;
import java.util.Objects;

public final class JobsBarcode {
    public enum Format { QR, QR_MARKED, CODE_128 }

    private JobsBarcode() { }

    /** 生成可直接显示的位图，空内容或无法编码时抛出 IllegalArgumentException。 */
    public static Bitmap render(String value, Format format) {
        Pixels image = encode(value, format);
        Bitmap bitmap = Bitmap.createBitmap(image.width, image.height, Bitmap.Config.ARGB_8888);
        bitmap.setPixels(image.colors, 0, image.width, 0, 0, image.width, image.height);
        if (format == Format.QR_MARKED) drawMark(bitmap);
        return bitmap;
    }

    static final class Pixels {
        final int width;
        final int height;
        final int[] colors;

        Pixels(BitMatrix matrix) {
            width = matrix.getWidth();
            height = matrix.getHeight();
            colors = new int[width * height];
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    colors[y * width + x] = matrix.get(x, y) ? 0xff000000 : 0xffffffff;
                }
            }
        }
    }

    static Pixels encode(String value, Format format) {
        Objects.requireNonNull(format);
        if (value.isEmpty()) throw new IllegalArgumentException("Empty barcode content");
        boolean qr = format != Format.CODE_128;
        EnumMap<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
        hints.put(EncodeHintType.MARGIN, qr ? 4 : 20);
        if (qr) {
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.ERROR_CORRECTION,
                    format == Format.QR_MARKED ? ErrorCorrectionLevel.H : ErrorCorrectionLevel.M);
        }
        try {
            return new Pixels(new MultiFormatWriter().encode(value,
                    qr ? BarcodeFormat.QR_CODE : BarcodeFormat.CODE_128,
                    qr ? 360 : 520, qr ? 360 : 164, hints));
        } catch (WriterException error) {
            throw new IllegalArgumentException("Cannot encode " + format, error);
        }
    }

    private static void drawMark(Bitmap bitmap) {
        Canvas canvas = new Canvas(bitmap);
        Paint brush = new Paint(Paint.ANTI_ALIAS_FLAG);
        float center = bitmap.getWidth() / 2f;
        brush.setColor(Color.WHITE);
        canvas.drawCircle(center, center, 32, brush);
        brush.setColor(0xff1864bd);
        canvas.drawCircle(center, center, 26, brush);
        brush.setColor(Color.WHITE);
        brush.setTextAlign(Paint.Align.CENTER);
        brush.setTextSize(38);
        canvas.drawText("J", center, center + 13, brush);
    }
}
