
package com.eligibility.factory;

import com.eligibility.config.RuleConfig;
import com.eligibility.rules.*;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class RuleFactoryTest {

    private final RuleFactory ruleFactory = new RuleFactory();

    @Test
    void shouldCreateIncomeBelowRule() {

        RuleConfig config = new RuleConfig(
            "INCOME_BELOW",
            Map.of("limit", 600000)
        );

        Rule rule = ruleFactory.createRule(config);

        assertInstanceOf(NamedRule.class, rule);
        assertEquals("INCOME_BELOW", rule.getRuleName());
    }

    @Test
    void shouldCreateMinimumMarksRule() {

        RuleConfig config = new RuleConfig(
            "MINIMUM_MARKS",
            Map.of("minimum", 75)
        );

        Rule rule = ruleFactory.createRule(config);

        assertInstanceOf(NamedRule.class, rule);
        assertEquals("MINIMUM_MARKS", rule.getRuleName());
    }

    @Test
    void shouldCreateAgeBetweenRule() {

        RuleConfig config = new RuleConfig(
            "AGE_BETWEEN",
            Map.of("minimum", 18, "maximum", 25)
        );

        Rule rule = ruleFactory.createRule(config);

        assertInstanceOf(NamedRule.class, rule);
        assertEquals("AGE_BETWEEN", rule.getRuleName());
    }

    @Test
    void shouldRejectNullConfiguration() {

        assertThrows(
            IllegalArgumentException.class,
            () -> ruleFactory.createRule(null)
        );
    }

    @Test
    void shouldRejectUnsupportedRuleType() {

        RuleConfig config = new RuleConfig(
            "UNKNOWN_RULE",
            Map.of()
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> ruleFactory.createRule(config)
        );
    }

    @Test
    void shouldRejectMissingParameter() {

        RuleConfig config = new RuleConfig(
            "INCOME_BELOW",
            Map.of()
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> ruleFactory.createRule(config)
        );
    }

    @Test
    void shouldRegisterAndCreateCustomRule() {

        RuleFactory factory = new RuleFactory();

        factory.register("CUSTOM_INCOME", config ->
            new IncomeBelowRule(500000)
        );

        RuleConfig config = new RuleConfig(
            "CUSTOM_INCOME",
            Map.of()
        );

        Rule rule = factory.createRule(config);

        assertInstanceOf(NamedRule.class, rule);
        assertEquals("CUSTOM_INCOME", rule.getRuleName());
    }

    @Test
    void shouldRejectDuplicateRuleRegistration() {

        assertThrows(
            IllegalArgumentException.class,
            () -> ruleFactory.register(
                "INCOME_BELOW",
                config -> new IncomeBelowRule(500000)
            )
        );
    }

    @Test
    void shouldRejectNullRuleCreator() {

        assertThrows(
            IllegalArgumentException.class,
            () -> ruleFactory.register("CUSTOM_RULE", null)
        );
    }

    @Test
    void shouldRejectBlankRuleTypeRegistration() {

        assertThrows(
            IllegalArgumentException.class,
            () -> ruleFactory.register(
                " ",
                config -> new IncomeBelowRule(500000)
            )
        );
    }
}
