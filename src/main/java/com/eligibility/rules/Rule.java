
package com.eligibility.rules;

import com.eligibility.model.Applicant;

import java.util.List;

public interface Rule {

    boolean evaluate(Applicant applicant);

    String getFailureMessage();

    default String explainFailure(Applicant applicant) {
        return getFailureMessage();
    }

    default RuleOutcome evaluateOutcome(Applicant applicant) {

        return evaluate(applicant)
            ? RuleOutcome.PASSED
            : RuleOutcome.FAILED;
    }

    default String getReviewMessage() {
        return "Manual verification required: " + getRuleName();
    }

    default String getRuleName() {

        String simpleName = getClass().getSimpleName();

        return simpleName.isBlank()
            ? getClass().getName()
            : simpleName;
    }

    default String getSuccessMessage() {
        return "Condition satisfied: " + getRuleName();
    }

    default RuleEvaluation evaluateDetailed(Applicant applicant) {

        RuleOutcome outcome = evaluateOutcome(applicant);

        String message = switch (outcome) {
            case PASSED -> getSuccessMessage();
            case FAILED -> explainFailure(applicant);
            case NEEDS_REVIEW -> getReviewMessage();
        };

        RuleTrace trace = new RuleTrace(
            getRuleName(),
            outcome,
            message
        );

        return new RuleEvaluation(
            outcome,
            message,
            List.of(trace)
        );
    }
    default <R> R accept(RuleVisitor<R> visitor) {
    if (visitor == null) {
        throw new IllegalArgumentException(
            "Rule visitor cannot be null"
        );
    }

    return visitor.visitUnknown(this);
}
}
