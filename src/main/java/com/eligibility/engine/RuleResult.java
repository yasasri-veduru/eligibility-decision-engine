
package com.eligibility.engine;

import com.eligibility.rules.RuleOutcome;

import java.time.LocalDateTime;

public class RuleResult {

    private final String ruleName;
    private final RuleOutcome outcome;
    private final String message;
    private final int executionOrder;
    private final LocalDateTime evaluatedAt;
    private final int depth;

    // Backward-compatible constructor
    public RuleResult(String ruleName, boolean passed, String message) {
        this(
            ruleName,
            passed ? RuleOutcome.PASSED : RuleOutcome.FAILED,
            message,
            1,
            LocalDateTime.now(),
            0
        );
    }

    // Constructor with audit metadata
    public RuleResult(
        String ruleName,
        boolean passed,
        String message,
        int executionOrder,
        LocalDateTime evaluatedAt
    ) {
        this(
            ruleName,
            passed ? RuleOutcome.PASSED : RuleOutcome.FAILED,
            message,
            executionOrder,
            evaluatedAt,
            0
        );
    }

    // Three-state constructor
    public RuleResult(
        String ruleName,
        RuleOutcome outcome,
        String message,
        int executionOrder,
        LocalDateTime evaluatedAt
    ) {
        this(
            ruleName,
            outcome,
            message,
            executionOrder,
            evaluatedAt,
            0
        );
    }

    // Constructor with nesting depth
    public RuleResult(
        String ruleName,
        RuleOutcome outcome,
        String message,
        int executionOrder,
        LocalDateTime evaluatedAt,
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

        if (executionOrder <= 0) {
            throw new IllegalArgumentException(
                "Execution order must be positive"
            );
        }

        if (evaluatedAt == null) {
            throw new IllegalArgumentException(
                "Evaluation timestamp cannot be null"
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
        this.executionOrder = executionOrder;
        this.evaluatedAt = evaluatedAt;
        this.depth = depth;
    }

    public String getRuleName() {
        return ruleName;
    }

    public RuleOutcome getOutcome() {
        return outcome;
    }

    public boolean isPassed() {
        return outcome == RuleOutcome.PASSED;
    }

    public String getMessage() {
        return message;
    }

    public int getExecutionOrder() {
        return executionOrder;
    }

    public LocalDateTime getEvaluatedAt() {
        return evaluatedAt;
    }

    public int getDepth() {
        return depth;
    }
}
