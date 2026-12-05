package com.eligibility;

public class SuggestedChange {

    private final String field;
    private final Object currentValue;
    private final Object requiredValue;
    private final boolean changeable;
    private final String explanation;

    public SuggestedChange(
            String field,
            Object currentValue,
            Object requiredValue,
            boolean changeable,
            String explanation) {

        this.field = field;
        this.currentValue = currentValue;
        this.requiredValue = requiredValue;
        this.changeable = changeable;
        this.explanation = explanation;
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
}