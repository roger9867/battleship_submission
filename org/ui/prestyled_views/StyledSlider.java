package org.ui.prestyled_views;

import javafx.application.Platform;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.util.Duration;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;

import java.io.Serializable;

/**
 * Prestyled slider ui element class.
 */
public class StyledSlider extends Slider {

    private static final String FONT_PATH = "/org/cs_regular.ttf";
    private static final String FONT_FAMILY = "Counter-Strike"; // Must match actual font name
    private static final double FONT_SIZE = 18;

    private final DropShadow thumbGlow = new DropShadow();
    private Timeline glowTimeline;

    static {
        Font font = Font.loadFont(StyledSlider.class.getResourceAsStream(FONT_PATH), FONT_SIZE);
        if (font == null) {
            System.err.println("Failed to load font from " + FONT_PATH);
        } else {
            System.out.println("Loaded font: " + font.getName());
        }
    }

    public StyledSlider() {
        super();
        setupStyle();
        enableThumbGlow();

        this.skinProperty().addListener((obs, oldSkin, newSkin) -> {
            if (newSkin != null) {
                Platform.runLater(this::styleTickLabels);

                this.lookupAll(".thumb").forEach(node -> node.setEffect(thumbGlow));
            }
        });
    }

    private void setupStyle() {
        this.setShowTickMarks(true);
        this.setShowTickLabels(true);
        this.setMajorTickUnit(25);
        this.setMinorTickCount(4);
        this.setBlockIncrement(1);
        this.setSnapToTicks(false);

        // Basic slider styling
        this.setStyle(
                "-fx-font-family: '" + FONT_FAMILY + "';" +
                        "-fx-font-size: " + FONT_SIZE + "px;" +
                        "-fx-text-fill: #d8daaa;"
        );
    }

    private void styleTickLabels() {

        this.lookupAll(".axis .tick-label").forEach(node -> {
            if (node instanceof Label) {
                Label label = (Label) node;
                try {
                    double val = Double.parseDouble(label.getText());
                    if (val % getMajorTickUnit() == 0) {
                        label.setTextFill(Color.web("#d8daaa"));
                    } else {
                        label.setTextFill(Color.web("#dddddd"));
                    }
                    label.setStyle("-fx-font-family: '" + FONT_FAMILY + "'; -fx-font-size: " + FONT_SIZE + "px;");
                } catch (NumberFormatException e) {
                }
            }
        });
    }

    private void enableThumbGlow() {
        thumbGlow.setRadius(12);
        thumbGlow.setSpread(0.5);
        thumbGlow.setColor(Color.web("#d8daaa00"));

        ObjectProperty<Color> glowColor = new SimpleObjectProperty<>(Color.web("#d8daaa00"));
        glowColor.addListener((obs, old, newColor) -> thumbGlow.setColor(newColor));

        glowTimeline = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(glowColor, Color.web("#d8daaa00"))),
                new KeyFrame(Duration.seconds(0.8), new KeyValue(glowColor, Color.web("#d8daaa"))),
                new KeyFrame(Duration.seconds(1.6), new KeyValue(glowColor, Color.web("#d8daaa00")))
        );
        glowTimeline.setCycleCount(Timeline.INDEFINITE);
        glowTimeline.play();
    }

    public void disableSliderCompletely() {
        if (glowTimeline != null) {
            glowTimeline.stop();
            glowTimeline = null;
        }
        if (thumbGlow != null) thumbGlow.setColor(Color.TRANSPARENT);
    }
}
