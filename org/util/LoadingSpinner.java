package org.util;

import javafx.animation.RotateTransition;
import javafx.geometry.Pos;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

/**
 * Utility class to create a circular loading spinner with animated dots.
 * <p>
 * The spinner consists of multiple dots arranged in a circle, which rotates indefinitely to indicate loading or processing.
 */
public class LoadingSpinner {

    /**
     * Creates a spinner with a specified radius, number of dots, and dot size.
     *
     * @param radius the radius of the circle on which the dots are placed
     * @param dotCount the number of dots to display in the spinner
     * @param dotRadius the radius of each dot
     * @return a {@link StackPane} containing the animated spinner
     *
     */
    public static StackPane createSpinner(double radius, int dotCount, double dotRadius) {
        StackPane spinner = new StackPane();
        spinner.setPrefSize(radius * 2 + dotRadius * 2, radius * 2 + dotRadius * 2);
        spinner.setAlignment(Pos.CENTER);

        // Add dots around the circle
        for (int i = 0; i < dotCount; i++) {
            Circle dot = new Circle(dotRadius, Color.web("#d8daaa"));
            double angle = 2 * Math.PI / dotCount * i;
            dot.setTranslateX(radius * Math.cos(angle));
            dot.setTranslateY(radius * Math.sin(angle));
            spinner.getChildren().add(dot);
        }

        // Animate the spinner
        RotateTransition rotate = new RotateTransition(Duration.seconds(1.2), spinner);
        rotate.setByAngle(360);
        rotate.setCycleCount(RotateTransition.INDEFINITE);
        rotate.play();

        return spinner;
    }
}