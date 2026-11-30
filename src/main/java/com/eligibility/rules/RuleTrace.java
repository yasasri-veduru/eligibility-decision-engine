
package com.eligibility.rules;

public class RuleTrace {

    private final String ruleName;
    private final RuleOutcome outcome;
    private final String message;

    public RuleTrace(
        String ruleName,
        RuleOutcome outcome,
        String message
    ) {

        if (ruleName == null || ruleName.isBlank()) {
            throw new IllegalArgumentException(
                "Rule name cannot be null or blank"
            );
        }

        if (outcome == null) {
            throw new IllegalArgumentException(
                "Rule outcome cannot be null"
            );
        }

        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException(
                "Message cannot be null or blank"
            );
        }

        this.ruleName = ruleName;
        this.outcome = outcome;
        this.message = message;
    }

    public String getRuleName() {
        return ruleName;
    }

    public RuleOutcome getOutcome() {
        return outcome;
    }

    public String getMessage() {
        return message;
    }
}
