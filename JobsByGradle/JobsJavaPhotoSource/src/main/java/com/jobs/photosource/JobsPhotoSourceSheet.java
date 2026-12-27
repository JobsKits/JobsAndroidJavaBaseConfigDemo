package com.jobs.photosource;

import android.app.Activity;
import android.app.Dialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.Button;
import android.widget.LinearLayout;

public final class JobsPhotoSourceSheet {
    private JobsPhotoSourceSheet() { }

    public static void show(Activity host, int surface, int text, String albumTitle, String cameraTitle,
                            String cancelTitle, Runnable onAlbum, Runnable onCamera) {
        if (host.isFinishing() || host.isDestroyed()) {
            return;
        }
        Dialog dialog = new Dialog(host);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout panel = new LinearLayout(host);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(host, 12), 0, dp(host, 12), dp(host, 10));
        LinearLayout options = new LinearLayout(host);
        options.setOrientation(LinearLayout.VERTICAL);
        options.setBackground(shape(host, surface, 16));
        options.setClipToOutline(true);
        options.addView(action(host, albumTitle, android.R.drawable.ic_menu_gallery, text, () -> {
            dialog.dismiss();
            onAlbum.run();
        }));
        options.addView(action(host, cameraTitle, android.R.drawable.ic_menu_camera, text, () -> {
            dialog.dismiss();
            onCamera.run();
        }));
        panel.addView(options, new LinearLayout.LayoutParams(-1, -2));
        Button cancel = action(host, cancelTitle, 0, Color.WHITE, dialog::dismiss);
        cancel.setBackground(new RippleDrawable(ColorStateList.valueOf(0x36ffffff),
                shape(host, 0xffb61f30, 16), null));
        LinearLayout.LayoutParams cancelLayout = new LinearLayout.LayoutParams(-1, -2);
        cancelLayout.topMargin = dp(host, 10);
        panel.addView(cancel, cancelLayout);
        dialog.setContentView(panel);
        Window window = dialog.getWindow();
        if (window == null) {
            return;
        }
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        window.setGravity(Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        window.setWindowAnimations(android.R.style.Animation_InputMethod);
        dialog.setCanceledOnTouchOutside(true);
        dialog.show();
        // Theme changes can replace the page without detaching the Activity window.
        ViewGroup content = host.findViewById(android.R.id.content);
        View page = content != null && content.getChildCount() > 0
                ? content.getChildAt(0) : host.getWindow().getDecorView();
        View.OnAttachStateChangeListener listener = new View.OnAttachStateChangeListener() {
            @Override public void onViewAttachedToWindow(View view) { }

            @Override public void onViewDetachedFromWindow(View view) {
                view.removeOnAttachStateChangeListener(this);
                dialog.dismiss();
            }
        };
        page.addOnAttachStateChangeListener(listener);
        dialog.setOnDismissListener(ignored -> page.removeOnAttachStateChangeListener(listener));
        int width = Math.min(host.getResources().getDisplayMetrics().widthPixels, dp(host, 544));
        window.setLayout(width, -2);
    }

    private static Button action(Activity host, String title, int icon, int text, Runnable action) {
        Button button = new Button(host);
        button.setText(title);
        button.setTextColor(text);
        button.setAllCaps(false);
        button.setMinHeight(dp(host, 52));
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(0x24000000), null,
                new ColorDrawable(Color.WHITE)));
        if (icon != 0) {
            button.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            button.setCompoundDrawablesRelativeWithIntrinsicBounds(icon, 0, 0, 0);
            button.setCompoundDrawableTintList(ColorStateList.valueOf(text));
            button.setCompoundDrawablePadding(dp(host, 12));
        }
        button.setPaddingRelative(dp(host, 20), dp(host, 8), dp(host, 20), dp(host, 8));
        button.setLayoutParams(new LinearLayout.LayoutParams(-1, -2));
        button.setOnClickListener(view -> action.run());
        return button;
    }

    private static GradientDrawable shape(Activity host, int color, int cornerRadius) {
        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(dp(host, cornerRadius));
        return shape;
    }

    private static int dp(Activity host, int points) {
        return Math.round(points * host.getResources().getDisplayMetrics().density);
    }
}
