package org.ui.prestyled_views;

import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.io.Serializable;

/**
 * Prestyled slider label element.
 */
public class StyledLabel extends Label {

    private static final Color GLOW_COLOR = Color.web("#d8daaa");
    private static final String FONT_PATH = "/org/cs_regular.ttf";
    private static final String FONT_FAMILY = "Counter-Strike";
    private static final double FONT_SIZE = 20;

    static {
        Font font = Font.loadFont(StyledLabel.class.getResourceAsStream(FONT_PATH), FONT_SIZE);
    }

    public StyledLabel() {
        this("");
    }

    public StyledLabel(String text) {
        this(text, FONT_SIZE);
    }

    public StyledLabel(String text, double fontSize) {
        super(text);
        this.setTextFill(GLOW_COLOR);
        this.setStyle(
                "-fx-font-size: " + fontSize + "px;" +
                        "-fx-font-family: '" + FONT_FAMILY + "';" +
                        "-fx-text-fill: #f5f5f5;"
        );
    }
}