
package com.eligibility.engine;

import com.eligibility.model.Applicant;
import com.eligibility.model.Decision;
import com.eligibility.model.DecisionStatus;
import com.eligibility.rules.*;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

public class RuleEngineTest {

    private Applicant createApplicant(
            long income,
            double percentage,
            int age) {

        return new Applicant(
            "Test Applicant",
            "APP001",
            age,
            income,
            percentage,
            "SC",
            "Government",
            "Andhra Pradesh",
            "B.Tech"
        );
    }

    private Rule createReviewRequiredRule() {

        return new Rule() {

            @Override
            public boolean evaluate(Applicant applicant) {
                return true;
            }

            @Override
            public RuleOutcome evaluateOutcome(Applicant applicant) {
                return RuleOutcome.NEEDS_REVIEW;
            }

            @Override
            public String getFailureMessage() {
                return "Verification failed";
            }

            @Override
            public String getReviewMessage() {
                return "Income certificate requires manual verification";
            }
        };
    }

    // 1. Rule evaluation tests

    @Test
    void shouldReturnPassedEvaluationWhenAllRulesPass() {

        RuleEngine engine = new RuleEngine(
            List.of(
                new IncomeBelowRule(600000),
                new MinimumMarksRule(75.0),
                new AgeBetweenRule(18, 25)
            ),
            new AllMustPassStrategy(),
            "v1.0"
        );

        EvaluationResult result =
            engine.evaluate(createApplicant(400000, 85.0, 21));

        assertTrue(result.isPassed());
        assertEquals(3, result.getRuleResults().size());
        assertTrue(result.getRuleResults().stream()
            .allMatch(RuleResult::isPassed));
    }

    @Test
    void shouldReturnFailedEvaluationWhenOneRuleFails() {

        RuleEngine engine = new RuleEngine(
            List.of(
                new IncomeBelowRule(600000),
                new MinimumMarksRule(75.0),
                new AgeBetweenRule(18, 25)
            ),
            new AllMustPassStrategy(),
            "v1.0"
        );

        EvaluationResult result =
            engine.evaluate(createApplicant(400000, 60.0, 21));

        assertFalse(result.isPassed());
        assertEquals(3, result.getRuleResults().size());

        assertTrue(result.getRuleResults().get(0).isPassed());
        assertFalse(result.getRuleResults().get(1).isPassed());
        assertTrue(result.getRuleResults().get(2).isPassed());
    }

    @Test
    void shouldReturnFailedEvaluationWhenMultipleRulesFail() {

        RuleEngine engine = new RuleEngine(
            List.of(
                new IncomeBelowRule(600000),
                new MinimumMarksRule(75.0),
                new AgeBetweenRule(18, 25)
            ),
            new AllMustPassStrategy(),
            "v1.0"
        );

        EvaluationResult result =
            engine.evaluate(createApplicant(800000, 60.0, 30));

        assertFalse(result.isPassed());

        assertFalse(result.getRuleResults().get(0).isPassed());
        assertFalse(result.getRuleResults().get(1).isPassed());
        assertFalse(result.getRuleResults().get(2).isPassed());
    }

    @Test
    void shouldRejectNullApplicant() {

        RuleEngine engine = new RuleEngine(
            List.of(new IncomeBelowRule(600000)),
            new AllMustPassStrategy(),
            "v1.0"
        );

        assertThrows(IllegalArgumentException.class, () ->
            engine.evaluate(null)
        );
    }

    @Test
    void shouldRejectNullRules() {

        assertThrows(IllegalArgumentException.class, () ->
            new RuleEngine(
                null,
                new AllMustPassStrategy(),
                "v1.0"
            )
        );
    }

    @Test
    void shouldRejectEmptyRules() {

        assertThrows(IllegalArgumentException.class, () ->
            new RuleEngine(
                List.of(),
                new AllMustPassStrategy(),
                "v1.0"
            )
        );
    }

    @Test
    void shouldRejectNullRuleInsideList() {

        assertThrows(IllegalArgumentException.class, () ->
            new RuleEngine(
                Arrays.asList(
                    new IncomeBelowRule(600000),
                    null
                ),
                new AllMustPassStrategy(),
                "v1.0"
            )
        );
    }

    @Test
    void shouldDefensivelyCopyRulesList() {

        List<Rule> rules = new ArrayList<>();

        rules.add(new IncomeBelowRule(600000));

        RuleEngine engine = new RuleEngine(
            rules,
            new AllMustPassStrategy(),
            "v1.0"
        );

        rules.clear();

        EvaluationResult result =
            engine.evaluate(createApplicant(400000, 85.0, 21));

        assertTrue(result.isPassed());
        assertEquals(1, result.getRuleResults().size());
    }

    @Test
    void shouldPreserveRuleEvaluationOrder() {

        RuleEngine engine = new RuleEngine(
            List.of(
                new IncomeBelowRule(600000),
                new MinimumMarksRule(75.0),
                new AgeBetweenRule(18, 25)
            ),
            new AllMustPassStrategy(),
            "v1.0"
        );

        EvaluationResult result =
            engine.evaluate(createApplicant(400000, 85.0, 21));

        List<RuleResult> results = result.getRuleResults();

        assertEquals("IncomeBelowRule", results.get(0).getRuleName());
        assertEquals("MinimumMarksRule", results.get(1).getRuleName());
        assertEquals("AgeBetweenRule", results.get(2).getRuleName());
    }

