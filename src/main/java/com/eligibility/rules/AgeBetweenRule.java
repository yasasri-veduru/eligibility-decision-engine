
package com.eligibility.rules;

import com.eligibility.model.Applicant;

public class AgeBetweenRule implements Rule {

    private final int minimumAge;
    private final int maximumAge;

    public AgeBetweenRule(int minimumAge, int maximumAge) {

        if (minimumAge < 0 || maximumAge < 0) {
            throw new IllegalArgumentException(
                "Age limits cannot be negative"
            );
        }

        if (minimumAge > maximumAge) {
            throw new IllegalArgumentException(
                "Minimum age cannot exceed maximum age"
            );
        }

        this.minimumAge = minimumAge;
        this.maximumAge = maximumAge;
    }

    @Override
    public boolean evaluate(Applicant applicant) {

        if (applicant == null) {
            throw new IllegalArgumentException(
                "Applicant cannot be null"
            );
        }

        int age = applicant.getAge();

        return age >= minimumAge && age <= maximumAge;
    }

    @Override
    public String getFailureMessage() {
        return "Applicant age must be between "
            + minimumAge + " and " + maximumAge + " years";
    }

    @Override
    public String explainFailure(Applicant applicant) {

        if (applicant == null) {
            throw new IllegalArgumentException(
                "Applicant cannot be null"
            );
        }

        return "Applicant age "
            + applicant.getAge()
            + " is outside the allowed range "
            + minimumAge + "-" + maximumAge;
    }
    @Override
public <R> R accept(RuleVisitor<R> visitor) {
    if (visitor == null) {
        throw new IllegalArgumentException(
            "Rule visitor cannot be null"
        );
    }

    return visitor.visitAgeBetween(this);
}
public int getMinimumAge() {
    return minimumAge;
}

public int getMaximumAge() {
    return maximumAge;
}
}
