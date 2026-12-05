package com.eligibility;

public class SuggestedChange {

    /**
     * Direction of a numeric bound.
     * AT_LEAST: value must be >= bound (inclusive lower bound).
     * BELOW:    value must be <  bound (exclusive upper bound).
     */
    public enum Direction {
        AT_LEAST,
        BELOW
    }

    private final String field;
    private final Object currentValue;
    private final Object requiredValue;
    private final boolean changeable;
    private final String explanation;
    private final Double bound;
    private final Direction direction;

    public SuggestedChange(
            String field,
            Object currentValue,
            Object requiredValue,
            boolean changeable,
            String explanation) {

        this(field, currentValue, requiredValue,
            changeable, explanation, null, null);
    }

    public SuggestedChange(
            String field,
            Object currentValue,
            Object requiredValue,
            boolean changeable,
            String explanation,
            Double bound,
            Direction direction) {

        if ((bound == null) != (direction == null)) {
            throw new IllegalArgumentException(
                "Bound and direction must be provided together"
            );
        }

        if (bound != null && !Double.isFinite(bound)) {
            throw new IllegalArgumentException(
                "Bound must be a finite number"
            );
        }

        this.field = field;
        this.currentValue = currentValue;
        this.requiredValue = requiredValue;
        this.changeable = changeable;
        this.explanation = explanation;
        this.bound = bound;
        this.direction = direction;
    }

    public String getField() {
        return field;
    }

    public Object getCurrentValue() {
        return currentValue;
    }

    public Object getRequiredValue() {
        return requiredValue;
    }

    public boolean isChangeable() {
        return changeable;
    }

    public String getExplanation() {
        return explanation;
    }

    /** Numeric bound, or null when this suggestion is not a numeric bound. */
    public Double getBound() {
        return bound;
    }

    /** Direction of the bound, or null when there is no numeric bound. */
    public Direction getDirection() {
        return direction;
    }

    public boolean hasBound() {
        return bound != null;
    }

    /** True if this bound demands more than {@code other} (same direction). */
    public boolean isStricterThan(SuggestedChange other) {

        if (!hasBound() || !other.hasBound()
                || direction != other.direction) {
            throw new IllegalArgumentException(
                "Only bounds with the same direction can be compared"
            );
        }

        return direction == Direction.AT_LEAST
            ? bound > other.bound
            : bound < other.bound;
    }
}