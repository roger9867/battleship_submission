package org.util;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

/**
 * Defines a music player.
 * <p>
 * Can play music from a ressource string, adjust the volume and stop playing.
 */
public final class MusicPlayer {

    /** The JavaFX MediaPlayer instance used for playback. */
    private static MediaPlayer musicPlayer;

    /** Whether music playback is enabled. */
    private static boolean enabled = true;

    /** Current music volume (0.0 to 1.0). */
    private static double volume = 0.5;

    public MusicPlayer(String resourcePath) {
        this.setVolume(0.05);
        play(resourcePath);
    }

    /**
     * Play music from ressource string.
     */
    public static void play(String resource) {
        stop();

        Media media = new Media(
                MusicPlayer.class.getResource(resource).toExternalForm()
        );

        musicPlayer = new MediaPlayer(media);
        musicPlayer.setCycleCount(MediaPlayer.INDEFINITE);
        applySettings();
        musicPlayer.play();
    }

    /**
     * Stop playing music.
     */
    public static void stop() {
        if (musicPlayer != null) {
            musicPlayer.stop();
            musicPlayer.dispose();
            musicPlayer = null;
        }
    }

    /**
     * Set volume for player.
     */
    public static void setVolume(double value) {
        volume = Math.max(0, Math.min(1, value));
        applySettings();
    }

    /**
     * Applies the current settings (volume and enabled state) to the music player.
     * This method is private because it is only called internally.
     */
    private static void applySettings() {
        if (musicPlayer != null) {
            musicPlayer.setVolume(enabled ? volume : 0);
        }
    }
}
