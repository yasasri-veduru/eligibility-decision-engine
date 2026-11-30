
package com.eligibility.config;

import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

public class PolicyLoaderTest {

    private final PolicyLoader policyLoader = new PolicyLoader();

    @Test
    void shouldLoadPolicyFromJsonFile() throws IOException {

        SchemePolicy policy = policyLoader.load(
            "schemes/merit-scholarship.json"
        );

        assertNotNull(policy);
        assertEquals("Merit Scholarship", policy.getSchemeName());
        assertEquals("1.0", policy.getPolicyVersion());

        assertNotNull(policy.getRules());
        assertEquals(3, policy.getRules().size());
    }

    @Test
    void shouldLoadIncomeRuleConfiguration() throws IOException {

        SchemePolicy policy = policyLoader.load(
            "schemes/merit-scholarship.json"
        );

        RuleConfig rule = policy.getRules().get(0);

        assertEquals("INCOME_BELOW", rule.getType());
        assertEquals(600000,
            ((Number) rule.getParameters().get("limit")).intValue());
    }

    @Test
    void shouldLoadMinimumMarksRuleConfiguration() throws IOException {

        SchemePolicy policy = policyLoader.load(
            "schemes/merit-scholarship.json"
        );

        RuleConfig rule = policy.getRules().get(1);

        assertEquals("MINIMUM_MARKS", rule.getType());
        assertEquals(75,
            ((Number) rule.getParameters().get("minimum")).intValue());
    }

    @Test
    void shouldLoadAgeRuleConfiguration() throws IOException {

        SchemePolicy policy = policyLoader.load(
            "schemes/merit-scholarship.json"
        );

        RuleConfig rule = policy.getRules().get(2);

        assertEquals("AGE_BETWEEN", rule.getType());
        assertEquals(18,
            ((Number) rule.getParameters().get("minimum")).intValue());
        assertEquals(25,
            ((Number) rule.getParameters().get("maximum")).intValue());
    }

    @Test
    void shouldThrowExceptionWhenPolicyFileDoesNotExist() {

        assertThrows(
            IOException.class,
            () -> policyLoader.load("schemes/nonexistent.json")
        );
    }
}
