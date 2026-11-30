package com.eligibility.rules;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import com.eligibility.model.Applicant;

public class IncomeBelowRuleTest {
    private Applicant createApplicant(long income) {
    return new Applicant(
        "Test Applicant",
        "APP001",
        20,
        income,
        85.0,
        "General",
        "Government",
        "Andhra Pradesh",
        "B.Tech"
    );
}
@Test
void shouldPassWhenIncomeIsBelowLimit() {
    IncomeBelowRule rule = new IncomeBelowRule(600000);
    Applicant applicant = createApplicant(400000);

    assertTrue(rule.evaluate(applicant));
}
@Test
void shouldFailWhenIncomeEqualsLimit() {
    IncomeBelowRule rule = new IncomeBelowRule(600000);
    Applicant applicant = createApplicant(600000);

    assertFalse(rule.evaluate(applicant));
}
@Test
void shouldFailWhenIncomeIsAboveLimit() {
    IncomeBelowRule rule = new IncomeBelowRule(600000);
    Applicant applicant = createApplicant(800000);

    assertFalse(rule.evaluate(applicant));
}
@Test
void shouldRejectNegativeIncomeLimit() {
    assertThrows(IllegalArgumentException.class, () ->
        new IncomeBelowRule(-1000)
    );
}
@Test
void shouldRejectNullApplicant() {
    IncomeBelowRule rule = new IncomeBelowRule(600000);

    assertThrows(IllegalArgumentException.class, () ->
        rule.evaluate(null)
    );
}
@Test
void shouldReturnCorrectFailureMessage() {
    IncomeBelowRule rule = new IncomeBelowRule(600000);

    assertEquals(
        "Annual family income must be below INR600000",
        rule.getFailureMessage()
    );
}
}
