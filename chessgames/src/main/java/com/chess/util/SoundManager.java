package com.chess.util;

import javafx.scene.media.AudioClip;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/**
 * Loads, caches, and plays short {@code .mp3} chess sound effects from {@code /com/chess/sounds/}.
 */
public final class SoundManager {
    private static final String SOUNDS_DIR = "/com/chess/sounds/";
    private static final Map<String, AudioClip> CLIP_CACHE = new HashMap<>();
    private static boolean muted = false;

    private SoundManager() {
    }

    public static void playMove() {
        play("move-self.mp3");
    }

    public static void playCapture() {
        play("capture.mp3");
    }

    public static void playCheck() {
        play("move-check.mp3");
    }

    public static void playCheckmate() {
        play("game-end.mp3");
    }

    public static void playCastle() {
        play("castle.mp3");
    }

    public static void playPromote() {
        play("promote.mp3");
    }

    public static void playGameStart() {
        play("game-start.mp3");
    }

    public static void setMuted(boolean mute) {
        muted = mute;
    }

    public static boolean isMuted() {
        return muted;
    }

    private static void play(String fileName) {
        if (muted) {
            return;
        }
        AudioClip clip = CLIP_CACHE.computeIfAbsent(fileName, SoundManager::loadClip);
        if (clip != null) {
            clip.play();
        }
    }

    private static AudioClip loadClip(String fileName) {
        URL url = SoundManager.class.getResource(SOUNDS_DIR + fileName);
        return (url != null) ? new AudioClip(url.toExternalForm()) : null;
    }
}
