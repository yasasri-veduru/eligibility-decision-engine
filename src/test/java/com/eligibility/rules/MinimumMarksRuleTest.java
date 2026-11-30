package com.eligibility.rules;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import com.eligibility.model.Applicant;

public class MinimumMarksRuleTest {

    private Applicant createApplicant(double percentage) {
        return new Applicant(
            "Test Applicant",
            "APP001",
            20,
            400000,
            percentage,
            "General",
            "Government",
            "Andhra Pradesh",
            "B.Tech"
        );
    }
@Test
void shouldPassWhenMarksAreAboveMinimum() {
    MinimumMarksRule rule = new MinimumMarksRule(75.0);
    Applicant applicant = createApplicant(85.0);

    assertTrue(rule.evaluate(applicant));
}
@Test
void shouldPassWhenMarksEqualMinimum() {
    MinimumMarksRule rule = new MinimumMarksRule(75.0);
    Applicant applicant = createApplicant(75.0);

    assertTrue(rule.evaluate(applicant));
}
@Test
void shouldFailWhenMarksAreBelowMinimum() {
    MinimumMarksRule rule = new MinimumMarksRule(75.0);
    Applicant applicant = createApplicant(74.9);

    assertFalse(rule.evaluate(applicant));
}
@Test
void shouldRejectInvalidMinimumPercentage() {
    assertThrows(IllegalArgumentException.class, () ->
        new MinimumMarksRule(101.0)
    );
}
@Test
void shouldRejectNullApplicant() {
    MinimumMarksRule rule = new MinimumMarksRule(75.0);

    assertThrows(IllegalArgumentException.class, () ->
        rule.evaluate(null)
    );
}
@Test
void shouldReturnCorrectFailureMessage() {
    MinimumMarksRule rule = new MinimumMarksRule(75.0);

    assertEquals(
        "Academic percentage must be at least 75.0%",
        rule.getFailureMessage()
    );
}
}
