
package com.eligibility.engine;

import com.eligibility.model.Applicant;
import com.eligibility.model.Decision;
import com.eligibility.rules.Rule;
import com.eligibility.rules.RuleEvaluation;
import com.eligibility.rules.RuleTrace;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class RuleEngine {

    private final List<Rule> rules;
    private final DecisionStrategy decisionStrategy;
    private final String policyVersion;

    public RuleEngine(
        List<Rule> rules,
        DecisionStrategy decisionStrategy,
        String policyVersion
    ) {

        if (rules == null || rules.isEmpty()) {
            throw new IllegalArgumentException(
                "Rules cannot be null or empty"
            );
        }

        if (rules.stream().anyMatch(rule -> rule == null)) {
            throw new IllegalArgumentException(
                "Rules cannot contain null values"
            );
        }

        if (decisionStrategy == null) {
            throw new IllegalArgumentException(
                "Decision strategy cannot be null"
            );
        }

        if (policyVersion == null || policyVersion.isBlank()) {
            throw new IllegalArgumentException(
                "Policy version cannot be null or blank"
            );
        }

        this.rules = List.copyOf(rules);
        this.decisionStrategy = decisionStrategy;
        this.policyVersion = policyVersion;
    }

    public EvaluationResult evaluate(Applicant applicant) {

        if (applicant == null) {
            throw new IllegalArgumentException(
                "Applicant cannot be null"
            );
        }

        List<RuleResult> ruleResults = new ArrayList<>();
        List<RuleResult> auditLog = new ArrayList<>();

        int executionOrder = 1;

        for (Rule rule : rules) {

            RuleEvaluation evaluation =
                rule.evaluateDetailed(applicant);

            LocalDateTime evaluatedAt = LocalDateTime.now();

            // Preserve the top-level result for decision-making.
            ruleResults.add(new RuleResult(
                rule.getRuleName(),
                evaluation.getOutcome(),
                evaluation.getMessage(),
                executionOrder,
                evaluatedAt
            ));

            // Record every actual execution in the audit log.
            for (RuleTrace trace : evaluation.getTraces()) {

                auditLog.add(new RuleResult(
                    trace.getRuleName(),
                    trace.getOutcome(),
                    trace.getMessage(),
                    executionOrder,
                    evaluatedAt
                ));

                executionOrder++;
            }

            // Fallback for custom rules that provide no traces.
            if (evaluation.getTraces().isEmpty()) {
                auditLog.add(new RuleResult(
                    rule.getRuleName(),
                    evaluation.getOutcome(),
                    evaluation.getMessage(),
                    executionOrder,
                    evaluatedAt
                ));

                executionOrder++;
            }
        }

        return new EvaluationResult(ruleResults, auditLog);
    }

    public Decision decide(Applicant applicant) {

        EvaluationResult evaluationResult = evaluate(applicant);

        return decisionStrategy.decide(
            evaluationResult,
            policyVersion
        );
    }
}
