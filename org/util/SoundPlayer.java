package org.util;

import javafx.scene.media.AudioClip;

/**
 * Defines a music player.
 * <p>
 * Can play stop from a ressource string, adjust the volume.
 */
public final class SoundPlayer {

    /** Whether sound effects are enabled. */
    private static boolean enabled = true;

    /** Current sound effect volume (0.0 to 1.0). */
    private static double volume = 0.05;

    /** Constructs a SoundPlayer. No instance-specific behavior is required. */
    public SoundPlayer() {}

    /**
     * Plays a sound effect from the specified resource path if sound is enabled.
     *
     * @param resource the path to the sound file (e.g., "/org/explosion.wav")
     */
    public static void play(String resource) {
        if (!enabled) return;

        AudioClip clip = new AudioClip(
                SoundPlayer.class.getResource(resource).toExternalForm()
        );
        clip.setVolume(volume);
        clip.play();
    }

    /**
     * Enables or disables sound effects.
     *
     * @param value true to enable, false to disable
     */
    public static void setEnabled(boolean value) {
        enabled = value;
    }

    public static void toggleEnabled() {
        enabled = !enabled;
    }

    /**
     * Set volume for player.
     */
    public static void setVolume(double value) {
        volume = Math.max(0, Math.min(1, value));
    }
}
