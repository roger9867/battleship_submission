package org.ui;


import lombok.Getter;
import lombok.Setter;
import org.constants.GameMode;
import org.core.GameController;
import org.ui.cycled_windows.*;
import org.util.MusicPlayer;
import org.util.SoundPlayer;


/**
 * Central controller for all windows and views in the Battleship application.
 * <p>
 * Provides access to all main windows, selection windows, and game windows.
 * Handles music and sound effects, game controller management, and navigation between windows.
 */
public class CycledWindowController {

    /** Main music player for background music. */
    private static final MusicPlayer musicPlayerMain = new MusicPlayer("/org/das_boot_slow.mp3");

    /** Sound effects player. */
    private static SoundPlayer musicPlayerSounds = new SoundPlayer();

    /** Main menu window instance. */
    public static MainMenuWindow mainMenu = new MainMenuWindow("mainmenu");

    /** Singleplayer selection window. */
    public static SinglePlayerSelectWindow singlePlayerSelect = new SinglePlayerSelectWindow("singleplayerselect", "/org/shipgrey.jpeg");

    /** Multiplayer selection window. */
    public static MultiPlayerSelectWindow multiPlayerSelect = new MultiPlayerSelectWindow("multiplayerselect", "/org/shipgrey2_1.png");

    /** Singleplayer game window. */
    public static SinglePlayerWindow singlePlayer =  new SinglePlayerWindow("singleplayer");

    /** Player choice window, used in both singleplayer and multiplayer. */
    public static ChoiceWindow playerChoice;

    /** Multiplayer game window. */
    public static MultiPlayerWindow multiPlayer = new MultiPlayerWindow("multiplayer");

    /** Multiplayer start window. */
    public static MultiplayerStartWindow multiplayerStart = new MultiplayerStartWindow("multiplayerstart");

    /** Active game controller. */
    @Getter
    @Setter
    public static GameController gameController;

    /** Currently active game mode. */
    public static GameMode activeGameMode = GameMode.NONE;

    /** Flag to enable or disable music globally. */
    static boolean musicEnabled = true;

    /** Flag to enable or disable sound effects globally. */
    static boolean soundsEnabled = true;

    /**
     * Resets the current game controller.
     */
    public static void resetGameController() {
        gameController = null;
    }

    /**
     * Initializes window navigation by linking all relevant windows.
     */
    public CycledWindowController() {
        setUpNavigation();
    }

    /**
     * Starts the main menu music at a lower volume.
     */
    public static void startMenuMusic() {
        if (!musicEnabled || musicPlayerMain == null) return;
        musicPlayerMain.setVolume(0.05);
        musicPlayerMain.play("/org/das_boot_slow.mp3");
    }

    /**
     * Starts the battle music for gameplay at lower volume.
     */
    public static void startBattleMusic() {
        if (!musicEnabled || musicPlayerMain == null) return;
        musicPlayerMain.setVolume(0.02);
        musicPlayerMain.play("/org/boss_music_1.mp3");
    }

    /**
     * Starts the victory music.
     */
    public static void startVictoryMusic() {
        if (!musicEnabled || musicPlayerMain == null) return;
        musicPlayerMain.setVolume(0.05);
        musicPlayerMain.play("/org/victory.mp3");
    }

    /**
     * Starts the defeat music.
     */
    public static void startDefeatMusic() {
        if (!musicEnabled || musicPlayerMain == null) return;
        musicPlayerMain.setVolume(0.05);
        musicPlayerMain.play("/org/defeat.mp3");
    }

    /**
     * Plays the "no place" sound effect for invalid ship placement.
     */
    public static void noPlaceSound() {
        if (!soundsEnabled || musicPlayerSounds == null) return;
        musicPlayerSounds.setVolume(0.6);
        musicPlayerSounds.play("/org/noplace.mp3");
    }

    /**
     * Plays the sound effect when a ship is placed.
     */
    public static void dropSound() {
        if (soundsEnabled) {
            musicPlayerSounds.play("/org/place_ship.mp3");
        }
    }

    /**
     * Plays a button click sound effect.
     */
    public static void clickSound() {
        if (soundsEnabled) {
            musicPlayerSounds.setVolume(0.05);
            musicPlayerSounds.play("/org/click_button_trimmed.mp3");
        }
    }

    /**
     * Plays a splash sound effect when a shot hits water.
     */
    public static void splashSound() {
        if (soundsEnabled) {
            musicPlayerSounds.setVolume(0.15);
            musicPlayerSounds.play("/org/SPASH-1_trimmed_2.mp3");
            musicPlayerSounds.setVolume(0.2);
        }
    }

    /**
     * Plays an explosion sound effect for a ship hit.
     */
    public static void explosionSound() {
        if (soundsEnabled) {
            musicPlayerSounds.setVolume(0.05);
            musicPlayerSounds.play("/org/explosion_trimmed.mp3");
        }
    }

    /**
     * Plays a destruction sound effect when a ship is destroyed.
     */
    public static void destructionSound() {
        if (soundsEnabled) {
            musicPlayerSounds.setVolume(0.05);
            musicPlayerSounds.play("/org/explosion_long_trimmed.mp3");
        }
    }

    /**
     * Toggles sound effects on/off.
     *
     * @return true if sounds are now enabled, false otherwise
     */
    public static boolean toggleSoundEnable() {
        soundsEnabled = !soundsEnabled;
        if (!soundsEnabled && musicPlayerSounds != null) {
            musicPlayerSounds.setVolume(0);
        }
        return soundsEnabled;
    }

    /**
     * Toggles background music on/off.
     *
     * @return true if music is now enabled, false otherwise
     */
    public static boolean toggleMusicEnable() {
        if (musicPlayerMain == null) return false;
        musicEnabled = !musicEnabled;
        if (musicEnabled) {
            musicPlayerMain.setVolume(0.05);
        } else {
            musicPlayerMain.setVolume(0);
        }
        return musicEnabled;
    }

    /**
     * Sets up navigation between all main windows in the application.
     */
    public static void setUpNavigation() {
        singlePlayerSelect.addView(mainMenu, "mainmenu");
        mainMenu.addView(singlePlayerSelect, "singleplayerselect");
        mainMenu.addView(multiPlayerSelect, "multiplayerstart");
        singlePlayerSelect.addView(singlePlayer, "singleplayer");
        singlePlayer.addView(playerChoice, "playerchoice");
    }

    /**
     * Refreshes the singleplayer game window.
     */
    public static void refreshSinglePlayer() {
        singlePlayer = singlePlayer.createFresh();
        singlePlayerSelect.addView(singlePlayer, "singleplayer");
    }

    /**
     * Refreshes the singleplayer choice window.
     */
    public static void refreshSinglePlayerChoice() {
        playerChoice = playerChoice.createFresh();
        singlePlayer.addView(playerChoice, "singleplayerchoice");
    }

    /**
     * Refreshes the multiplayer game window.
     */
    public static void refreshMultiPlayer() {
        multiPlayer = multiPlayer.createFresh();
        multiPlayerSelect.addView(multiPlayer, "multiplayer");
    }

    /**
     * Refreshes the multiplayer choice window.
     */
    public static void refreshMultiPlayerChoice() {
        playerChoice = playerChoice.createFresh();
        multiPlayer.addView(playerChoice, "multiplayerchoice");
    }
}

