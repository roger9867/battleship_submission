package org.ui.prestyled_views;

import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.control.Button;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.util.Duration;


/**
 * A pre-styled button UI element with custom font, hover styles, and optional
 * glowing/blinking effect.
 * <p>
 * This button uses the "Counter-Strike" font (loaded from {@code /org/cs_regular.ttf})
 * and provides a consistent dark theme style. The glow effect can be enabled
 * to make the button pulse with a highlighted color.
 */
public class StyledButton extends Button {

    /** Drop shadow used for glow effect */
    private DropShadow glowEffect;

    /** Timeline for controlling glow blinking animation */
    private Timeline glowTimeline;

    /** Path to the font resource */
    private static final String FONT_PATH = "/org/cs_regular.ttf";

    /** Name of the font family */
    private static final String FONT_FAMILY = "Counter-Strike";

    /** Default font size for the button text */
    private static final double FONT_SIZE = 22;

    /**
     * Static initializer: loads the custom font.
     * If the font cannot be loaded, logs an error to standard error.
     */
    static {
        Font font = Font.loadFont(StyledButton.class.getResourceAsStream(FONT_PATH), FONT_SIZE);
        if (font == null) {
            System.err.println("Failed to load Counter-Strike font from: " + FONT_PATH);
        } else {
            System.out.println("Loaded font: " + font.getName());
        }
    }

    /**
     * Creates a new {@code StyledButton} with the specified text.
     *
     * @param text the text displayed on the button
     */
    public StyledButton(String text) {
        super(text);
        this.initStyle();
    }

    /**
     * Initializes the button style, including font, padding, background,
     * and hover effects.
     */
    private void initStyle() {
        String baseStyle = "-fx-background-color: rgba(30, 30, 30, 0.75);" +
                "-fx-border-color: transparent;" +
                "-fx-text-fill: #eeeeee;" +
                "-fx-cursor: hand;" +
                "-fx-padding: 10px 20px;" +
                "-fx-font-size: " + FONT_SIZE + "px;" +
                "-fx-font-family: '" + FONT_FAMILY + "';";

        String hoverStyle = "-fx-background-color: rgba(30, 30, 30, 0.9);" +
                "-fx-border-color: transparent;" +
                "-fx-text-fill: #d8daaa;" +
                "-fx-cursor: hand;" +
                "-fx-padding: 10px 20px;" +
                "-fx-font-size: " + FONT_SIZE + "px;" +
                "-fx-font-family: '" + FONT_FAMILY + "';";

        this.setStyle(baseStyle);

        this.setOnMouseEntered(e -> this.setStyle(hoverStyle));
        this.setOnMouseExited(e -> this.setStyle(baseStyle));
    }

    /**
     * Enables a blinking glow effect on this button. The button will appear to
     * pulse with a highlighted color.
     * <p>
     * If the glow is already enabled, this method does nothing.
     */
    public void enableGlowBlinking() {
        if (glowTimeline != null) return;

        glowEffect = new DropShadow();
        glowEffect.setRadius(20);
        glowEffect.setSpread(0.4);
        glowEffect.setOffsetX(0);
        glowEffect.setOffsetY(0);

        ObjectProperty<Color> glowColor = new SimpleObjectProperty<>(Color.web("#d8daaa00"));
        glowColor.addListener((obs, oldColor, newColor) -> glowEffect.setColor(newColor));

        this.setEffect(glowEffect);

        glowTimeline = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(glowColor, Color.web("#d8daaa00"))),
                new KeyFrame(Duration.seconds(0.8), new KeyValue(glowColor, Color.web("#d8daaaFF"))),
                new KeyFrame(Duration.seconds(1.6), new KeyValue(glowColor, Color.web("#d8daaa00")))
        );
        glowTimeline.setCycleCount(Timeline.INDEFINITE);
        glowTimeline.play();
    }

    /**
     * Disables the blinking glow effect on this button.
     * <p>
     * If the glow is not enabled, this method does nothing.
     */
    public void disableGlowBlinking() {
        if (glowTimeline != null) {
            glowTimeline.stop();
            glowTimeline = null;
        }
        this.setEffect(null);
    }
}
