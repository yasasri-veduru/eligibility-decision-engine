
package com.eligibility.rules;

import com.eligibility.model.Applicant;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class NotRuleTest {

    private Applicant createApplicant(long income) {
        return new Applicant(
            "Test Applicant",
            "APP001",
            21,
            income,
            85.0,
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
    void shouldReturnFalseWhenChildRulePasses() {
        NotRule rule = new NotRule(
            new IncomeBelowRule(600000)
        );

        Applicant applicant = createApplicant(400000);

        assertFalse(rule.evaluate(applicant));
    }

    @Test
    void shouldReturnTrueWhenChildRuleFails() {
        NotRule rule = new NotRule(
            new IncomeBelowRule(600000)
        );

        Applicant applicant = createApplicant(800000);

        assertTrue(rule.evaluate(applicant));
    }

    // 2. Validation tests

    @Test
    void shouldRejectNullRule() {
        assertThrows(IllegalArgumentException.class, () ->
            new NotRule(null)
        );
    }

    @Test
    void shouldRejectNullApplicant() {
        NotRule rule = new NotRule(
            new IncomeBelowRule(600000)
        );

        assertThrows(IllegalArgumentException.class, () ->
            rule.evaluate(null)
        );
    }

    // 3. Failure message test

    @Test
    void shouldReturnCorrectFailureMessage() {
        NotRule rule = new NotRule(
            new IncomeBelowRule(600000)
        );

        assertEquals(
            "The negated condition was satisfied.",
            rule.getFailureMessage()
        );
    }

    // 4. Nested composite test

    @Test
    void shouldWorkWithNestedCompositeRule() {

        Rule combinedRule = new AndRule(java.util.List.of(
            new IncomeBelowRule(600000),
            new MinimumMarksRule(75.0)
        ));

        NotRule rule = new NotRule(combinedRule);

        Applicant applicant = createApplicant(400000);

        assertFalse(rule.evaluate(applicant));
    }

    // 5. Three-state evaluation tests

    @Test
    void shouldReturnFailedWhenChildPasses() {

        NotRule rule = new NotRule(
            new IncomeBelowRule(600000)
        );

        RuleOutcome outcome =
            rule.evaluateOutcome(createApplicant(400000));

        assertEquals(RuleOutcome.FAILED, outcome);
    }

    @Test
    void shouldReturnPassedWhenChildFails() {

        NotRule rule = new NotRule(
            new IncomeBelowRule(600000)
        );

        RuleOutcome outcome =
            rule.evaluateOutcome(createApplicant(800000));

        assertEquals(RuleOutcome.PASSED, outcome);
    }

    @Test
    void shouldPreserveNeedsReviewOutcome() {

        NotRule rule = new NotRule(createReviewRule());

        RuleOutcome outcome =
            rule.evaluateOutcome(createApplicant(400000));

        assertEquals(RuleOutcome.NEEDS_REVIEW, outcome);
    }
}