    // 2. Three-state evaluation tests

    @Test
    void shouldRecordNeedsReviewOutcomeInAuditLog() {

        RuleEngine engine = new RuleEngine(
            List.of(
                new IncomeBelowRule(600000),
                new NamedRule(
                    "INCOME_VERIFICATION",
                    createReviewRequiredRule()
                )
            ),
            new AllMustPassStrategy(),
            "v1.0"
        );

        EvaluationResult result =
            engine.evaluate(createApplicant(400000, 85.0, 21));

        List<RuleResult> results = result.getRuleResults();

        assertEquals(2, results.size());

        assertEquals(
            RuleOutcome.PASSED,
            results.get(0).getOutcome()
        );

        assertEquals(
            RuleOutcome.NEEDS_REVIEW,
            results.get(1).getOutcome()
        );

        assertEquals(
            "INCOME_VERIFICATION",
            results.get(1).getRuleName()
        );

        assertEquals(
            "Income certificate requires manual verification",
            results.get(1).getMessage()
        );

        assertEquals(2, results.get(1).getExecutionOrder());

        assertTrue(result.hasReviewRequired());
        assertFalse(result.hasFailures());
    }

    @Test
    void shouldReturnNeedsReviewDecisionFromRuleEngine() {

        RuleEngine engine = new RuleEngine(
            List.of(
                new IncomeBelowRule(600000),
                new NamedRule(
                    "INCOME_VERIFICATION",
                    createReviewRequiredRule()
                )
            ),
            new AllMustPassStrategy(),
            "v1.0"
        );

        Decision decision =
            engine.decide(createApplicant(400000, 85.0, 21));

        assertEquals(
            DecisionStatus.NEEDS_REVIEW,
            decision.getStatus()
        );

        assertEquals("v1.0", decision.getPolicyVersion());

        assertEquals(
            List.of(
                "Income certificate requires manual verification"
            ),
            decision.getReasons()
        );
    }

    // 3. Detailed composite evaluation integration tests

    @Test
    void shouldPreserveNestedAndRuleFailureExplanationsInAuditLog() {

        Rule nestedRule = new AndRule(
            List.of(
                new IncomeBelowRule(600000),
                new MinimumMarksRule(75.0)
            )
        );

        RuleEngine engine = new RuleEngine(
            List.of(nestedRule),
            new AllMustPassStrategy(),
            "v1.0"
        );

        EvaluationResult result =
            engine.evaluate(createApplicant(800000, 60.0, 21));

        RuleResult ruleResult = result.getRuleResults().get(0);

        assertEquals(RuleOutcome.FAILED, ruleResult.getOutcome());

        assertTrue(ruleResult.getMessage().contains(
            "Annual family income INR 800000 is not below the limit of INR 600000"
        ));

        assertTrue(ruleResult.getMessage().contains(
            "Academic percentage 60.0% is below the required 75.0%"
        ));
    }

    @Test
    void shouldPreserveNestedNotRuleReviewExplanationInAuditLog() {

        Rule nestedRule = new NotRule(
            new AndRule(
                List.of(
                    new IncomeBelowRule(600000),
                    createReviewRequiredRule()
                )
            )
        );

        RuleEngine engine = new RuleEngine(
            List.of(nestedRule),
            new AllMustPassStrategy(),
            "v1.0"
        );

        EvaluationResult result =
            engine.evaluate(createApplicant(400000, 85.0, 21));

        RuleResult ruleResult = result.getRuleResults().get(0);

        assertEquals(
            RuleOutcome.NEEDS_REVIEW,
            ruleResult.getOutcome()
        );

        assertEquals(
            "Income certificate requires manual verification",
            ruleResult.getMessage()
        );

        assertTrue(result.hasReviewRequired());
    }

    // 4. Constructor validation tests

    @Test
    void shouldRejectNullDecisionStrategy() {

        List<Rule> rules = List.of(
            new IncomeBelowRule(600000)
        );

        assertThrows(IllegalArgumentException.class, () ->
            new RuleEngine(rules, null, "v1.0")
        );
    }

    @Test
    void shouldRejectNullPolicyVersion() {

        List<Rule> rules = List.of(
            new IncomeBelowRule(600000)
        );

        assertThrows(IllegalArgumentException.class, () ->
            new RuleEngine(
                rules,
                new AllMustPassStrategy(),
                null
            )
        );
    }

    @Test
    void shouldRejectBlankPolicyVersion() {

        List<Rule> rules = List.of(
            new IncomeBelowRule(600000)
        );

        assertThrows(IllegalArgumentException.class, () ->
            new RuleEngine(
                rules,
                new AllMustPassStrategy(),
                " "
            )
        );
    }

    // 5. Final decision integration tests

