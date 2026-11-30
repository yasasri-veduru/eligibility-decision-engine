package com.eligibility.model;

import org.junit.jupiter.api.Test;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class DecisionTest {
    @Test
void shouldCreateDecisionWithValidData() {
    List<String> reasons = List.of(
        "Income criteria satisfied",
        "Academic criteria satisfied"
    );

    Decision decision = new Decision(
        DecisionStatus.ELIGIBLE,
        reasons,
        "1.0"
    );

    assertEquals(DecisionStatus.ELIGIBLE, decision.getStatus());
    assertEquals(reasons, decision.getReasons());
    assertEquals("1.0", decision.getPolicyVersion());
}
@Test
void shouldRejectNullStatus() {
    assertThrows(IllegalArgumentException.class, () ->
        new Decision(
            null,
            List.of("Income criteria satisfied"),
            "1.0"
        )
    );
}
@Test
void shouldRejectNullReasons() {
    assertThrows(IllegalArgumentException.class, () ->
        new Decision(DecisionStatus.ELIGIBLE, null, "1.0")
    );
}

@Test
void shouldRejectEmptyReasons() {
    assertThrows(IllegalArgumentException.class, () ->
        new Decision(DecisionStatus.ELIGIBLE, List.of(), "1.0")
    );
}

@Test
void shouldRejectNullReason() {
    assertThrows(IllegalArgumentException.class, () ->
        new Decision(
            DecisionStatus.ELIGIBLE,
            java.util.Arrays.asList("Income criteria satisfied", null),
            "1.0"
        )
    );
}

@Test
void shouldRejectBlankReason() {
    assertThrows(IllegalArgumentException.class, () ->
        new Decision(
            DecisionStatus.ELIGIBLE,
            List.of("   "),
            "1.0"
        )
    );
}

@Test
void shouldRejectNullPolicyVersion() {
    assertThrows(IllegalArgumentException.class, () ->
        new Decision(
            DecisionStatus.ELIGIBLE,
            List.of("Income criteria satisfied"),
            null
        )
    );
}

@Test
void shouldRejectBlankPolicyVersion() {
    assertThrows(IllegalArgumentException.class, () ->
        new Decision(
            DecisionStatus.ELIGIBLE,
            List.of("Income criteria satisfied"),
            "   "
        )
    );
}
@Test
void shouldProtectReasonsFromExternalModification() {
    List<String> reasons = new java.util.ArrayList<>();
    reasons.add("Income criteria satisfied");

    Decision decision = new Decision(
        DecisionStatus.ELIGIBLE,
        reasons,
        "1.0"
    );

    reasons.add("Academic criteria satisfied");

    assertEquals(1, decision.getReasons().size());
}
@Test
void shouldReturnUnmodifiableReasonsList() {
    Decision decision = new Decision(
        DecisionStatus.ELIGIBLE,
        List.of("Income criteria satisfied"),
        "1.0"
    );

    org.junit.jupiter.api.Assertions.assertThrows(
        UnsupportedOperationException.class,
        () -> decision.getReasons().add("Modified reason")
    );
}
}