package org.ui.views;

import javafx.scene.layout.Pane;

import java.io.Serializable;

/**
 * Class to help draggable ships to render on top of the battlefield cells
 * <p>
 * Just provides an additional layer for free placement.
 */
public class ShipDisplaySurfaceView extends Pane {

    public ShipDisplaySurfaceView() {
        this.setMaxSize(895, 895);
        this.setMinSize(895, 895);
        this.setMouseTransparent(true);
    }
}
