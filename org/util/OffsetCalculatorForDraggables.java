package org.util;

import java.io.Serializable;


/**
 * Utility class for calculating positional offsets for draggable ship images in the battlefield view.
 * <p>
 * Draggable ships may need slight adjustments in their placement depending on their size and
 * the overall battlefield size. This class provides a static method to compute these offsets.
 */
public class OffsetCalculatorForDraggables implements Serializable {

    /**
     * Calculates the positional offset for a draggable ship image based on the ship size and battlefield size.
     * <p>
     * The offset is used to correctly position ships of size 2 or 4, depending on the size of the battlefield grid.
     * For other ship sizes, the offset is 0.
     *
     * @param shipSize the size of the ship (number of cells it occupies); only 2 and 4 require offset
     * @param fieldSize the size of the battlefield (number of cells along one side)
     * @return the calculated offset in pixels to apply when placing the draggable ship image
     */
    public static double getShipOffset(int shipSize, int fieldSize) {
        if (shipSize != 2 && shipSize != 4) return 0;

        if (fieldSize <= 5) return 62;
        if (fieldSize >= 30) return 14;

        if (fieldSize <= 10) {
            return 62 - ((fieldSize - 5) * (62 - 40)) / 5.0;
        } else {
            return 40 - ((fieldSize - 10) * (40 - 14)) / 20.0;
        }
    }
}
