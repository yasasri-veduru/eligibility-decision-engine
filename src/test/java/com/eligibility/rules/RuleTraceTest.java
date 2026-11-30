package com.eligibility.rules;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RuleTraceTest {

    @Test
    void shouldCreateRuleTrace() {

        RuleTrace trace = new RuleTrace(
            "INCOME_BELOW",
            RuleOutcome.FAILED,
            "Annual income exceeds the permitted limit"
        );

        assertEquals("INCOME_BELOW", trace.getRuleName());
        assertEquals(RuleOutcome.FAILED, trace.getOutcome());
        assertEquals(
            "Annual income exceeds the permitted limit",
            trace.getMessage()
        );
    }

    @Test
    void shouldRejectNullRuleName() {

        assertThrows(IllegalArgumentException.class, () ->
            new RuleTrace(
                null,
                RuleOutcome.PASSED,
                "Valid message"
            )
        );
    }

    @Test
    void shouldRejectBlankRuleName() {

        assertThrows(IllegalArgumentException.class, () ->
            new RuleTrace(
                " ",
                RuleOutcome.PASSED,
                "Valid message"
            )
        );
    }

    @Test
    void shouldRejectNullOutcome() {

        assertThrows(IllegalArgumentException.class, () ->
            new RuleTrace(
                "INCOME_BELOW",
                null,
                "Valid message"
            )
        );
    }

    @Test
    void shouldRejectNullMessage() {

        assertThrows(IllegalArgumentException.class, () ->
            new RuleTrace(
                "INCOME_BELOW",
                RuleOutcome.PASSED,
                null
            )
        );
    }

    @Test
    void shouldRejectBlankMessage() {

        assertThrows(IllegalArgumentException.class, () ->
            new RuleTrace(
                "INCOME_BELOW",
                RuleOutcome.PASSED,
                " "
            )
        );
    }
}
