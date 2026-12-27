package com.jobs.ui;

import android.media.AudioAttributes;
import android.media.SoundPool;
import android.view.HapticFeedbackConstants;
import android.view.View;

public final class JobsFeedback {
    private SoundPool pool;
    private int sample;
    private boolean loaded;

    public void attach(View view) {
        if (pool != null) return;
        pool = new SoundPool.Builder().setMaxStreams(1).setAudioAttributes(
                new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build();
        pool.setOnLoadCompleteListener((sender, id, status) -> {
            if (sender == pool && id == sample) loaded = status == 0;
        });
        sample = pool.load(view.getContext(), R.raw.jobs_feedback_whoosh, 1);
    }

    public void play(View view) {
        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        if (loaded && pool != null) {
            pool.play(sample, 0.45f, 0.45f, 1, 0, 1f);
        }
    }

    public void detach() {
        if (pool != null) pool.release();
        pool = null;
        loaded = false;
    }
}
