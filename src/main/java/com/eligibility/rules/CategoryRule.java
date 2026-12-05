package com.eligibility.rules;

import com.eligibility.model.Applicant;

import java.util.Collections;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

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

        // Sorted so messages and what-if output are deterministic.
        TreeSet<String> sorted = allowedCategories.stream()
            .map(category -> category.trim().toUpperCase(Locale.ROOT))
            .collect(Collectors.toCollection(TreeSet::new));

        this.allowedCategories = Collections.unmodifiableSet(sorted);
    }

    @Override
    public boolean evaluate(Applicant applicant) {

        if (applicant == null) {
            throw new IllegalArgumentException(
                "Applicant cannot be null"
            );
        }

        String applicantCategory = applicant.getCategory();

        if (applicantCategory == null || applicantCategory.isBlank()) {
            return false;
        }

        return allowedCategories.contains(
            applicantCategory.trim().toUpperCase(Locale.ROOT)
        );
    }

    @Override
    public String getFailureMessage() {
        return "Applicant category is not among the permitted categories: "
            + allowedCategories;
    }

    @Override
    public String explainFailure(Applicant applicant) {

        if (applicant == null) {
            throw new IllegalArgumentException(
                "Applicant cannot be null"
            );
        }

        return "Category "
            + applicant.getCategory()
            + " is not among the permitted categories: "
            + allowedCategories;
    }
    @Override
public <R> R accept(RuleVisitor<R> visitor) {
    if (visitor == null) {
        throw new IllegalArgumentException(
            "Rule visitor cannot be null"
        );
    }

    return visitor.visitCategory(this);
}
public Set<String> getAllowedCategories() {
    return allowedCategories;
}
}