    @Test
    void shouldReturnEligibleDecisionWhenAllRulesPass() {

        List<Rule> rules = List.of(
            new IncomeBelowRule(600000),
            new MinimumMarksRule(60)
        );

        RuleEngine engine = new RuleEngine(
            rules,
            new AllMustPassStrategy(),
            "v1.0"
        );

        Decision decision =
            engine.decide(createApplicant(400000, 80, 20));

        assertEquals(DecisionStatus.ELIGIBLE, decision.getStatus());
        assertEquals("v1.0", decision.getPolicyVersion());
    }

    @Test
    void shouldReturnNotEligibleDecisionWhenARuleFails() {

        List<Rule> rules = List.of(
            new IncomeBelowRule(600000),
            new MinimumMarksRule(60)
        );

        RuleEngine engine = new RuleEngine(
            rules,
            new AllMustPassStrategy(),
            "v1.0"
        );

        Decision decision =
            engine.decide(createApplicant(800000, 80, 20));

        assertEquals(DecisionStatus.NOT_ELIGIBLE, decision.getStatus());
        assertEquals("v1.0", decision.getPolicyVersion());

        assertTrue(decision.getReasons().contains(
            "Annual family income INR 800000 is not below the limit of INR 600000"
        ));
    }

    @Test
    void shouldPreservePolicyVersionInFinalDecision() {

        List<Rule> rules = List.of(
            new IncomeBelowRule(600000)
        );

        RuleEngine engine = new RuleEngine(
            rules,
            new AllMustPassStrategy(),
            "scholarship-2026-v2"
        );

        Decision decision =
            engine.decide(createApplicant(400000, 80, 20));

        assertEquals(
            "scholarship-2026-v2",
            decision.getPolicyVersion()
        );
    }

    
@Test
void shouldRecordNestedCompositeRulesInAuditLog() {

    Rule nestedRule = new AndRule(
        List.of(
            new IncomeBelowRule(600000),
            new OrRule(
                List.of(
                    new MinimumMarksRule(90),
                    new CategoryRule(
                        java.util.Set.of("SC", "ST")
                    )
                )
            )
        )
    );

    RuleEngine engine = new RuleEngine(
        List.of(nestedRule),
        new AllMustPassStrategy(),
        "v1.0"
    );

    EvaluationResult result =
        engine.evaluate(createApplicant(400000, 80, 21));

    List<RuleResult> auditLog = result.getAuditLog();

    assertEquals(1, result.getRuleResults().size());
    assertEquals(5, auditLog.size());

    assertEquals(
        List.of(
            "AndRule",
            "IncomeBelowRule",
            "OrRule",
            "MinimumMarksRule",
            "CategoryRule"
        ),
        auditLog.stream()
            .map(RuleResult::getRuleName)
            .toList()
    );

    assertEquals(
        RuleOutcome.PASSED,
        auditLog.get(0).getOutcome()
    );

    assertEquals(
        RuleOutcome.PASSED,
        auditLog.get(2).getOutcome()
    );
}


    
@Test
void shouldNotRecordRulesSkippedByOrRuleShortCircuit() {

    Rule nestedRule = new OrRule(
        List.of(
            new CategoryRule(
                java.util.Set.of("SC", "ST")
            ),
            new MinimumMarksRule(90)
        )
    );

    RuleEngine engine = new RuleEngine(
        List.of(nestedRule),
        new AllMustPassStrategy(),
        "v1.0"
    );

    EvaluationResult result =
        engine.evaluate(createApplicant(400000, 80, 21));

    List<RuleResult> auditLog = result.getAuditLog();

    assertEquals(1, result.getRuleResults().size());
    assertEquals(2, auditLog.size());

    assertEquals(
        "OrRule",
        auditLog.get(0).getRuleName()
    );

    assertEquals(
        "CategoryRule",
        auditLog.get(1).getRuleName()
    );

    assertEquals(
        RuleOutcome.PASSED,
        auditLog.get(0).getOutcome()
    );

    assertEquals(
        RuleOutcome.PASSED,
        auditLog.get(1).getOutcome()
    );

    assertFalse(
        auditLog.stream().anyMatch(
            entry -> entry.getRuleName().equals("MinimumMarksRule")
        )
    );
}

    @Test
    void shouldMaintainSequentialAuditExecutionOrder() {

        Rule nestedRule = new AndRule(
            List.of(
                new IncomeBelowRule(600000),
                new MinimumMarksRule(75)
            )
        );

        RuleEngine engine = new RuleEngine(
            List.of(
                nestedRule,
                new AgeBetweenRule(18, 25)
            ),
            new AllMustPassStrategy(),
            "v1.0"
        );

        EvaluationResult result =
            engine.evaluate(createApplicant(400000, 85, 21));

        List<RuleResult> auditLog = result.getAuditLog();

        assertEquals(4, auditLog.size());

        for (int i = 0; i < auditLog.size(); i++) {
            assertEquals(
                i + 1,
                auditLog.get(i).getExecutionOrder()
            );
        }

        assertEquals(2, result.getRuleResults().size());
    }

}
