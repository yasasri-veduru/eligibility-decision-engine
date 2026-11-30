
package com.eligibility.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

public class ApplicantTest {
    @Test
    void shouldCreateApplicantWithValidData() {
        Applicant applicant = new Applicant(
            "Yash",
            "A101",
            20,
            500000L,
            85.5,
            "General",
            "Government",
            "Andhra Pradesh",
            "B.Tech"
        );
        assertEquals("Yash", applicant.getName());
        assertEquals(20, applicant.getAge());
        assertEquals(500000L, applicant.getAnnualFamilyIncome());
    }
    @Test
    void shouldRejectNegativeAge() {
        assertThrows(IllegalArgumentException.class, () -> new Applicant(
            "Yash",
            "A101",
            -1,
            500000L,
            85.5,
            "General",
            "Government",
            "Andhra Pradesh",
            "B.Tech"
        ));
    }
    @Test 
    void shouldRejectNegativeIncome() {
        assertThrows(IllegalArgumentException.class, () -> new Applicant(
            "Yash",
            "A101",
            20,
            -500000L,
            85.5,
            "General",
            "Government",
            "Andhra Pradesh",
            "B.Tech"
        ));
    }
    @Test 
    void shouldRejectInvalidAcademicPercentage() {
        assertThrows(IllegalArgumentException.class, () -> new Applicant(
            "Yash",
            "A101",
            20,
            500000L,
            105.0,
            "General",
            "Government",
            "Andhra Pradesh",
            "B.Tech"
        ));
    }
    @Test 
    void shouldRejectNullName() {
        assertThrows(IllegalArgumentException.class, () -> new Applicant(
            null,
            "A101",
            20,
            500000L,
            85.5,
            "General",
            "Government",
            "Andhra Pradesh",
            "B.Tech"
        ));
    }
    @Test 
    void shouldRejectBlankApplicantName() {
        assertThrows(IllegalArgumentException.class, () -> new Applicant(
            "   ",
            "A101",
            20,
            500000L,
            85.5,
            "General",
            "Government",
            "Andhra Pradesh",
            "B.Tech"
        ));
    }
    @Test 
    void shouldRejectNullApplicantId() {
        assertThrows(IllegalArgumentException.class, () -> new Applicant(
            "Yash",
            null,
            20,
            500000L,
            85.5,
            "General",
            "Government",
            "Andhra Pradesh",
            "B.Tech"
        ));
    }
    @Test
    void shouldAcceptMaximumAcademicPercentage() {
        assertDoesNotThrow(() -> new Applicant(
            "Yash", "A101", 20, 500000L, 100.0,
            "General", "Government", "Andhra Pradesh", "B.Tech"
        ));
    }
    @Test
    void shouldAcceptMinimumAcademicPercentage() {
        assertDoesNotThrow(() -> new Applicant(
        "Yash", "A101", 20, 500000L, 0.0,
        "General", "Government", "Andhra Pradesh", "B.Tech"
    ));
}
}
