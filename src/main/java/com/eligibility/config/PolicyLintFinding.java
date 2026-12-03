
package com.eligibility.config;

public record PolicyLintFinding(
    PolicyLintSeverity severity,
    String ruleType,
    String message
) {
    public PolicyLintFinding {
        if (severity == null) {
            throw new IllegalArgumentException("Severity cannot be null");
        }
        if (ruleType == null || ruleType.isBlank()) {
            throw new IllegalArgumentException("Rule type cannot be blank");
        }
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Message cannot be blank");
        }
    }
}
