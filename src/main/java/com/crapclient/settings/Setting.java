package com.crapclient.settings;

/**
 * Base type for a configurable module option. Concrete kinds:
 * {@link BooleanSetting}, {@link NumberSetting}, {@link ModeSetting}.
 */
public abstract class Setting {

    private final String name;

    protected Setting(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    /** Serialize the current value to a string for config storage. */
    public abstract String serialize();

    /** Restore the value from a stored string; ignore malformed input. */
    public abstract void deserialize(String raw);
}
