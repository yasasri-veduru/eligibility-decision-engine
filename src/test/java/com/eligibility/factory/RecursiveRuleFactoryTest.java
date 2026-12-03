
package com.eligibility.factory;

import com.eligibility.config.RuleConfig;
import com.eligibility.rules.Rule;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class RecursiveRuleFactoryTest {

    private final RuleFactory factory = new RuleFactory();

    private RuleConfig leaf(String type, Map<String, Object> parameters) {
        return new RuleConfig(type, parameters);
    }

    private RuleConfig composite(String type, RuleConfig... children) {
        return new RuleConfig(
            type,
            null,
            List.of(children)
        );
    }

    @Test
    void shouldCreateNestedAndOrRules() {

        RuleConfig config = composite(
            "AND",
            leaf("INCOME_BELOW", Map.of("limit", 600000)),
            composite(
                "OR",
                leaf("MINIMUM_MARKS", Map.of("minimum", 80.0)),
                leaf("CATEGORY", Map.of("allowed", List.of("SC", "ST")))
            )
        );

        Rule rule = factory.createRule(config);

        assertNotNull(rule);
    }

    @Test
    void shouldCreateNotRule() {

        RuleConfig config = composite(
            "NOT",
            leaf("CATEGORY", Map.of("allowed", List.of("GENERAL")))
        );

        assertNotNull(factory.createRule(config));
    }

    @Test
    void shouldRejectAndWithFewerThanTwoChildren() {

        RuleConfig config = composite(
            "AND",
            leaf("INCOME_BELOW", Map.of("limit", 600000))
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> factory.createRule(config)
        );
    }

    @Test
    void shouldRejectOrWithFewerThanTwoChildren() {

        RuleConfig config = composite(
            "OR",
            leaf("INCOME_BELOW", Map.of("limit", 600000))
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> factory.createRule(config)
        );
    }

    @Test
    void shouldRejectNotWithNoChildren() {

        RuleConfig config = new RuleConfig(
            "NOT",
            null,
            List.of()
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> factory.createRule(config)
        );
    }

    @Test
    void shouldRejectNotWithMultipleChildren() {

        RuleConfig config = composite(
            "NOT",
            leaf("INCOME_BELOW", Map.of("limit", 600000)),
            leaf("MINIMUM_MARKS", Map.of("minimum", 80.0))
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> factory.createRule(config)
        );
    }

    @Test
    void shouldRejectLeafRuleWithChildren() {

        RuleConfig config = composite(
            "INCOME_BELOW",
            leaf("MINIMUM_MARKS", Map.of("minimum", 80.0))
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> factory.createRule(config)
        );
    }

    @Test
    void shouldRejectCompositeRuleWithParameters() {

        RuleConfig config = new RuleConfig(
            "AND",
            Map.of("limit", 600000),
            List.of(
                leaf("INCOME_BELOW", Map.of("limit", 600000)),
                leaf("MINIMUM_MARKS", Map.of("minimum", 80.0))
            )
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> factory.createRule(config)
        );
    }

    @Test
    void shouldRejectUnknownRuleType() {

        RuleConfig config = leaf(
            "UNKNOWN_RULE",
            Map.of()
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> factory.createRule(config)
        );
    }
}
