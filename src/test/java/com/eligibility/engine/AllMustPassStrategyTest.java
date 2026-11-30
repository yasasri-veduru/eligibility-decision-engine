
package com.eligibility.engine;

import com.eligibility.model.Decision;
import com.eligibility.model.DecisionStatus;
import com.eligibility.rules.RuleOutcome;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class AllMustPassStrategyTest {

    private final AllMustPassStrategy strategy = new AllMustPassStrategy();

    @Test
    void shouldReturnEligibleWhenAllRulesPass() {

        EvaluationResult result = new EvaluationResult(
            List.of(
                new RuleResult("IncomeBelowRule", true, "Income condition satisfied"),
                new RuleResult("AgeBetweenRule", true, "Age condition satisfied")
            )
        );

        Decision decision = strategy.decide(result, "v1.0");

        assertEquals(DecisionStatus.ELIGIBLE, decision.getStatus());
        assertEquals("v1.0", decision.getPolicyVersion());
        assertEquals(
            List.of("All eligibility conditions satisfied."),
            decision.getReasons()
        );
    }

    @Test
    void shouldReturnNotEligibleWhenARuleFails() {

        EvaluationResult result = new EvaluationResult(
            List.of(
                new RuleResult("IncomeBelowRule", true, "Income condition satisfied"),
                new RuleResult("AgeBetweenRule", false, "Applicant age is outside the permitted range")
            )
        );

        Decision decision = strategy.decide(result, "v1.0");

        assertEquals(DecisionStatus.NOT_ELIGIBLE, decision.getStatus());
        assertEquals(
            List.of("Applicant age is outside the permitted range"),
            decision.getReasons()
        );
    }

    @Test
    void shouldCollectAllFailureReasons() {

        EvaluationResult result = new EvaluationResult(
            List.of(
                new RuleResult("IncomeBelowRule", false, "Income exceeds the limit"),
                new RuleResult("AgeBetweenRule", true, "Age condition satisfied"),
                new RuleResult("MinimumMarksRule", false, "Academic percentage is insufficient")
            )
        );

        Decision decision = strategy.decide(result, "v2.0");

        assertEquals(DecisionStatus.NOT_ELIGIBLE, decision.getStatus());
        assertEquals(
            List.of(
                "Income exceeds the limit",
                "Academic percentage is insufficient"
            ),
            decision.getReasons()
        );
        assertEquals("v2.0", decision.getPolicyVersion());
    }

    @Test
    void shouldRejectNullEvaluationResult() {

        assertThrows(
            IllegalArgumentException.class,
            () -> strategy.decide(null, "v1.0")
        );
    }

    @Test
    void shouldRejectNullPolicyVersion() {

        EvaluationResult result = new EvaluationResult(
            List.of(new RuleResult("IncomeBelowRule", true, "Passed"))
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> strategy.decide(result, null)
        );
    }

    @Test
    void shouldRejectBlankPolicyVersion() {

        EvaluationResult result = new EvaluationResult(
            List.of(new RuleResult("IncomeBelowRule", true, "Passed"))
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> strategy.decide(result, " ")
        );
    }
    @Test
void shouldReturnNeedsReviewWhenAConditionRequiresVerification() {

    EvaluationResult result = new EvaluationResult(
        List.of(
            new RuleResult(
                "INCOME_BELOW",
                RuleOutcome.PASSED,
                "Income condition satisfied",
                1,
                java.time.LocalDateTime.now()
            ),
            new RuleResult(
                "INCOME_VERIFICATION",
                RuleOutcome.NEEDS_REVIEW,
                "Income certificate requires verification",
                2,
                java.time.LocalDateTime.now()
            )
        )
    );

    Decision decision = strategy.decide(result, "v1.0");

    assertEquals(DecisionStatus.NEEDS_REVIEW, decision.getStatus());

    assertEquals(
        List.of("Income certificate requires verification"),
        decision.getReasons()
    );

    assertEquals("v1.0", decision.getPolicyVersion());
}
@Test
void shouldReturnNotEligibleWhenFailureAndReviewBothExist() {

    EvaluationResult result = new EvaluationResult(
        List.of(
            new RuleResult(
                "INCOME_BELOW",
                RuleOutcome.FAILED,
                "Income exceeds the limit",
                1,
                java.time.LocalDateTime.now()
            ),
            new RuleResult(
                "INCOME_VERIFICATION",
                RuleOutcome.NEEDS_REVIEW,
                "Certificate requires verification",
                2,
                java.time.LocalDateTime.now()
            )
        )
    );

    Decision decision = strategy.decide(result, "v1.0");

    assertEquals(DecisionStatus.NOT_ELIGIBLE, decision.getStatus());

    assertEquals(
        List.of("Income exceeds the limit"),
        decision.getReasons()
    );
}
@Test
void shouldCollectAllReviewReasons() {

    EvaluationResult result = new EvaluationResult(
        List.of(
            new RuleResult(
                "INCOME_VERIFICATION",
                RuleOutcome.NEEDS_REVIEW,
                "Income certificate requires verification",
                1,
                java.time.LocalDateTime.now()
            ),
            new RuleResult(
                "INSTITUTION_VERIFICATION",
                RuleOutcome.NEEDS_REVIEW,
                "Institution recognition requires verification",
                2,
                java.time.LocalDateTime.now()
            )
        )
    );

    Decision decision = strategy.decide(result, "v1.0");

    assertEquals(DecisionStatus.NEEDS_REVIEW, decision.getStatus());

    assertEquals(
        List.of(
            "Income certificate requires verification",
            "Institution recognition requires verification"
        ),
        decision.getReasons()
    );
}
}
