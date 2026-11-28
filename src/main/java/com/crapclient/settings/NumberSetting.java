package com.crapclient.settings;

/**
 * A numeric slider value bounded to [min, max] and snapped to a step increment.
 */
public class NumberSetting extends Setting {

    private double value;
    private final double min;
    private final double max;
    private final double step;

    public NumberSetting(String name, double defaultValue, double min, double max, double step) {
        super(name);
        this.min = min;
        this.max = max;
        this.step = step <= 0 ? 1 : step;
        setValue(defaultValue);
    }

    public double getValue() {
        return value;
    }

    /** For settings used as integer counts. */
    public int getInt() {
        return (int) Math.round(value);
    }

    public void setValue(double newValue) {
        double clamped = Math.max(min, Math.min(max, newValue));
        // snap to the nearest step relative to min
        double snapped = min + Math.round((clamped - min) / step) * step;
        this.value = Math.max(min, Math.min(max, snapped));
    }

    public double getMin() {
        return min;
    }

    public double getMax() {
        return max;
    }

    public double getStep() {
        return step;
    }

    /** 0..1 position of the current value within [min, max], for slider rendering. */
    public double getPercent() {
        if (max - min == 0) return 0;
        return (value - min) / (max - min);
    }

    /** Set the value from a 0..1 slider position. */
    public void setFromPercent(double percent) {
        double p = Math.max(0, Math.min(1, percent));
        setValue(min + p * (max - min));
    }

    @Override
    public String serialize() {
        return Double.toString(value);
    }

    @Override
    public void deserialize(String raw) {
        try {
            setValue(Double.parseDouble(raw.trim()));
        } catch (NumberFormatException ignored) {
            // keep current value on malformed input
        }
    }
}
