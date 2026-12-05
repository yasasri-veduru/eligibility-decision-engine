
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

        List<RuleTrace> childTraces = new ArrayList<>();

        if (childEvaluation.getTraces().isEmpty()) {

            childTraces.add(new RuleTrace(
                rule.getRuleName(),
                childEvaluation.getOutcome(),
                childEvaluation.getMessage(),
                1
            ));

        } else {

            for (RuleTrace trace : childEvaluation.getTraces()) {

                childTraces.add(new RuleTrace(
                    trace.getRuleName(),
                    trace.getOutcome(),
                    trace.getMessage(),
                    trace.getDepth() + 1
                ));
            }
        }

        RuleOutcome finalOutcome;
        String finalMessage;

        switch (childEvaluation.getOutcome()) {

            case PASSED -> {
                finalOutcome = RuleOutcome.FAILED;
                finalMessage =
                    "NOT failed because "
                    + rule.getRuleName()
                    + " passed.";
            }

            case FAILED -> {
                finalOutcome = RuleOutcome.PASSED;
                finalMessage =
                    "NOT satisfied because "
                    + rule.getRuleName()
                    + " failed.";
            }

            case NEEDS_REVIEW -> {
                finalOutcome = RuleOutcome.NEEDS_REVIEW;
                finalMessage = childEvaluation.getMessage();
            }

            default -> throw new IllegalStateException(
                "Unexpected rule outcome"
            );
        }

        List<RuleTrace> traces = new ArrayList<>();

        // Parent appears before its child.
        traces.add(new RuleTrace(
            getRuleName(),
            finalOutcome,
            finalMessage,
            0
        ));

        traces.addAll(childTraces);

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

    @Override
    public String getSuccessMessage() {
        return "Negated condition satisfied.";
    }
    @Override
public <R> R accept(RuleVisitor<R> visitor) {
    if (visitor == null) {
        throw new IllegalArgumentException(
            "Rule visitor cannot be null"
        );
    }

    return visitor.visitNot(this);
}
public Rule getRule() {
    return rule;
}
}
