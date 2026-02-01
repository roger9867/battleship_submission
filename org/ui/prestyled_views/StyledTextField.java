package org.ui.prestyled_views;

import javafx.scene.control.TextField;
import javafx.scene.text.Font;

/**
 * Prestyled text field class for labels.
 */
public class StyledTextField extends TextField {

    private static final String FONT_PATH = "/org/cs_regular.ttf";
    private static final String FONT_FAMILY = "Counter-Strike";
    private static final double FONT_SIZE = 16;

    public StyledTextField() {

        Font font = Font.loadFont(getClass().getResourceAsStream(FONT_PATH), FONT_SIZE);
        String fontFamily = (font != null) ? font.getFamily() : FONT_FAMILY;

        setStyle(
                "-fx-font-family: '" + fontFamily + "';" +
                        "-fx-font-size: " + FONT_SIZE + "px;" +
                        "-fx-background-color: #383838;" +
                        "-fx-border-color: #555;" +
                        "-fx-border-width: 1px;" +
                        "-fx-border-radius: 6px;" +
                        "-fx-background-radius: 4px;" +
                        "-fx-padding: 0 8px;" +
                        "-fx-text-fill: #f5f5f5;"
        );


        setMinHeight(36);
        setMaxHeight(36);
        setMinWidth(120);
        setMaxWidth(260);

        setFocusTraversable(true);
    }
}
