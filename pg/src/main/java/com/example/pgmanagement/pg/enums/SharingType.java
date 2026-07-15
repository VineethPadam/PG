package com.example.pgmanagement.pg.enums;

/**
 * Defines the sharing type of a PG room.
 */
public enum SharingType {
    SINGLE(1),
    DOUBLE(2),
    TRIPLE(3),
    FOUR_SHARING(4);

    private final int defaultBeds;

    SharingType(int defaultBeds) {
        this.defaultBeds = defaultBeds;
    }

    public int getDefaultBeds() {
        return defaultBeds;
    }
}
