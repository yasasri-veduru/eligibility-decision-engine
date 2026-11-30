
package com.eligibility.config;

public class PolicyValidator {

    public void validate(SchemePolicy policy) {

        if (policy == null) {
            throw new IllegalArgumentException(
                "Policy cannot be null"
            );
        }

        if (policy.getSchemeName() == null ||
            policy.getSchemeName().isBlank()) {

            throw new IllegalArgumentException(
                "Scheme name cannot be null or blank"
            );
        }

        if (policy.getPolicyVersion() == null ||
            policy.getPolicyVersion().isBlank()) {

            throw new IllegalArgumentException(
                "Policy version cannot be null or blank"
            );
        }

        if (policy.getRules() == null ||
            policy.getRules().isEmpty()) {

            throw new IllegalArgumentException(
                "Policy must contain at least one rule"
            );
        }

        if (policy.getRules().stream().anyMatch(rule -> rule == null)) {
            throw new IllegalArgumentException(
                "Policy cannot contain null rules"
            );
        }

        for (RuleConfig rule : policy.getRules()) {

            if (rule.getType() == null ||
                rule.getType().isBlank()) {

                throw new IllegalArgumentException(
                    "Rule type cannot be null or blank"
                );
            }

            if (rule.getParameters() == null) {
                throw new IllegalArgumentException(
                    "Parameters cannot be null for rule: "
                    + rule.getType()
                );
            }
        }
    }
}
