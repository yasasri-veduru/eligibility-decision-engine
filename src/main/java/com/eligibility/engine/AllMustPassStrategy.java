
package com.eligibility.engine;

import com.eligibility.model.Decision;
import com.eligibility.model.DecisionStatus;
import com.eligibility.rules.RuleOutcome;

import java.util.List;
import java.util.stream.Collectors;

public class AllMustPassStrategy implements DecisionStrategy {

    @Override
    public Decision decide(
        EvaluationResult evaluationResult,
        String policyVersion
    ) {

        if (evaluationResult == null) {
            throw new IllegalArgumentException(
                "Evaluation result cannot be null"
            );
        }

        if (policyVersion == null || policyVersion.isBlank()) {
            throw new IllegalArgumentException(
                "Policy version cannot be null or blank"
            );
        }

        if (evaluationResult.hasFailures()) {

            List<String> reasons = evaluationResult.getRuleResults()
                .stream()
                .filter(result ->
                    result.getOutcome() == RuleOutcome.FAILED
                )
                .map(RuleResult::getMessage)
                .collect(Collectors.toList());

            return new Decision(
                DecisionStatus.NOT_ELIGIBLE,
                reasons,
                policyVersion
            );
        }

        if (evaluationResult.hasReviewRequired()) {

            List<String> reasons = evaluationResult.getRuleResults()
                .stream()
                .filter(result ->
                    result.getOutcome() == RuleOutcome.NEEDS_REVIEW
                )
                .map(RuleResult::getMessage)
                .collect(Collectors.toList());

            return new Decision(
                DecisionStatus.NEEDS_REVIEW,
                reasons,
                policyVersion
            );
        }

        return new Decision(
            DecisionStatus.ELIGIBLE,
            List.of("All eligibility conditions satisfied."),
            policyVersion
        );
    }
}
