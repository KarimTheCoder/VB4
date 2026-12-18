package com.fortitude.shamsulkarim.ieltsfordory.utility;

import android.media.MediaPlayer;

import java.io.IOException;

/**
 * Plays downloaded pronunciation clips with {@link MediaPlayer#prepareAsync()}
 * so a slow or corrupt mp3 cannot freeze the main thread. Each new clip
 * releases the previous player.
 */
public final class PronunciationPlayer {

    private MediaPlayer player;
    private Runnable pendingFinished;

    public void play(String path, Runnable onStarted, Runnable onFinished) {
        Runnable previousFinished = pendingFinished;
        pendingFinished = null;
        releasePlayer();
        if (previousFinished != null) {
            previousFinished.run();
        }

        if (path == null || path.isEmpty()) {
            if (onFinished != null) {
                onFinished.run();
            }
            return;
        }

        MediaPlayer created = new MediaPlayer();
        player = created;
        pendingFinished = onFinished;

        try {
            created.setDataSource(path);
            created.setOnPreparedListener(mp -> {
                if (player != mp) {
                    return;
                }
                try {
                    mp.start();
                    if (onStarted != null) {
                        onStarted.run();
                    }
                } catch (RuntimeException ignored) {
                    finish(mp);
                }
            });
            created.setOnCompletionListener(this::finish);
            created.setOnErrorListener((mp, what, extra) -> {
                finish(mp);
                return true;
            });
            created.prepareAsync();
        } catch (IOException | RuntimeException ignored) {
            finish(created);
        }
    }

    public void release() {
        pendingFinished = null;
        releasePlayer();
    }

    private void finish(MediaPlayer mp) {
        if (player != mp) {
            return;
        }
        Runnable done = pendingFinished;
        pendingFinished = null;
        releasePlayer();
        if (done != null) {
            done.run();
        }
    }

    private void releasePlayer() {
        MediaPlayer current = player;
        player = null;
        if (current == null) {
            return;
        }

        try {
            current.setOnPreparedListener(null);
            current.setOnCompletionListener(null);
            current.setOnErrorListener(null);
            current.release();
        } catch (RuntimeException ignored) {
        }
    }
}
