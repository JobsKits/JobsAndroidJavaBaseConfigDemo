package com.jobs.clipboard;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;

/** Read only on a user gesture. Never retain the Activity or clipboard contents. */
public final class JobsClipboard {
    private JobsClipboard() {}

    public static boolean copy(Context context, String label, CharSequence text) {
        ClipboardManager service = context.getSystemService(ClipboardManager.class);
        if (service == null) return false;
        try {
            service.setPrimaryClip(ClipData.newPlainText(label, text.toString()));
            return true;
        } catch (SecurityException denied) {
            return false;
        }
    }

    public static CharSequence read(Context context) {
        ClipboardManager service = context.getSystemService(ClipboardManager.class);
        try {
            ClipData clip = service == null ? null : service.getPrimaryClip();
            return clip == null || clip.getItemCount() == 0 ? null : clip.getItemAt(0).coerceToText(context);
        } catch (SecurityException denied) {
            return null;
        }
    }
}
