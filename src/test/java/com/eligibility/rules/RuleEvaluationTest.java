
package com.eligibility.rules;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

class RuleEvaluationTest {

    @Test
    void shouldCreatePassedEvaluation() {

        RuleEvaluation evaluation = new RuleEvaluation(
            RuleOutcome.PASSED,
            "Condition satisfied"
        );

        assertEquals(RuleOutcome.PASSED, evaluation.getOutcome());
        assertEquals("Condition satisfied", evaluation.getMessage());
    }

    @Test
    void shouldCreateFailedEvaluation() {

        RuleEvaluation evaluation = new RuleEvaluation(
            RuleOutcome.FAILED,
            "Income exceeds the permitted limit"
        );

        assertEquals(RuleOutcome.FAILED, evaluation.getOutcome());
    }

    @Test
    void shouldCreateNeedsReviewEvaluation() {

        RuleEvaluation evaluation = new RuleEvaluation(
            RuleOutcome.NEEDS_REVIEW,
            "Manual verification required"
        );

        assertEquals(
            RuleOutcome.NEEDS_REVIEW,
            evaluation.getOutcome()
        );
    }

    @Test
    void shouldRejectNullOutcome() {

        assertThrows(IllegalArgumentException.class, () ->
            new RuleEvaluation(null, "Valid message")
        );
    }

    @Test
    void shouldRejectNullMessage() {

        assertThrows(IllegalArgumentException.class, () ->
            new RuleEvaluation(RuleOutcome.PASSED, null)
        );
    }

    @Test
    void shouldRejectBlankMessage() {

        assertThrows(IllegalArgumentException.class, () ->
            new RuleEvaluation(RuleOutcome.PASSED, " ")
        );
    }

    @Test
    void shouldRejectEmptyMessage() {

        assertThrows(IllegalArgumentException.class, () ->
            new RuleEvaluation(RuleOutcome.PASSED, "")
        );
    }

@Test
void shouldStoreExecutionTraces() {

    List<RuleTrace> traces = List.of(
        new RuleTrace(
            "INCOME_BELOW",
            RuleOutcome.FAILED,
            "Income exceeds limit"
        ),
        new RuleTrace(
            "MINIMUM_MARKS",
            RuleOutcome.PASSED,
            "Marks requirement satisfied"
        )
    );

    RuleEvaluation evaluation = new RuleEvaluation(
        RuleOutcome.FAILED,
        "Eligibility conditions not satisfied",
        traces
    );

    assertEquals(2, evaluation.getTraces().size());

    assertEquals(
        "INCOME_BELOW",
        evaluation.getTraces().get(0).getRuleName()
    );

    assertEquals(
        RuleOutcome.PASSED,
        evaluation.getTraces().get(1).getOutcome()
    );
}

@Test
void shouldReturnEmptyTracesFromBackwardCompatibleConstructor() {

    RuleEvaluation evaluation = new RuleEvaluation(
        RuleOutcome.PASSED,
        "Condition satisfied"
    );

    assertTrue(evaluation.getTraces().isEmpty());
}

@Test
void shouldDefensivelyCopyTraces() {

    List<RuleTrace> traces = new ArrayList<>();

    traces.add(new RuleTrace(
        "INCOME_BELOW",
        RuleOutcome.PASSED,
        "Income requirement satisfied"
    ));

    RuleEvaluation evaluation = new RuleEvaluation(
        RuleOutcome.PASSED,
        "All conditions satisfied",
        traces
    );

    traces.clear();

    assertEquals(1, evaluation.getTraces().size());
}

@Test
void shouldRejectNullTracesList() {

    assertThrows(IllegalArgumentException.class, () ->
        new RuleEvaluation(
            RuleOutcome.PASSED,
            "Valid message",
            null
        )
    );
}

@Test
void shouldRejectNullTraceInsideList() {

    List<RuleTrace> traces = new ArrayList<>();
    traces.add(null);

    assertThrows(IllegalArgumentException.class, () ->
        new RuleEvaluation(
            RuleOutcome.PASSED,
            "Valid message",
            traces
        )
    );
}

@Test
void shouldReturnUnmodifiableTraceList() {

    RuleEvaluation evaluation = new RuleEvaluation(
        RuleOutcome.PASSED,
        "Condition satisfied",
        List.of(
            new RuleTrace(
                "INCOME_BELOW",
                RuleOutcome.PASSED,
                "Income requirement satisfied"
            )
        )
    );

    assertThrows(UnsupportedOperationException.class, () ->
        evaluation.getTraces().add(
            new RuleTrace(
                "AGE_BETWEEN",
                RuleOutcome.PASSED,
                "Age requirement satisfied"
            )
        )
    );
}

}
