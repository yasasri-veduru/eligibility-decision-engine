
package com.eligibility.factory;

import com.eligibility.config.RuleConfig;
import com.eligibility.config.SchemePolicy;
import com.eligibility.engine.AllMustPassStrategy;
import com.eligibility.engine.EvaluationResult;
import com.eligibility.engine.RuleEngine;
import com.eligibility.engine.RuleResult;
import com.eligibility.model.Applicant;
import com.eligibility.rules.*;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class PolicyRuleBuilderTest {

    private final PolicyRuleBuilder builder =
        new PolicyRuleBuilder(new RuleFactory());

    @Test
    void shouldBuildAllRulesFromPolicy() {

        SchemePolicy policy = new SchemePolicy(
            "Merit Scholarship",
            "1.0",
            List.of(
                new RuleConfig("INCOME_BELOW",
                    Map.of("limit", 600000)),
                new RuleConfig("MINIMUM_MARKS",
                    Map.of("minimum", 75)),
                new RuleConfig("AGE_BETWEEN",
                    Map.of("minimum", 18, "maximum", 25))
            )
        );

        List<Rule> rules = builder.buildRules(policy);

        assertEquals(3, rules.size());

        assertInstanceOf(NamedRule.class, rules.get(0));
        assertEquals("INCOME_BELOW", rules.get(0).getRuleName());

        assertInstanceOf(NamedRule.class, rules.get(1));
        assertEquals("MINIMUM_MARKS", rules.get(1).getRuleName());

        assertInstanceOf(NamedRule.class, rules.get(2));
        assertEquals("AGE_BETWEEN", rules.get(2).getRuleName());
    }

    @Test
    void shouldPreserveExactAuditOrderForNestedOrRule() {

        RuleConfig orRule = new RuleConfig(
            "OR",
            Map.of(),
            List.of(
                new RuleConfig(
                    "INCOME_BELOW",
                    Map.of("limit", 600000)
                ),
                new RuleConfig(
                    "CATEGORY",
                    Map.of("allowed", List.of("SC", "ST"))
                )
            )
        );

        SchemePolicy policy = new SchemePolicy(
            "Merit Scholarship",
            "1.0",
            List.of(orRule)
        );

        List<Rule> rules = builder.buildRules(policy);

        Applicant applicant = new Applicant(
            "SC Applicant",
            "APP002",
            21,
            800000,
            80.0,
            "SC",
            "GOVERNMENT",
            "Andhra Pradesh",
            "B.Tech"
        );

        RuleEngine engine = new RuleEngine(
            rules,
            new AllMustPassStrategy(),
            policy.getPolicyVersion()
        );

        EvaluationResult result = engine.evaluate(applicant);

        List<RuleResult> auditLog = result.getAuditLog();

        assertEquals(3, auditLog.size());

        assertEquals(
            List.of("OR", "INCOME_BELOW", "CATEGORY"),
            auditLog.stream()
                .map(RuleResult::getRuleName)
                .toList()
        );

        assertEquals(
            List.of(1, 2, 3),
            auditLog.stream()
                .map(RuleResult::getExecutionOrder)
                .toList()
        );

        assertEquals(
            List.of(0, 1, 1),
            auditLog.stream()
                .map(RuleResult::getDepth)
                .toList()
        );

        assertEquals(RuleOutcome.PASSED, auditLog.get(0).getOutcome());
        assertEquals(RuleOutcome.FAILED, auditLog.get(1).getOutcome());
        assertEquals(RuleOutcome.PASSED, auditLog.get(2).getOutcome());

        assertTrue(
            auditLog.get(0).getMessage().contains("OR satisfied by CATEGORY")
        );
    }

    @Test
    void shouldRejectNullPolicy() {

        assertThrows(
            IllegalArgumentException.class,
            () -> builder.buildRules(null)
        );
    }

    @Test
    void shouldRejectPolicyWithoutRules() {

        SchemePolicy policy = new SchemePolicy(
            "Empty Scholarship",
            "1.0",
            List.of()
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> builder.buildRules(policy)
        );
    }

    @Test
    void shouldReturnUnmodifiableRuleList() {

        SchemePolicy policy = new SchemePolicy(
            "Merit Scholarship",
            "1.0",
            List.of(
                new RuleConfig("INCOME_BELOW",
                    Map.of("limit", 600000))
            )
        );

        List<Rule> rules = builder.buildRules(policy);

        assertThrows(
            UnsupportedOperationException.class,
            () -> rules.add(new IncomeBelowRule(500000))
        );
    }

    @Test
    void shouldRejectNullRuleFactory() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new PolicyRuleBuilder(null)
        );
    }
}
