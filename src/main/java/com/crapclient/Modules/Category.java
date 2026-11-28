package com.crapclient.Modules;

/**
 * Standard module groupings used by the ClickGUI and ArrayList, mirroring the
 * category set common across utility clients (Combat, Movement, Render, ...).
 */
public enum Category {
    COMBAT("Combat"),
    MOVEMENT("Movement"),
    RENDER("Render"),
    PLAYER("Player"),
    WORLD("World"),
    UTILITY("Utility"),
    MISC("Misc"),
    CLIENT("Client");

    private final String displayName;

    Category(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
