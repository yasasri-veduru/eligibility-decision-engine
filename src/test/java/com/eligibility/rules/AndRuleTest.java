
package com.eligibility.rules;

import com.eligibility.model.Applicant;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

public class AndRuleTest {

    private Applicant createApplicant(long income, double marks, int age) {
        return new Applicant(
            "Test Applicant",
            "APP001",
            age,
            income,
            marks,
            "General",
            "Government",
            "Andhra Pradesh",
            "B.Tech"
        );
    }

    private Rule createReviewRule() {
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
                return "Manual verification required";
            }
        };
    }

    // 1. Original boolean evaluation tests

    @Test
    void shouldPassWhenAllRulesPass() {
        AndRule rule = new AndRule(List.of(
            new IncomeBelowRule(600000),
            new MinimumMarksRule(75.0),
            new AgeBetweenRule(18, 25)
        ));

        Applicant applicant = createApplicant(400000, 85.0, 21);

        assertTrue(rule.evaluate(applicant));
    }

    @Test
    void shouldFailWhenOneRuleFails() {
        AndRule rule = new AndRule(List.of(
            new IncomeBelowRule(600000),
            new MinimumMarksRule(75.0),
            new AgeBetweenRule(18, 25)
        ));

        Applicant applicant = createApplicant(400000, 60.0, 21);

        assertFalse(rule.evaluate(applicant));
    }

    @Test
    void shouldFailWhenMultipleRulesFail() {
        AndRule rule = new AndRule(List.of(
            new IncomeBelowRule(600000),
            new MinimumMarksRule(75.0),
            new AgeBetweenRule(18, 25)
        ));

        Applicant applicant = createApplicant(800000, 60.0, 30);

        assertFalse(rule.evaluate(applicant));
    }

    // 2. Constructor validation tests

    @Test
    void shouldRejectNullRules() {
        assertThrows(IllegalArgumentException.class, () ->
            new AndRule(null)
        );
    }

    @Test
    void shouldRejectEmptyRules() {
        assertThrows(IllegalArgumentException.class, () ->
            new AndRule(List.of())
        );
    }

    @Test
    void shouldRejectNullRuleInsideList() {
        assertThrows(IllegalArgumentException.class, () ->
            new AndRule(Arrays.asList(
                new IncomeBelowRule(600000),
                null
            ))
        );
    }

    @Test
    void shouldRejectNullApplicant() {
        AndRule rule = new AndRule(List.of(
            new IncomeBelowRule(600000)
        ));

        assertThrows(IllegalArgumentException.class, () ->
            rule.evaluate(null)
        );
    }

    // 3. Failure message tests

    @Test
    void shouldReturnCombinedFailureMessages() {
        AndRule rule = new AndRule(List.of(
            new IncomeBelowRule(600000),
            new MinimumMarksRule(75.0)
        ));

        String message = rule.getFailureMessage();

        assertTrue(message.contains("Annual family income"));
        assertTrue(message.contains("Academic percentage"));
    }

    // 4. Short-circuit evaluation test

    @Test
    void shouldStopEvaluatingAfterFirstFailure() {

        Rule failingRule = new Rule() {
            @Override
            public boolean evaluate(Applicant applicant) {
                return false;
            }

            @Override
            public String getFailureMessage() {
                return "First rule failed";
            }
        };

        Rule shouldNotExecute = new Rule() {
            @Override
            public boolean evaluate(Applicant applicant) {
                fail("This rule should not execute");
                return true;
            }

            @Override
            public String getFailureMessage() {
                return "Second rule";
            }
        };

        AndRule rule = new AndRule(
            List.of(failingRule, shouldNotExecute)
        );

        assertFalse(rule.evaluate(createApplicant(400000, 85.0, 21)));
    }

    // 5. Three-state evaluation tests

    @Test
    void shouldReturnPassedWhenAllRulesPass() {

        AndRule rule = new AndRule(List.of(
            new IncomeBelowRule(600000),
            new MinimumMarksRule(75.0)
        ));

        RuleOutcome outcome =
            rule.evaluateOutcome(createApplicant(400000, 85.0, 21));

        assertEquals(RuleOutcome.PASSED, outcome);
    }

    @Test
    void shouldReturnNeedsReviewWhenAnyRuleNeedsReview() {

        AndRule rule = new AndRule(List.of(
            new IncomeBelowRule(600000),
            createReviewRule()
        ));

        RuleOutcome outcome =
            rule.evaluateOutcome(createApplicant(400000, 85.0, 21));

        assertEquals(RuleOutcome.NEEDS_REVIEW, outcome);
    }

    @Test
    void shouldReturnFailedWhenAnyRuleFailsEvenIfAnotherNeedsReview() {

        AndRule rule = new AndRule(List.of(
            createReviewRule(),
            new MinimumMarksRule(75.0)
        ));

        RuleOutcome outcome =
            rule.evaluateOutcome(createApplicant(400000, 60.0, 21));

        assertEquals(RuleOutcome.FAILED, outcome);
    }

    @Test
    void shouldStopEvaluatingAfterFailureDuringOutcomeEvaluation() {

        Rule failingRule = new Rule() {
            @Override
            public boolean evaluate(Applicant applicant) {
                return false;
            }

            @Override
            public String getFailureMessage() {
                return "Rule failed";
            }
        };

        Rule shouldNotExecute = new Rule() {
            @Override
            public boolean evaluate(Applicant applicant) {
                fail("This rule should not execute");
                return true;
            }

            @Override
            public RuleOutcome evaluateOutcome(Applicant applicant) {
                fail("This rule should not execute");
                return RuleOutcome.PASSED;
            }

            @Override
            public String getFailureMessage() {
                return "Second rule";
            }
        };

        AndRule rule = new AndRule(
            List.of(failingRule, shouldNotExecute)
        );

        RuleOutcome outcome =
            rule.evaluateOutcome(createApplicant(400000, 85.0, 21));

        assertEquals(RuleOutcome.FAILED, outcome);
    }
}
