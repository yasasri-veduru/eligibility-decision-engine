
package com.eligibility.engine;

import com.eligibility.rules.RuleOutcome;

import java.util.List;

public class EvaluationResult {

    private final List<RuleResult> ruleResults;
    private final List<RuleResult> auditLog;

    // Backward-compatible constructor
    public EvaluationResult(List<RuleResult> ruleResults) {
        this(ruleResults, ruleResults);
    }

    // Constructor with separate decision results and audit log
    public EvaluationResult(
        List<RuleResult> ruleResults,
        List<RuleResult> auditLog
    ) {

        if (ruleResults == null || ruleResults.isEmpty()) {
            throw new IllegalArgumentException(
                "Rule results cannot be null or empty"
            );
        }

        if (ruleResults.stream().anyMatch(result -> result == null)) {
            throw new IllegalArgumentException(
                "Rule results cannot contain null values"
            );
        }

        if (auditLog == null || auditLog.isEmpty()) {
            throw new IllegalArgumentException(
                "Audit log cannot be null or empty"
            );
        }

        if (auditLog.stream().anyMatch(result -> result == null)) {
            throw new IllegalArgumentException(
                "Audit log cannot contain null values"
            );
        }

        this.ruleResults = List.copyOf(ruleResults);
        this.auditLog = List.copyOf(auditLog);
    }

    // Top-level results used by the decision strategy
    public List<RuleResult> getRuleResults() {
        return ruleResults;
    }

    // Complete execution history, including nested rules
    public List<RuleResult> getAuditLog() {
        return auditLog;
    }

    public boolean isPassed() {
        return ruleResults.stream()
            .allMatch(result ->
                result.getOutcome() == RuleOutcome.PASSED
            );
    }

    public boolean hasFailures() {
        return ruleResults.stream()
            .anyMatch(result ->
                result.getOutcome() == RuleOutcome.FAILED
            );
    }

    public boolean hasReviewRequired() {
        return ruleResults.stream()
            .anyMatch(result ->
                result.getOutcome() == RuleOutcome.NEEDS_REVIEW
            );
    }
}
