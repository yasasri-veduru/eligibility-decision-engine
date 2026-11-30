package com.eligibility.rules;

import com.eligibility.model.Applicant;
import java.util.Set;

public class CategoryRule implements Rule {

    private final Set<String> allowedCategories;

    public CategoryRule(Set<String> allowedCategories) {

        if (allowedCategories == null || allowedCategories.isEmpty()) {
            throw new IllegalArgumentException(
                "Allowed categories cannot be null or empty"
            );
        }

        if (allowedCategories.stream().anyMatch(
                category -> category == null || category.isBlank())) {
            throw new IllegalArgumentException(
                "Allowed categories cannot contain null or blank values"
            );
        }

        this.allowedCategories = Set.copyOf(allowedCategories);
    }

    @Override
    public boolean evaluate(Applicant applicant) {

        if (applicant == null) {
            throw new IllegalArgumentException(
                "Applicant cannot be null"
            );
        }

        return allowedCategories.contains(applicant.getCategory());
    }

    @Override
    public String getFailureMessage() {
        return "Applicant category is not among the permitted categories: "
                + allowedCategories;
    }
}