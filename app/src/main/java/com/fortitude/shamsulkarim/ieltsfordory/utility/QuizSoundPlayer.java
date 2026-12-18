package com.fortitude.shamsulkarim.ieltsfordory.utility;

import android.content.Context;
import android.media.MediaPlayer;

/**
 * Plays short quiz and finished-screen clips without crashing when
 * {@link MediaPlayer#create(Context, int)} returns null, and releases each
 * player after playback so sessions do not leak native audio resources.
 */
public final class QuizSoundPlayer {

    private MediaPlayer player;

    public void play(Context context, int resId, boolean soundOn) {
        if (!soundOn || context == null) {
            return;
        }

        release();

        MediaPlayer created;
        try {
            created = MediaPlayer.create(context, resId);
        } catch (RuntimeException ignored) {
            return;
        }

        if (created == null) {
            return;
        }

        player = created;
        player.setOnCompletionListener(mp -> release());
        player.setOnErrorListener((mp, what, extra) -> {
            release();
            return true;
        });

        try {
            player.start();
        } catch (IllegalStateException ignored) {
            release();
        }
    }

    public void release() {
        MediaPlayer current = player;
        player = null;
        if (current == null) {
            return;
        }

        try {
            current.setOnCompletionListener(null);
            current.setOnErrorListener(null);
            current.release();
        } catch (RuntimeException ignored) {
        }
    }
}
