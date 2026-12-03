
package com.eligibility.config;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class PolicyLinter {

    public List<PolicyLintFinding> lint(SchemePolicy policy) {
        if (policy == null) {
            throw new IllegalArgumentException("Policy cannot be null");
        }

        List<PolicyLintFinding> findings = new ArrayList<>();

        // Top-level rules form one implicit AND group.
        inspectAndGroup(policy.getRules(), findings);

        return List.copyOf(findings);
    }

    private void inspectAndGroup(
            List<RuleConfig> rules,
            List<PolicyLintFinding> findings) {

        if (rules == null || rules.isEmpty()) {
            return;
        }

        checkIdenticalRules(rules, findings);
        checkRedundantRules(rules, findings);
        checkAgeRanges(rules, findings);
        checkCategorySets(rules, findings);

        for (RuleConfig rule : rules) {
            inspectNestedRules(rule, findings);
        }
    }

    private void inspectNestedRules(
            RuleConfig rule,
            List<PolicyLintFinding> findings) {

        if (rule == null) {
            return;
        }

        String type = normalizeType(rule.getType());
        List<RuleConfig> children = rule.getChildren();

        if ("NOT".equals(type)
                && children != null
                && children.size() == 1
                && children.get(0) != null
                && "NOT".equals(normalizeType(children.get(0).getType()))) {

            findings.add(new PolicyLintFinding(
                PolicyLintSeverity.WARNING,
                "NOT",
                "Double negation detected: NOT(NOT(...)) can be simplified."
            ));
        }

        if (children == null) {
            return;
        }

        if ("AND".equals(type)) {
            inspectAndGroup(children, findings);
        } else {
            for (RuleConfig child : children) {
                inspectNestedRules(child, findings);
            }
        }
    }

    private void checkIdenticalRules(
            List<RuleConfig> rules,
            List<PolicyLintFinding> findings) {

        Set<String> seen = new HashSet<>();

        for (RuleConfig rule : rules) {
            if (rule == null) {
                continue;
            }

            if (!seen.add(canonical(rule))) {
                findings.add(new PolicyLintFinding(
                    PolicyLintSeverity.WARNING,
                    normalizeType(rule.getType()),
                    "Duplicate sibling rule detected."
                ));
            }
        }
    }

    private void checkRedundantRules(
            List<RuleConfig> rules,
            List<PolicyLintFinding> findings) {

        checkMultipleRules(
            rules,
            "INCOME_BELOW",
            findings,
            "Multiple income limits exist in the same AND group; the strictest limit wins."
        );

        checkMultipleRules(
            rules,
            "MINIMUM_MARKS",
            findings,
            "Multiple minimum-marks rules exist in the same AND group; the highest minimum wins."
        );
    }

    private void checkMultipleRules(
            List<RuleConfig> rules,
            String targetType,
            List<PolicyLintFinding> findings,
            String message) {

        long count = rules.stream()
            .filter(rule -> rule != null)
            .filter(rule -> targetType.equals(normalizeType(rule.getType())))
            .count();

        if (count > 1) {
            findings.add(new PolicyLintFinding(
                PolicyLintSeverity.WARNING,
                targetType,
                message
            ));
        }
    }

    private void checkAgeRanges(
            List<RuleConfig> rules,
            List<PolicyLintFinding> findings) {

        List<RuleConfig> ageRules = rules.stream()
            .filter(rule -> rule != null)
            .filter(rule -> "AGE_BETWEEN".equals(normalizeType(rule.getType())))
            .toList();

        if (ageRules.size() < 2) {
            return;
        }

        int highestMinimum = Integer.MIN_VALUE;
        int lowestMaximum = Integer.MAX_VALUE;

        for (RuleConfig rule : ageRules) {
            Map<String, Object> parameters = rule.getParameters();

            if (parameters == null
                    || !(parameters.get("minimum") instanceof Number minimum)
                    || !(parameters.get("maximum") instanceof Number maximum)) {
                return;
            }

            highestMinimum = Math.max(highestMinimum, minimum.intValue());
            lowestMaximum = Math.min(lowestMaximum, maximum.intValue());
        }

        if (highestMinimum > lowestMaximum) {
            findings.add(new PolicyLintFinding(
                PolicyLintSeverity.ERROR,
                "AGE_BETWEEN",
                "Age ranges do not overlap. No applicant can satisfy all age conditions."
            ));
        }
    }

    private void checkCategorySets(
            List<RuleConfig> rules,
            List<PolicyLintFinding> findings) {

        List<RuleConfig> categoryRules = rules.stream()
            .filter(rule -> rule != null)
            .filter(rule -> "CATEGORY".equals(normalizeType(rule.getType())))
            .toList();

        if (categoryRules.size() < 2) {
            return;
        }

        Set<String> commonCategories = null;

        for (RuleConfig rule : categoryRules) {
            Map<String, Object> parameters = rule.getParameters();

            if (parameters == null
                    || !(parameters.get("allowed") instanceof List<?> allowed)) {
                return;
            }

            Set<String> currentCategories = allowed.stream()
                .filter(String.class::isInstance)
                .map(String.class::cast)
                .map(category -> category.trim().toUpperCase(Locale.ROOT))
                .collect(Collectors.toSet());

            if (commonCategories == null) {
                commonCategories = new HashSet<>(currentCategories);
            } else {
                commonCategories.retainAll(currentCategories);
            }
        }

        if (commonCategories != null && commonCategories.isEmpty()) {
            findings.add(new PolicyLintFinding(
                PolicyLintSeverity.ERROR,
                "CATEGORY",
                "Category sets do not overlap. No category can satisfy all conditions."
            ));
        }
    }

    private String canonical(RuleConfig rule) {
        String type = normalizeType(rule.getType());

        Map<String, Object> parameters = rule.getParameters() == null
            ? Map.of()
            : new TreeMap<>(rule.getParameters());

        List<RuleConfig> children = rule.getChildren() == null
            ? List.of()
            : rule.getChildren();

        String childKeys = children.stream()
            .map(this::canonical)
            .collect(Collectors.joining(","));

        return type + parameters + "[" + childKeys + "]";
    }

    private String normalizeType(String type) {
        return type == null ? "" : type.trim().toUpperCase(Locale.ROOT);
    }
}