
package com.eligibility.rules;

import com.eligibility.model.Applicant;

public class MinimumMarksRule implements Rule {

    private final double minimumPercentage;

    public MinimumMarksRule(double minimumPercentage) {

        if (!Double.isFinite(minimumPercentage) ||
            minimumPercentage < 0 || minimumPercentage > 100) {
            throw new IllegalArgumentException(
                "Minimum percentage must be between 0 and 100"
            );
        }

        this.minimumPercentage = minimumPercentage;
    }

    @Override
    public boolean evaluate(Applicant applicant) {

        if (applicant == null) {
            throw new IllegalArgumentException(
                "Applicant cannot be null"
            );
        }

        return applicant.getAcademicPercentage() >= minimumPercentage;
    }

    @Override
    public String getFailureMessage() {
        return "Academic percentage must be at least "
            + minimumPercentage + "%";
    }

    @Override
    public String explainFailure(Applicant applicant) {

        if (applicant == null) {
            throw new IllegalArgumentException(
                "Applicant cannot be null"
            );
        }

        return "Academic percentage "
            + applicant.getAcademicPercentage()
            + "% is below the required "
            + minimumPercentage + "%";
    }
    @Override
public <R> R accept(RuleVisitor<R> visitor) {
    if (visitor == null) {
        throw new IllegalArgumentException(
            "Rule visitor cannot be null"
        );
    }

    return visitor.visitMinimumMarks(this);
}
public double getMinimumPercentage() {
    return minimumPercentage;
}
}
