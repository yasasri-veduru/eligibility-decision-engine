
package com.eligibility.rules;

import com.eligibility.model.Applicant;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

public class OrRuleTest {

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
        OrRule rule = new OrRule(List.of(
            new IncomeBelowRule(600000),
            new MinimumMarksRule(75.0)
        ));

        Applicant applicant = createApplicant(400000, 85.0, 21);

        assertTrue(rule.evaluate(applicant));
    }

    @Test
    void shouldPassWhenOnlyOneRulePasses() {
        OrRule rule = new OrRule(List.of(
            new IncomeBelowRule(600000),
            new MinimumMarksRule(75.0)
        ));

        Applicant applicant = createApplicant(800000, 85.0, 21);

        assertTrue(rule.evaluate(applicant));
    }

    @Test
    void shouldFailWhenAllRulesFail() {
        OrRule rule = new OrRule(List.of(
            new IncomeBelowRule(600000),
            new MinimumMarksRule(75.0)
        ));

        Applicant applicant = createApplicant(800000, 60.0, 21);

        assertFalse(rule.evaluate(applicant));
    }

    // 2. Constructor validation tests

    @Test
    void shouldRejectNullRules() {
        assertThrows(IllegalArgumentException.class, () ->
            new OrRule(null)
        );
    }

    @Test
    void shouldRejectEmptyRules() {
        assertThrows(IllegalArgumentException.class, () ->
            new OrRule(List.of())
        );
    }

    @Test
    void shouldRejectNullRuleInsideList() {
        assertThrows(IllegalArgumentException.class, () ->
            new OrRule(Arrays.asList(
                new IncomeBelowRule(600000),
                null
            ))
        );
    }

    @Test
    void shouldRejectNullApplicant() {
        OrRule rule = new OrRule(List.of(
            new IncomeBelowRule(600000)
        ));

        assertThrows(IllegalArgumentException.class, () ->
            rule.evaluate(null)
        );
    }

    // 3. Failure message tests

    @Test
    void shouldReturnCorrectFailureMessage() {
        OrRule rule = new OrRule(List.of(
            new IncomeBelowRule(600000),
            new MinimumMarksRule(75.0)
        ));

        assertEquals(
            "None of the configured conditions were satisfied.",
            rule.getFailureMessage()
        );
    }

    @Test
    void shouldIncludeAllChildFailureMessagesWhenAllRulesFail() {

        OrRule rule = new OrRule(List.of(
            new IncomeBelowRule(600000),
            new MinimumMarksRule(75.0)
        ));

        Applicant applicant = createApplicant(800000, 60.0, 21);

        RuleEvaluation evaluation = rule.evaluateDetailed(applicant);

        assertEquals(RuleOutcome.FAILED, evaluation.getOutcome());

        assertTrue(
            evaluation.getMessage().contains(
                "Annual family income INR 800000"
            )
        );

        assertTrue(
            evaluation.getMessage().contains(
                "Academic percentage 60.0%"
            )
        );
    }

    // 4. Short-circuit evaluation test

    @Test
    void shouldStopEvaluatingAfterFirstSuccess() {

        Rule passingRule = new Rule() {
            @Override
            public boolean evaluate(Applicant applicant) {
                return true;
            }

            @Override
            public String getFailureMessage() {
                return "First rule";
            }
        };

        Rule shouldNotExecute = new Rule() {
            @Override
            public boolean evaluate(Applicant applicant) {
                fail("This rule should not execute");
                return false;
            }

            @Override
            public String getFailureMessage() {
                return "Second rule";
            }
        };

        OrRule rule = new OrRule(
            List.of(passingRule, shouldNotExecute)
        );

        assertTrue(rule.evaluate(createApplicant(400000, 85.0, 21)));
    }

    // 5. Three-state evaluation tests

    @Test
    void shouldReturnPassedWhenAnyRulePasses() {

        OrRule rule = new OrRule(List.of(
            new IncomeBelowRule(600000),
            new MinimumMarksRule(75.0)
        ));

        RuleOutcome outcome =
            rule.evaluateOutcome(createApplicant(400000, 85.0, 21));

        assertEquals(RuleOutcome.PASSED, outcome);
    }

    @Test
    void shouldReturnNeedsReviewWhenNoRulePassesButOneNeedsReview() {

        OrRule rule = new OrRule(List.of(
            createReviewRule(),
            new IncomeBelowRule(600000)
        ));

        RuleOutcome outcome =
            rule.evaluateOutcome(createApplicant(800000, 85.0, 21));

        assertEquals(RuleOutcome.NEEDS_REVIEW, outcome);
    }

    @Test
    void shouldReturnFailedWhenAllRulesFail() {

        OrRule rule = new OrRule(List.of(
            new IncomeBelowRule(600000),
            new MinimumMarksRule(75.0)
        ));

        RuleOutcome outcome =
            rule.evaluateOutcome(createApplicant(800000, 60.0, 21));

        assertEquals(RuleOutcome.FAILED, outcome);
    }

    @Test
    void shouldStopEvaluatingAfterFirstPassedOutcome() {

        Rule passingRule = new Rule() {
            @Override
            public boolean evaluate(Applicant applicant) {
                return true;
            }

            @Override
            public String getFailureMessage() {
                return "First rule";
            }
        };

        Rule shouldNotExecute = new Rule() {
            @Override
            public boolean evaluate(Applicant applicant) {
                fail("This rule should not execute");
                return false;
            }

            @Override
            public RuleOutcome evaluateOutcome(Applicant applicant) {
                fail("This rule should not execute");
                return RuleOutcome.FAILED;
            }

            @Override
            public String getFailureMessage() {
                return "Second rule";
            }
        };

        OrRule rule = new OrRule(
            List.of(passingRule, shouldNotExecute)
        );

        RuleOutcome outcome =
            rule.evaluateOutcome(createApplicant(400000, 85.0, 21));

        assertEquals(RuleOutcome.PASSED, outcome);
    }
}
