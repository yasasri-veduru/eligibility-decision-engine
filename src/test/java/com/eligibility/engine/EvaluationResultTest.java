
package com.eligibility.engine;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class EvaluationResultTest {

    @Test
    void shouldCreatePassedEvaluationResult() {

        EvaluationResult result = new EvaluationResult(
            List.of(
                new RuleResult("IncomeBelowRule", true, "Income passed"),
                new RuleResult("AgeBetweenRule", true, "Age passed")
            )
        );

        assertTrue(result.isPassed());
        assertEquals(2, result.getRuleResults().size());
    }

    @Test
    void shouldCreateFailedEvaluationResult() {

        EvaluationResult result = new EvaluationResult(
            List.of(
                new RuleResult("IncomeBelowRule", true, "Income passed"),
                new RuleResult("AgeBetweenRule", false, "Age failed")
            )
        );

        assertFalse(result.isPassed());
    }

    @Test
    void shouldRejectNullRuleResults() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new EvaluationResult(null)
        );
    }

    @Test
    void shouldRejectEmptyRuleResults() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new EvaluationResult(List.of())
        );
    }

    @Test
    void shouldRejectNullRuleResultInsideList() {

        List<RuleResult> results = new ArrayList<>();

        results.add(new RuleResult("IncomeBelowRule", true, "Passed"));
        results.add(null);

        assertThrows(
            IllegalArgumentException.class,
            () -> new EvaluationResult(results)
        );
    }

    @Test
    void shouldDefensivelyCopyRuleResults() {

        List<RuleResult> results = new ArrayList<>();

        results.add(
            new RuleResult("IncomeBelowRule", true, "Passed")
        );

        EvaluationResult result = new EvaluationResult(results);

        results.clear();

        assertEquals(1, result.getRuleResults().size());
    }

    @Test
    void shouldReturnUnmodifiableRuleResults() {

        EvaluationResult result = new EvaluationResult(
            List.of(
                new RuleResult("IncomeBelowRule", true, "Passed")
            )
        );

        assertThrows(
            UnsupportedOperationException.class,
            () -> result.getRuleResults().add(
                new RuleResult("AgeBetweenRule", true, "Passed")
            )
        );
    }
}
