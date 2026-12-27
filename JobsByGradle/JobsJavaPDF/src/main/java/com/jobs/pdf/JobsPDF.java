package com.jobs.pdf;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.pdf.PdfDocument;
import android.graphics.pdf.PdfRenderer;
import android.os.ParcelFileDescriptor;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/** Close the book when leaving the page. Drawing uses one-based numbers, reading uses zero-based indices. */
public final class JobsPDF implements AutoCloseable {
    public interface Painter {
        void draw(Canvas canvas, int pageNumber);
    }

    private final PdfRenderer renderer;

    private JobsPDF(PdfRenderer renderer) {
        this.renderer = renderer;
    }

    public static JobsPDF open(File file) throws IOException {
        ParcelFileDescriptor descriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY);
        try {
            return new JobsPDF(new PdfRenderer(descriptor));
        } catch (IOException | RuntimeException error) {
            descriptor.close();
            throw error;
        }
    }

    public static JobsPDF create(File cache, int width, int height, int pages, Painter painter) throws IOException {
        if (width <= 0 || height <= 0 || pages <= 0) throw new IllegalArgumentException("Invalid page geometry");
        File file = File.createTempFile("jobs-", ".pdf", cache);
        try {
            PdfDocument book = new PdfDocument();
            try (FileOutputStream out = new FileOutputStream(file)) {
                for (int i = 1; i <= pages; i++) {
                    PdfDocument.Page page = book.startPage(new PdfDocument.PageInfo.Builder(width, height, i).create());
                    try {
                        painter.draw(page.getCanvas(), i);
                    } finally {
                        book.finishPage(page);
                    }
                }
                book.writeTo(out);
            } finally {
                book.close();
            }
            return open(file);
        } finally {
            // The renderer owns the open descriptor after unlinking the private scratch file.
            file.delete();
        }
    }

    public int getPageCount() {
        return renderer.getPageCount();
    }

    public Bitmap render(int index, int scale) {
        if (index < 0 || index >= getPageCount() || scale <= 0) throw new IllegalArgumentException("Invalid page or scale");
        try (PdfRenderer.Page page = renderer.openPage(index)) {
            int width = Math.multiplyExact(page.getWidth(), scale);
            int height = Math.multiplyExact(page.getHeight(), scale);
            if ((long) width * height > 16_000_000L) throw new IllegalArgumentException("Page too large");
            Bitmap image = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
            image.eraseColor(Color.WHITE);
            page.render(image, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
            return image;
        }
    }

    @Override public void close() {
        renderer.close();
    }
}
