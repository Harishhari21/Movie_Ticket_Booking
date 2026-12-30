package com.ciniticket.enums;

public enum ScreenType {
    STANDARD_2D("2D"),
    STANDARD_3D("3D"),
    IMAX("IMAX"),
    FOUR_DX("4DX");

    private final String displayName;

    ScreenType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
