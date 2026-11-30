package com.eligibility.rules;

import com.eligibility.model.Applicant;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
public class AgeBetweenRuleTest {

    private Applicant createApplicant(int age) {
        return new Applicant(
            "Test Applicant",
            "APP001",
            age,
            400000,
            85.0,
            "General",
            "Government",
            "Andhra Pradesh",
            "B.Tech"
        );
    }
@Test
void shouldPassWhenAgeIsWithinRange() {
    AgeBetweenRule rule = new AgeBetweenRule(18, 25);
    Applicant applicant = createApplicant(21);

    assertTrue(rule.evaluate(applicant));
}
@Test
void shouldPassWhenAgeEqualsMinimum() {
    AgeBetweenRule rule = new AgeBetweenRule(18, 25);
    Applicant applicant = createApplicant(18);

    assertTrue(rule.evaluate(applicant));
}
@Test
void shouldPassWhenAgeEqualsMaximum() {
    AgeBetweenRule rule = new AgeBetweenRule(18, 25);
    Applicant applicant = createApplicant(25);

    assertTrue(rule.evaluate(applicant));
}
@Test
void shouldFailWhenAgeIsBelowRange() {
    AgeBetweenRule rule = new AgeBetweenRule(18, 25);
    Applicant applicant = createApplicant(17);

    assertFalse(rule.evaluate(applicant));
}
@Test
void shouldFailWhenAgeIsAboveRange() {
    AgeBetweenRule rule = new AgeBetweenRule(18, 25);
    Applicant applicant = createApplicant(26);

    assertFalse(rule.evaluate(applicant));
}
@Test
void shouldRejectNegativeMinimumAge() {
    assertThrows(IllegalArgumentException.class, () ->
        new AgeBetweenRule(-1, 25)
    );
}
@Test
void shouldRejectInvalidAgeRange() {
    assertThrows(IllegalArgumentException.class, () ->
        new AgeBetweenRule(30, 20)
    );
}
@Test
void shouldRejectNullApplicant() {
    AgeBetweenRule rule = new AgeBetweenRule(18, 25);

    assertThrows(IllegalArgumentException.class, () ->
        rule.evaluate(null)
    );
}
@Test
void shouldReturnCorrectFailureMessage() {
    AgeBetweenRule rule = new AgeBetweenRule(18, 25);

    assertEquals(
        "Applicant age must be between 18 and 25 years",
        rule.getFailureMessage()
    );
}
}