
package com.eligibility.config;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class PolicyValidatorTest {

    private final PolicyValidator validator = new PolicyValidator();

    private SchemePolicy validPolicy() {
        RuleConfig rule = new RuleConfig(
            "INCOME_BELOW",
            Map.of("limit", 600000)
        );

        return new SchemePolicy(
            "Merit Scholarship",
            "1.0",
            List.of(rule)
        );
    }

    @Test
    void shouldAcceptValidPolicy() {
        assertDoesNotThrow(() -> validator.validate(validPolicy()));
    }

    @Test
    void shouldRejectNullPolicy() {
        assertThrows(
            IllegalArgumentException.class,
            () -> validator.validate(null)
        );
    }

    @Test
    void shouldRejectBlankSchemeName() {
        SchemePolicy policy = validPolicy();
        policy.setSchemeName(" ");

        assertThrows(
            IllegalArgumentException.class,
            () -> validator.validate(policy)
        );
    }

    @Test
    void shouldRejectBlankPolicyVersion() {
        SchemePolicy policy = validPolicy();
        policy.setPolicyVersion("");

        assertThrows(
            IllegalArgumentException.class,
            () -> validator.validate(policy)
        );
    }

    @Test
    void shouldRejectEmptyRuleList() {
        SchemePolicy policy = validPolicy();
        policy.setRules(List.of());

        assertThrows(
            IllegalArgumentException.class,
            () -> validator.validate(policy)
        );
    }

    @Test
    void shouldRejectNullRuleList() {
        SchemePolicy policy = validPolicy();
        policy.setRules(null);

        assertThrows(
            IllegalArgumentException.class,
            () -> validator.validate(policy)
        );
    }

    @Test
    void shouldRejectNullRuleEntry() {
        SchemePolicy policy = validPolicy();
        policy.setRules(java.util.Arrays.asList((RuleConfig) null));

        assertThrows(
            IllegalArgumentException.class,
            () -> validator.validate(policy)
        );
    }

    @Test
    void shouldRejectBlankRuleType() {
        SchemePolicy policy = new SchemePolicy(
            "Merit Scholarship",
            "1.0",
            List.of(new RuleConfig(" ", Map.of("limit", 600000)))
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> validator.validate(policy)
        );
    }

    @Test
    void shouldRejectNullRuleParameters() {
        SchemePolicy policy = new SchemePolicy(
            "Merit Scholarship",
            "1.0",
            List.of(new RuleConfig("INCOME_BELOW", null))
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> validator.validate(policy)
        );
    }
}
