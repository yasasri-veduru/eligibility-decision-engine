
package com.eligibility.rules;

import com.eligibility.model.Applicant;

import java.util.ArrayList;
import java.util.List;

public class OrRule implements Rule {

    private final List<Rule> rules;

    public OrRule(List<Rule> rules) {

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

        this.rules = List.copyOf(rules);
    }

    @Override
    public boolean evaluate(Applicant applicant) {

        if (applicant == null) {
            throw new IllegalArgumentException(
                "Applicant cannot be null"
            );
        }

        return rules.stream()
            .anyMatch(rule -> rule.evaluate(applicant));
    }

    @Override
    public RuleOutcome evaluateOutcome(Applicant applicant) {

        if (applicant == null) {
            throw new IllegalArgumentException(
                "Applicant cannot be null"
            );
        }

        boolean reviewRequired = false;

        for (Rule rule : rules) {

            RuleOutcome outcome = rule.evaluateOutcome(applicant);

            if (outcome == RuleOutcome.PASSED) {
                return RuleOutcome.PASSED;
            }

            if (outcome == RuleOutcome.NEEDS_REVIEW) {
                reviewRequired = true;
            }
        }

        return reviewRequired
            ? RuleOutcome.NEEDS_REVIEW
            : RuleOutcome.FAILED;
    }

    @Override
    public RuleEvaluation evaluateDetailed(Applicant applicant) {

        if (applicant == null) {
            throw new IllegalArgumentException(
                "Applicant cannot be null"
            );
        }

        List<RuleTrace> childTraces = new ArrayList<>();
        List<String> failureMessages = new ArrayList<>();
        List<String> reviewMessages = new ArrayList<>();

        RuleOutcome finalOutcome = RuleOutcome.FAILED;
        String finalMessage = getFailureMessage();

        for (Rule rule : rules) {

            RuleEvaluation evaluation =
                rule.evaluateDetailed(applicant);

            // Add child traces one level deeper.
            if (evaluation.getTraces().isEmpty()) {

                childTraces.add(new RuleTrace(
                    rule.getRuleName(),
                    evaluation.getOutcome(),
                    evaluation.getMessage(),
                    1
                ));

            } else {

                for (RuleTrace trace : evaluation.getTraces()) {

                    childTraces.add(new RuleTrace(
                        trace.getRuleName(),
                        trace.getOutcome(),
                        trace.getMessage(),
                        trace.getDepth() + 1
                    ));
                }
            }

            switch (evaluation.getOutcome()) {

                case PASSED -> {

                    finalOutcome = RuleOutcome.PASSED;
                    finalMessage = "OR satisfied by "
                        + rule.getRuleName();

                    // One passing condition is sufficient.
                    break;
                }

                case FAILED ->
                    failureMessages.add(evaluation.getMessage());

                case NEEDS_REVIEW ->
                    reviewMessages.add(evaluation.getMessage());
            }

            if (finalOutcome == RuleOutcome.PASSED) {
                break;
            }
        }

        if (finalOutcome != RuleOutcome.PASSED) {

            if (!reviewMessages.isEmpty()) {

                finalOutcome = RuleOutcome.NEEDS_REVIEW;

                List<String> messages =
                    new ArrayList<>(failureMessages);

                messages.addAll(reviewMessages);

                finalMessage = String.join("; ", messages);

            } else {

                finalOutcome = RuleOutcome.FAILED;

                finalMessage = failureMessages.isEmpty()
                    ? getFailureMessage()
                    : "None satisfied: "
                        + String.join("; ", failureMessages);
            }
        }

        // Parent appears before its children.
        List<RuleTrace> traces = new ArrayList<>();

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
        return "None of the configured conditions were satisfied.";
    }

    @Override
    public String getReviewMessage() {
        return "Manual verification required";
    }

    @Override
    public String getSuccessMessage() {
        return "At least one condition satisfied.";
    }
    @Override
public <R> R accept(RuleVisitor<R> visitor) {
    if (visitor == null) {
        throw new IllegalArgumentException(
            "Rule visitor cannot be null"
        );
    }

    return visitor.visitOr(this);
}
public List<Rule> getRules() {
    return rules;
}
}
