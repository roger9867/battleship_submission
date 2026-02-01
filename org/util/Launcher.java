package org.util;

import org.ui.BattleshipApplication;

/**
 * AdditionalLauncher class for the Battleship application.
 */
public class Launcher {

    /**
     * Starts the Battleship game.
     *
     * @param args command-line arguments (not used)
     * @throws Exception if an error occurs during initialization
     */
    public static void main(String[] args) throws Exception {
        BattleshipApplication.preloadJavaFxNatives();
        javafx.application.Application.launch(BattleshipApplication.class, args);
    }
}