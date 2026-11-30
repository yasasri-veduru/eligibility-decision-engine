
package com.eligibility.rules;

import com.eligibility.model.Applicant;

import java.util.ArrayList;
import java.util.List;

public class NotRule implements Rule {

    private final Rule rule;

    public NotRule(Rule rule) {

        if (rule == null) {
            throw new IllegalArgumentException(
                "Rule cannot be null"
            );
        }

        this.rule = rule;
    }

    @Override
    public boolean evaluate(Applicant applicant) {

        if (applicant == null) {
            throw new IllegalArgumentException(
                "Applicant cannot be null"
            );
        }

        return !rule.evaluate(applicant);
    }

    @Override
    public RuleOutcome evaluateOutcome(Applicant applicant) {

        if (applicant == null) {
            throw new IllegalArgumentException(
                "Applicant cannot be null"
            );
        }

        RuleOutcome outcome = rule.evaluateOutcome(applicant);

        return switch (outcome) {
            case PASSED -> RuleOutcome.FAILED;
            case FAILED -> RuleOutcome.PASSED;
            case NEEDS_REVIEW -> RuleOutcome.NEEDS_REVIEW;
        };
    }

    @Override
    public RuleEvaluation evaluateDetailed(Applicant applicant) {

        if (applicant == null) {
            throw new IllegalArgumentException(
                "Applicant cannot be null"
            );
        }

        RuleEvaluation childEvaluation =
            rule.evaluateDetailed(applicant);

        List<RuleTrace> traces = new ArrayList<>(
            childEvaluation.getTraces()
        );

        if (traces.isEmpty()) {
            traces.add(new RuleTrace(
                rule.getRuleName(),
                childEvaluation.getOutcome(),
                childEvaluation.getMessage()
            ));
        }

        RuleOutcome finalOutcome;
        String finalMessage;

        switch (childEvaluation.getOutcome()) {

            case PASSED -> {
                finalOutcome = RuleOutcome.FAILED;
                finalMessage =
                    "Negated condition was satisfied: "
                    + childEvaluation.getMessage();
            }

            case FAILED -> {
                finalOutcome = RuleOutcome.PASSED;
                finalMessage =
                    "Negated condition passed: "
                    + childEvaluation.getMessage();
            }

            case NEEDS_REVIEW -> {
                finalOutcome = RuleOutcome.NEEDS_REVIEW;
                finalMessage = childEvaluation.getMessage();
            }

            default -> throw new IllegalStateException(
                "Unexpected rule outcome"
            );
        }

        traces.add(new RuleTrace(
            getRuleName(),
            finalOutcome,
            finalMessage
        ));

        return new RuleEvaluation(
            finalOutcome,
            finalMessage,
            traces
        );
    }

    @Override
    public String getFailureMessage() {
        return "The negated condition was satisfied.";
    }

    @Override
    public String getReviewMessage() {
        return rule.getReviewMessage();
    }
}
