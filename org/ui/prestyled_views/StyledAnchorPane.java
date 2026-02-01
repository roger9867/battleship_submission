package org.ui.prestyled_views;

import javafx.scene.layout.AnchorPane;

/**
 * A prestyled {@link AnchorPane} with consistent background, border, and padding.
 * <p>
 * This pane is intended for use in your Battleship UI to provide a uniform look
 * for anchored content. The styling includes:
 * <ul>
 *     <li>Semi-transparent dark background</li>
 *     <li>Rounded corners</li>
 *     <li>Border color and padding</li>
 *     <li>Text fill and default font settings</li>
 * </ul>
 * It can be used directly or extended for custom anchored panes.
 */
public class StyledAnchorPane extends AnchorPane {

    /**
     * Constructs a new {@code StyledAnchorPane} and applies default styling.
     */
    public StyledAnchorPane() {
        super();
        initStyle();
    }

    /**
     * Initializes the style of this pane.
     * <p>
     * Applies default background color, corner radii, border, padding, and font settings.
     * This method is private because styling should remain consistent for all instances.
     */
    private void initStyle() {
        String style = "-fx-background-color: rgba(30, 30, 30, 0.75);" +
                "-fx-background-radius: 8px;" +
                "-fx-border-radius: 8px;" +
                "-fx-border-color: #555;" +
                "-fx-text-fill: #eeeeee;" +
                "-fx-padding: 10px 20px;" +
                "-fx-font-size: 20px;" +
                "-fx-font-family: 'Arial';";
        this.setStyle(style);
    }
}
