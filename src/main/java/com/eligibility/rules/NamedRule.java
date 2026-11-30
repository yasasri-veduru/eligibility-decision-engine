
package com.eligibility.rules;

import com.eligibility.model.Applicant;

import java.util.ArrayList;
import java.util.List;

public class NamedRule implements Rule {

    private final String name;
    private final Rule delegate;

    public NamedRule(String name, Rule delegate) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                "Rule name cannot be null or blank"
            );
        }

        if (delegate == null) {
            throw new IllegalArgumentException(
                "Delegate rule cannot be null"
            );
        }

        this.name = name;
        this.delegate = delegate;
    }

    @Override
    public boolean evaluate(Applicant applicant) {
        return delegate.evaluate(applicant);
    }

    @Override
    public RuleOutcome evaluateOutcome(Applicant applicant) {
        return delegate.evaluateOutcome(applicant);
    }

    @Override
    public String getRuleName() {
        return name;
    }

    @Override
    public String getFailureMessage() {
        return delegate.getFailureMessage();
    }

    @Override
    public String getReviewMessage() {
        return delegate.getReviewMessage();
    }

    @Override
    public String getSuccessMessage() {
        return "Condition satisfied: " + name;
    }

    @Override
    public RuleEvaluation evaluateDetailed(Applicant applicant) {

        RuleEvaluation evaluation =
            delegate.evaluateDetailed(applicant);

        List<RuleTrace> traces = new ArrayList<>(
            evaluation.getTraces()
        );

        RuleTrace namedTrace = new RuleTrace(
            name,
            evaluation.getOutcome(),
            evaluation.getMessage()
        );

        if (traces.isEmpty()) {
            traces.add(namedTrace);
        } else {
            // Replace the delegate's root trace with the policy name.
            traces.set(
                traces.size() - 1,
                namedTrace
            );
        }

        String message = evaluation.getOutcome() == RuleOutcome.PASSED
            ? getSuccessMessage()
            : evaluation.getMessage();

        // Keep the root trace message consistent with the returned result.
        traces.set(
            traces.size() - 1,
            new RuleTrace(name, evaluation.getOutcome(), message)
        );

        return new RuleEvaluation(
            evaluation.getOutcome(),
            message,
            traces
        );
    }
}
