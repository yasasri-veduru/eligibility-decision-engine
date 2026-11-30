package com.eligibility.engine;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class RuleResultTest {

    @Test
    void shouldCreateValidRuleResult() {
        RuleResult result = new RuleResult(
            "IncomeBelowRule",
            true,
            "Income condition satisfied"
        );

        assertEquals("IncomeBelowRule", result.getRuleName());
        assertTrue(result.isPassed());
        assertEquals("Income condition satisfied", result.getMessage());
    }

    @Test
    void shouldRejectNullRuleName() {
        assertThrows(IllegalArgumentException.class, () ->
            new RuleResult(null, true, "Valid message")
        );
    }

    @Test
    void shouldRejectBlankRuleName() {
        assertThrows(IllegalArgumentException.class, () ->
            new RuleResult("  ", true, "Valid message")
        );
    }

    @Test
    void shouldRejectNullMessage() {
        assertThrows(IllegalArgumentException.class, () ->
            new RuleResult("IncomeBelowRule", true, null)
        );
    }

    @Test
    void shouldRejectBlankMessage() {
        assertThrows(IllegalArgumentException.class, () ->
            new RuleResult("IncomeBelowRule", true, "  ")
        );
    }
}