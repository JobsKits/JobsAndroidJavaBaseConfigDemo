package com.jobs.androidjava.shell;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.widget.ImageView;

/** Native leading icons for catalog rows, keyed by the reference catalog's symbol names. */
public final class CatalogIcon extends ImageView {
    private final String symbol;
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();

    public CatalogIcon(Context context, String symbol, int color) {
        super(context);
        this.symbol = symbol;
        stroke.setColor(color);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(1.55f);
        stroke.setStrokeCap(Paint.Cap.ROUND);
        stroke.setStrokeJoin(Paint.Join.ROUND);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        int resource = android.R.drawable.ic_menu_view;
        if (symbol.startsWith("person")) resource = android.R.drawable.ic_menu_myplaces;
        else if (symbol.contains("text") || symbol.contains("doc")) resource = android.R.drawable.ic_menu_agenda;
        else if (symbol.contains("photo") || symbol.contains("camera")) resource = android.R.drawable.ic_menu_camera;
        else if (symbol.contains("clock") || symbol.contains("timer")) resource = android.R.drawable.ic_lock_idle_alarm;
        else if (symbol.contains("network") || symbol.contains("antenna")) resource = android.R.drawable.ic_menu_share;
        else if (symbol.contains("arrow")) resource = android.R.drawable.ic_menu_rotate;
        else if (symbol.contains("location") || symbol.contains("map")) resource = android.R.drawable.ic_menu_mylocation;
        else if (symbol.contains("play") || symbol.contains("video")) resource = android.R.drawable.ic_media_play;
        else if (symbol.contains("paint") || symbol.contains("pencil")) resource = android.R.drawable.ic_menu_edit;
        else if (symbol.contains("folder") || symbol.contains("rectangle")) resource = android.R.drawable.ic_menu_sort_by_size;
        else if (symbol.contains("magnifyingglass")) resource = android.R.drawable.ic_menu_search;
        setImageResource(resource);
        setColorFilter(color);
        setScaleType(ScaleType.FIT_CENTER);
    }

    @Override protected void onDraw(Canvas canvas) {
        canvas.save();
        canvas.scale(getWidth() / 24f, getHeight() / 24f);
        switch (symbol) {
            case "iphone" -> {
                canvas.drawRoundRect(6, 2, 18, 22, 2.5f, 2.5f, stroke);
                canvas.drawLine(10, 19, 14, 19, stroke);
            }
            case "person.2" -> {
                canvas.drawCircle(9, 7, 3, stroke);
                canvas.drawCircle(17, 8, 2.5f, stroke);
                canvas.drawArc(2, 12, 16, 24, 180, 180, false, stroke);
                canvas.drawArc(13, 13, 23, 23, 235, 125, false, stroke);
            }
            case "square.grid.2x2" -> {
                canvas.drawRoundRect(3, 3, 10, 10, 1.4f, 1.4f, stroke);
                canvas.drawRoundRect(14, 3, 21, 10, 1.4f, 1.4f, stroke);
                canvas.drawRoundRect(3, 14, 10, 21, 1.4f, 1.4f, stroke);
                canvas.drawRoundRect(14, 14, 21, 21, 1.4f, 1.4f, stroke);
            }
            case "lock.shield" -> {
                path.reset();
                path.moveTo(12, 2);
                path.lineTo(20, 5);
                path.cubicTo(20, 13, 18, 18, 12, 22);
                path.cubicTo(6, 18, 4, 13, 4, 5);
                path.close();
                canvas.drawPath(path, stroke);
                canvas.drawRoundRect(9, 10, 15, 16, 1, 1, stroke);
                canvas.drawArc(10, 6, 14, 11, 180, 180, false, stroke);
            }
            case "safari" -> {
                canvas.drawCircle(12, 12, 9, stroke);
                path.reset();
                path.moveTo(7, 17);
                path.lineTo(10, 10);
                path.lineTo(17, 7);
                path.lineTo(14, 14);
                path.close();
                canvas.drawPath(path, stroke);
            }
            default -> {
                if (symbol.startsWith("cylinder") || symbol.equals("externaldrive") || symbol.equals("shippingbox")) {
                    canvas.drawOval(4, 3, 20, 10, stroke);
                    canvas.drawLine(4, 6.5f, 4, 17, stroke);
                    canvas.drawLine(20, 6.5f, 20, 17, stroke);
                    canvas.drawArc(4, 10, 20, 17, 0, 180, false, stroke);
                    canvas.drawArc(4, 13, 20, 21, 0, 180, false, stroke);
                } else {
                    canvas.restore();
                    super.onDraw(canvas);
                    return;
                }
            }
        }
        canvas.restore();
    }
}
