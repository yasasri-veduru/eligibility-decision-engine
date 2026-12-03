
package com.eligibility.rules;

public class RuleTrace {

    private final String ruleName;
    private final RuleOutcome outcome;
    private final String message;
    private final int depth;

    // Retain the existing constructor for compatibility.
    public RuleTrace(
        String ruleName,
        RuleOutcome outcome,
        String message
    ) {
        this(ruleName, outcome, message, 0);
    }

    public RuleTrace(
        String ruleName,
        RuleOutcome outcome,
        String message,
        int depth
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

        if (depth < 0) {
            throw new IllegalArgumentException(
                "Depth cannot be negative"
            );
        }

        this.ruleName = ruleName;
        this.outcome = outcome;
        this.message = message;
        this.depth = depth;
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

    public int getDepth() {
        return depth;
    }
}
