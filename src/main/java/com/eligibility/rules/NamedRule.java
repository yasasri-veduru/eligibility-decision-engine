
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
    public String explainFailure(Applicant applicant) {
        return delegate.explainFailure(applicant);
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

        boolean isLeaf = traces.size() <= 1;

        String message = (
            isLeaf && evaluation.getOutcome() == RuleOutcome.PASSED
        )
            ? getSuccessMessage()
            : evaluation.getMessage();

        RuleTrace root = new RuleTrace(
            name,
            evaluation.getOutcome(),
            message,
            0
        );

        if (traces.isEmpty()) {
            traces.add(root);
        } else {
            // Rename the root without replacing any child traces.
            traces.set(0, root);
        }

        return new RuleEvaluation(
            evaluation.getOutcome(),
            message,
            traces
        );
    }
    @Override
public <R> R accept(RuleVisitor<R> visitor) {
    if (visitor == null) {
        throw new IllegalArgumentException(
            "Rule visitor cannot be null"
        );
    }

    return visitor.visitNamed(this);
}
public String getName() {
    return name;
}

public Rule getDelegate() {
    return delegate;
}
}
