package org.ui.prestyled_views;

import javafx.scene.layout.HBox;


/**
 * Prestyled HBox ui element.
 */
public class StyledHBox extends HBox {

    public StyledHBox() {
        super();
        initStyle();
    }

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