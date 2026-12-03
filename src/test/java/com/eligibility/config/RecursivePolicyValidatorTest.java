
package com.eligibility.config;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class RecursivePolicyValidatorTest {

    private final PolicyValidator validator = new PolicyValidator();

    private RuleConfig leaf(String type, Map<String, Object> parameters) {
        return new RuleConfig(type, parameters);
    }

    private RuleConfig composite(String type, RuleConfig... children) {
        return new RuleConfig(type, null, List.of(children));
    }

    private SchemePolicy policy(RuleConfig... rules) {
        return new SchemePolicy(
            "Test Scholarship",
            "1.0",
            List.of(rules)
        );
    }

    @Test
    void shouldAcceptValidNestedRules() {

        SchemePolicy policy = policy(
            composite(
                "AND",
                leaf("INCOME_BELOW", Map.of("limit", 600000)),
                composite(
                    "OR",
                    leaf("MINIMUM_MARKS", Map.of("minimum", 80.0)),
                    leaf("CATEGORY", Map.of("allowed", List.of("SC", "ST")))
                )
            )
        );

        assertDoesNotThrow(() -> validator.validate(policy));
    }

    @Test
    void shouldRejectAndWithOneChild() {

        SchemePolicy policy = policy(
            composite(
                "AND",
                leaf("INCOME_BELOW", Map.of("limit", 600000))
            )
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> validator.validate(policy)
        );
    }

    @Test
    void shouldRejectNotWithMultipleChildren() {

        SchemePolicy policy = policy(
            composite(
                "NOT",
                leaf("INCOME_BELOW", Map.of("limit", 600000)),
                leaf("MINIMUM_MARKS", Map.of("minimum", 80.0))
            )
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> validator.validate(policy)
        );
    }

    @Test
    void shouldRejectInvalidNestedComposite() {

        SchemePolicy policy = policy(
            composite(
                "AND",
                leaf("INCOME_BELOW", Map.of("limit", 600000)),
                composite(
                    "OR",
                    leaf("MINIMUM_MARKS", Map.of("minimum", 80.0))
                )
            )
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> validator.validate(policy)
        );
    }

    @Test
    void shouldRejectLeafRuleWithChildren() {

        SchemePolicy policy = policy(
            composite(
                "INCOME_BELOW",
                leaf("MINIMUM_MARKS", Map.of("minimum", 80.0))
            )
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> validator.validate(policy)
        );
    }

    @Test
    void shouldRejectCompositeRuleWithParameters() {

        RuleConfig invalidAnd = new RuleConfig(
            "AND",
            Map.of("unexpected", 10),
            List.of(
                leaf("INCOME_BELOW", Map.of("limit", 600000)),
                leaf("MINIMUM_MARKS", Map.of("minimum", 80.0))
            )
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> validator.validate(policy(invalidAnd))
        );
    }
}
