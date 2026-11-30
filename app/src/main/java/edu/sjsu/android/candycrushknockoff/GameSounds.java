package edu.sjsu.android.candycrushknockoff;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.SoundPool;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

/**
 * Background music plus short effects for a swipe, a match, a landing, and a win.
 * Effects wait until the sample has loaded, so the first swipe is not silent.
 */
public final class GameSounds {

    private final SoundPool pool;
    private final Set<Integer> loaded = new HashSet<>();
    private final int swipe;
    private final int pop;
    private final int thunk;
    private final int cheer;
    private int waitingSound;
    private float waitingVolume;
    private MediaPlayer music;

    public GameSounds(Context context) {
        AudioAttributes effects = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();

        pool = new SoundPool.Builder()
                .setMaxStreams(4)
                .setAudioAttributes(effects)
                .build();

        pool.setOnLoadCompleteListener((soundPool, sampleId, status) -> {
            if (status != 0) {
                return;
            }

            loaded.add(sampleId);

            if (waitingSound == sampleId) {
                soundPool.play(
                        sampleId,
                        waitingVolume,
                        waitingVolume,
                        1,
                        0,
                        1f
                );
                waitingSound = 0;
            }
        });

        Context app = context.getApplicationContext();
        swipe = pool.load(app, R.raw.swipe, 1);
        pop = pool.load(app, R.raw.pop, 1);
        thunk = pool.load(app, R.raw.thunk, 1);
        cheer = pool.load(app, R.raw.cheer, 1);
        music = openMusic(app);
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

    public void startMusic() {
        if (music == null) {
            return;
        }

        if (!music.isPlaying()) {
            music.start();
        }
    }

    public void pauseMusic() {
        if (music != null && music.isPlaying()) {
            music.pause();
        }
    }

    public void release() {
        waitingSound = 0;

        if (music != null) {
            music.release();
            music = null;
        }

        pool.release();
    }

    private void play(int sound, float volume) {
        if (sound == 0) {
            return;
        }

        if (!loaded.contains(sound)) {
            waitingSound = sound;
            waitingVolume = volume;
            return;
        }

        pool.play(sound, volume, volume, 1, 0, 1f);
    }

    private static MediaPlayer openMusic(Context context) {
        MediaPlayer player = new MediaPlayer();
        AssetFileDescriptor musicFile = null;

        try {
            player.setAudioAttributes(new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build());

            musicFile = context.getResources().openRawResourceFd(R.raw.music);
            player.setDataSource(
                    musicFile.getFileDescriptor(),
                    musicFile.getStartOffset(),
                    musicFile.getLength()
            );
            player.setLooping(true);
            player.setVolume(0.45f, 0.45f);
            player.prepare();
            return player;
        } catch (IOException | RuntimeException ignored) {
            player.release();
            return null;
        } finally {
            if (musicFile != null) {
                try {
                    musicFile.close();
                } catch (IOException ignored) {
                    // The player already has the data, or music is off.
                }
            }
        }
    }
}
