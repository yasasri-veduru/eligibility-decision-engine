
package com.eligibility.rules;

import java.util.List;

public class RuleEvaluation {

    private final RuleOutcome outcome;
    private final String message;
    private final List<RuleTrace> traces;

    // Backward-compatible constructor
    public RuleEvaluation(
        RuleOutcome outcome,
        String message
    ) {
        this(outcome, message, List.of());
    }

    // Constructor with execution traces
    public RuleEvaluation(
        RuleOutcome outcome,
        String message,
        List<RuleTrace> traces
    ) {

        if (outcome == null) {
            throw new IllegalArgumentException(
                "Rule outcome cannot be null"
            );
        }

        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException(
                "Evaluation message cannot be null or blank"
            );
        }

        if (traces == null) {
            throw new IllegalArgumentException(
                "Traces cannot be null"
            );
        }

        if (traces.stream().anyMatch(trace -> trace == null)) {
            throw new IllegalArgumentException(
                "Traces cannot contain null values"
            );
        }

        this.outcome = outcome;
        this.message = message;
        this.traces = List.copyOf(traces);
    }

    public RuleOutcome getOutcome() {
        return outcome;
    }

    public String getMessage() {
        return message;
    }

    public List<RuleTrace> getTraces() {
        return traces;
    }
}
