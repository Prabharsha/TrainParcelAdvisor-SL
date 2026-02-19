package org.slrparcelwebbe.enums;

public enum TicketClass {
    FIRST_CLASS("1st Class"),
    SECOND_CLASS("2nd Class"),
    THIRD_CLASS("3rd Class");

    private final String displayName;

    TicketClass(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
