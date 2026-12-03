
package com.eligibility.config;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PolicyLinterTest {

    private final PolicyLinter linter = new PolicyLinter();

    private SchemePolicy policyWith(List<RuleConfig> rules) {
        return new SchemePolicy("Test Scholarship", "1.0", rules);
    }

    @Test
    void shouldRejectNullPolicy() {
        assertThrows(
            IllegalArgumentException.class,
            () -> linter.lint(null)
        );
    }

    @Test
    void shouldDetectNonOverlappingAgeRanges() {
        RuleConfig firstAgeRange = new RuleConfig(
            "AGE_BETWEEN",
            Map.of("minimum", 18, "maximum", 20)
        );

        RuleConfig secondAgeRange = new RuleConfig(
            "AGE_BETWEEN",
            Map.of("minimum", 30, "maximum", 40)
        );

        List<PolicyLintFinding> findings = linter.lint(
            policyWith(List.of(firstAgeRange, secondAgeRange))
        );

        assertTrue(findings.stream().anyMatch(finding ->
            finding.severity() == PolicyLintSeverity.ERROR
                && finding.ruleType().equals("AGE_BETWEEN")
        ));
    }

    @Test
    void shouldWarnAboutMultipleIncomeRules() {
        RuleConfig firstIncomeRule = new RuleConfig(
            "INCOME_BELOW",
            Map.of("limit", 600000)
        );

        RuleConfig secondIncomeRule = new RuleConfig(
            "INCOME_BELOW",
            Map.of("limit", 500000)
        );

        List<PolicyLintFinding> findings = linter.lint(
            policyWith(List.of(firstIncomeRule, secondIncomeRule))
        );

        assertTrue(findings.stream().anyMatch(finding ->
            finding.severity() == PolicyLintSeverity.WARNING
                && finding.ruleType().equals("INCOME_BELOW")
        ));
    }

    @Test
    void shouldDetectNonOverlappingCategorySets() {
        RuleConfig firstCategoryRule = new RuleConfig(
            "CATEGORY",
            Map.of("allowed", List.of("SC", "ST"))
        );

        RuleConfig secondCategoryRule = new RuleConfig(
            "CATEGORY",
            Map.of("allowed", List.of("OBC", "GENERAL"))
        );

        List<PolicyLintFinding> findings = linter.lint(
            policyWith(List.of(firstCategoryRule, secondCategoryRule))
        );

        assertTrue(findings.stream().anyMatch(finding ->
            finding.severity() == PolicyLintSeverity.ERROR
                && finding.ruleType().equals("CATEGORY")
        ));
    }

    @Test
    void shouldWarnAboutDoubleNegation() {
        RuleConfig incomeRule = new RuleConfig(
            "INCOME_BELOW",
            Map.of("limit", 600000)
        );

        RuleConfig innerNot = new RuleConfig(
            "NOT",
            Map.of(),
            List.of(incomeRule)
        );

        RuleConfig outerNot = new RuleConfig(
            "NOT",
            Map.of(),
            List.of(innerNot)
        );

        List<PolicyLintFinding> findings = linter.lint(
            policyWith(List.of(outerNot))
        );

        assertTrue(findings.stream().anyMatch(finding ->
            finding.severity() == PolicyLintSeverity.WARNING
                && finding.ruleType().equals("NOT")
        ));
    }

    @Test
    void shouldDetectDuplicateSiblingRules() {
        RuleConfig firstRule = new RuleConfig(
            "INCOME_BELOW",
            Map.of("limit", 600000)
        );

        RuleConfig secondRule = new RuleConfig(
            "INCOME_BELOW",
            Map.of("limit", 600000)
        );

        List<PolicyLintFinding> findings = linter.lint(
            policyWith(List.of(firstRule, secondRule))
        );

        assertTrue(findings.stream().anyMatch(finding ->
            finding.message().contains("Duplicate sibling rule")
        ));
    }

    @Test
    void shouldReturnNoFindingsForValidPolicy() {
        RuleConfig incomeRule = new RuleConfig(
            "INCOME_BELOW",
            Map.of("limit", 600000)
        );

        RuleConfig marksRule = new RuleConfig(
            "MINIMUM_MARKS",
            Map.of("minimum", 75.0)
        );

        List<PolicyLintFinding> findings = linter.lint(
            policyWith(List.of(incomeRule, marksRule))
        );

        assertTrue(findings.isEmpty());
    }

    @Test
    void shouldDetectIssuesInsideNestedAndGroup() {
        RuleConfig firstAgeRange = new RuleConfig(
            "AGE_BETWEEN",
            Map.of("minimum", 18, "maximum", 20)
        );

        RuleConfig secondAgeRange = new RuleConfig(
            "AGE_BETWEEN",
            Map.of("minimum", 30, "maximum", 40)
        );

        RuleConfig andRule = new RuleConfig(
            "AND",
            Map.of(),
            List.of(firstAgeRange, secondAgeRange)
        );

        List<PolicyLintFinding> findings = linter.lint(
            policyWith(List.of(andRule))
        );

        assertTrue(findings.stream().anyMatch(finding ->
            finding.severity() == PolicyLintSeverity.ERROR
                && finding.ruleType().equals("AGE_BETWEEN")
        ));
    }
}
