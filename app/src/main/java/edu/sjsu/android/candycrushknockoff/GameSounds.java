package edu.sjsu.android.candycrushknockoff;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;

/**
 * Short effects for a swipe, a match, a landing, and a win.
 */
public final class GameSounds {

    private final SoundPool pool;
    private final int swipe;
    private final int pop;
    private final int thunk;
    private final int cheer;

    public GameSounds(Context context) {
        AudioAttributes attributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();

        pool = new SoundPool.Builder()
                .setMaxStreams(4)
                .setAudioAttributes(attributes)
                .build();

        Context app = context.getApplicationContext();
        swipe = pool.load(app, R.raw.swipe, 1);
        pop = pool.load(app, R.raw.pop, 1);
        thunk = pool.load(app, R.raw.thunk, 1);
        cheer = pool.load(app, R.raw.cheer, 1);
    }

    public void playSwipe() {
        play(swipe, 0.7f);
    }

    public void playPop() {
        play(pop, 0.85f);
    }

    public void playThunk() {
        play(thunk, 0.8f);
    }

    public void playCheer() {
        play(cheer, 0.95f);
    }

    public void release() {
        pool.release();
    }

    private void play(int sound, float volume) {
        if (sound == 0) {
            return;
        }

        pool.play(sound, volume, volume, 1, 0, 1f);
    }
}
