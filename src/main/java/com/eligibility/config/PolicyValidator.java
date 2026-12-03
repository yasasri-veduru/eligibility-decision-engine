
package com.eligibility.config;

import com.eligibility.factory.RuleFactory;

import java.util.List;
import java.util.Locale;

public class PolicyValidator {

    private final RuleFactory ruleFactory;

    public PolicyValidator() {
        this(new RuleFactory());
    }

    public PolicyValidator(RuleFactory ruleFactory) {

        if (ruleFactory == null) {
            throw new IllegalArgumentException(
                "RuleFactory cannot be null"
            );
        }

        this.ruleFactory = ruleFactory;
    }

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

        List<RuleConfig> rules = policy.getRules();

        if (rules == null || rules.isEmpty()) {
            throw new IllegalArgumentException(
                "Policy must contain at least one rule"
            );
        }

        for (RuleConfig rule : rules) {
            validateRule(rule);
        }
    }

    private void validateRule(RuleConfig rule) {

        if (rule == null) {
            throw new IllegalArgumentException(
                "Rules cannot contain null values"
            );
        }

        String type = rule.getType();

        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException(
                "Rule type cannot be null or blank"
            );
        }

        type = type.trim().toUpperCase(Locale.ROOT);

        if (!ruleFactory.isRegisteredType(type)) {
            throw new IllegalArgumentException(
                "Unsupported rule type: " + type
            );
        }

        List<RuleConfig> children = rule.getChildren();

        if (ruleFactory.isCompositeType(type)) {

            if (rule.getParameters() != null &&
                !rule.getParameters().isEmpty()) {
                throw new IllegalArgumentException(
                    "Composite rule cannot contain parameters: "
                    + type
                );
            }

            if (children == null) {
                throw new IllegalArgumentException(
                    "Composite rule must contain child rules: " + type
                );
            }

            ruleFactory.validateCompositeArity(type, children.size());

            for (RuleConfig child : children) {
                validateRule(child);
            }

        } else {

            if (children != null && !children.isEmpty()) {
                throw new IllegalArgumentException(
                    "Leaf rule cannot contain children: " + type
                );
            }

            if (rule.getParameters() == null) {
                throw new IllegalArgumentException(
                    "Parameters cannot be null for rule: " + type
                );
            }
        }
    }
}
