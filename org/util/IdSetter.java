package org.util;

/**
 * Utility class for generating sequential unique IDs.
 */
public class IdSetter {

    /** Current ID counter. Initialized to -1. */
    private int id = -1;

    /**
     * Returns the next unique ID in sequence.
     *
     * @return the next unique integer ID
     */
    public int getNextId() {
        id++;
        return id;
    }

    /**
     * Resets id.
     */
    public void revertToPrevious() {
        this.id -= 1;
    }
}