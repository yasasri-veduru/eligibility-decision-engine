
package com.eligibility.rules;

import com.eligibility.model.Applicant;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class AndRule implements Rule {

    private final List<Rule> rules;

    public AndRule(List<Rule> rules) {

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
            .allMatch(rule -> rule.evaluate(applicant));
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

            if (outcome == RuleOutcome.FAILED) {
                return RuleOutcome.FAILED;
            }

            if (outcome == RuleOutcome.NEEDS_REVIEW) {
                reviewRequired = true;
            }
        }

        return reviewRequired
            ? RuleOutcome.NEEDS_REVIEW
            : RuleOutcome.PASSED;
    }

    @Override
    public RuleEvaluation evaluateDetailed(Applicant applicant) {

        if (applicant == null) {
            throw new IllegalArgumentException(
                "Applicant cannot be null"
            );
        }

        List<String> failureMessages = new ArrayList<>();
        List<String> reviewMessages = new ArrayList<>();
        List<RuleTrace> childTraces = new ArrayList<>();

        for (Rule rule : rules) {

            RuleEvaluation evaluation =
                rule.evaluateDetailed(applicant);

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

                case FAILED ->
                    failureMessages.add(evaluation.getMessage());

                case NEEDS_REVIEW ->
                    reviewMessages.add(evaluation.getMessage());

                case PASSED -> {
                    // Passed evaluations do not contribute a message.
                }

            }
        }

        RuleOutcome finalOutcome;
        String finalMessage;

        if (!failureMessages.isEmpty()) {

            finalOutcome = RuleOutcome.FAILED;
            finalMessage = String.join("; ", failureMessages);

        } else if (!reviewMessages.isEmpty()) {

            finalOutcome = RuleOutcome.NEEDS_REVIEW;
            finalMessage = String.join("; ", reviewMessages);

        } else {

            finalOutcome = RuleOutcome.PASSED;
            finalMessage = "All " + rules.size()
                + " conditions satisfied.";
        }

        List<RuleTrace> traces = new ArrayList<>();

        // Parent appears before its children.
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

        return rules.stream()
            .map(Rule::getFailureMessage)
            .filter(message -> message != null && !message.isBlank())
            .collect(Collectors.joining("; "));
    }

    @Override
    public String getReviewMessage() {
        return "Manual verification required";
    }

    @Override
    public String getSuccessMessage() {
        return "All " + rules.size() + " conditions satisfied.";
    }
    @Override
public <R> R accept(RuleVisitor<R> visitor) {
    if (visitor == null) {
        throw new IllegalArgumentException(
            "Rule visitor cannot be null"
        );
    }

    return visitor.visitAnd(this);
}
public List<Rule> getRules() {
    return rules;
}
}