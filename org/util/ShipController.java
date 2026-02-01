package org.util;

import lombok.Getter;
import org.ui.views.DragCpyView;

import java.io.Serializable;

/**
 * Defines a helper class to hold ship drag cpy data for access.
 */
public class ShipController {

    private DragCpyView activeCpy;
    @Getter
    public final IdSetter idSetter = new IdSetter();

    public int getNextId() {
        return this.idSetter.getNextId();
    }
    public DragCpyView getActiveCpy() {
        return this.activeCpy;
    }
    public void setActiveCpy(DragCpyView cpy) {
        this.activeCpy = cpy;
    }
}
