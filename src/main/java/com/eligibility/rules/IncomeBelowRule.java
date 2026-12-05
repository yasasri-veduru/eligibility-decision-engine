
package com.eligibility.rules;

import com.eligibility.model.Applicant;

public class IncomeBelowRule implements Rule {
    

    private final long incomeLimit;

    public IncomeBelowRule(long incomeLimit) {

        if (incomeLimit < 0) {
            throw new IllegalArgumentException(
                "Income limit cannot be negative"
            );
        }

        this.incomeLimit = incomeLimit;
    }

    @Override
    public boolean evaluate(Applicant applicant) {

        if (applicant == null) {
            throw new IllegalArgumentException(
                "Applicant cannot be null"
            );
        }

        return applicant.getAnnualFamilyIncome() < incomeLimit;
    }

    @Override
    public String getFailureMessage() {
        return "Annual family income must be below INR" + incomeLimit;
    }

    @Override
    public String explainFailure(Applicant applicant) {

        if (applicant == null) {
            throw new IllegalArgumentException(
                "Applicant cannot be null"
            );
        }

        return "Annual family income INR "
            + applicant.getAnnualFamilyIncome()
            + " is not below the limit of INR "
            + incomeLimit;
    }
    @Override
public <R> R accept(RuleVisitor<R> visitor) {
    if (visitor == null) {
        throw new IllegalArgumentException(
            "Rule visitor cannot be null"
        );
    }

    return visitor.visitIncomeBelow(this);
}
public long getIncomeLimit() {
    return incomeLimit;
}
}
