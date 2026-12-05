package com.eligibility.rules;

import com.eligibility.model.Applicant;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
public class CategoryRuleTest {

    private Applicant createApplicant(String category) {
        return new Applicant(
            "Test Applicant",
            "APP001",
            20,
            400000,
            85.0,
            category,
            "Government",
            "Andhra Pradesh",
            "B.Tech"
        );
    }
@Test
void shouldPassWhenCategoryIsAllowed() {
    CategoryRule rule = new CategoryRule(Set.of("SC", "ST"));
    Applicant applicant = createApplicant("SC");

    assertTrue(rule.evaluate(applicant));
}
@Test
void shouldPassForAnotherAllowedCategory() {
    CategoryRule rule = new CategoryRule(Set.of("SC", "ST"));
    Applicant applicant = createApplicant("ST");

    assertTrue(rule.evaluate(applicant));
}
@Test
void shouldFailWhenCategoryIsNotAllowed() {
    CategoryRule rule = new CategoryRule(Set.of("SC", "ST"));
    Applicant applicant = createApplicant("OBC");

    assertFalse(rule.evaluate(applicant));
}
@Test
void shouldRejectNullAllowedCategories() {
    assertThrows(IllegalArgumentException.class, () ->
        new CategoryRule(null)
    );
}
@Test
void shouldRejectEmptyAllowedCategories() {
    assertThrows(IllegalArgumentException.class, () ->
        new CategoryRule(Set.of())
    );
}
@Test
void shouldRejectNullCategoryInsideSet() {
    Set<String> categories = new HashSet<>(
        Arrays.asList("SC", null)
    );

    assertThrows(IllegalArgumentException.class, () ->
        new CategoryRule(categories)
    );
}
@Test
void shouldRejectBlankCategory() {
    assertThrows(IllegalArgumentException.class, () ->
        new CategoryRule(Set.of("SC", "   "))
    );
}
@Test
void shouldReturnCorrectFailureMessage() {
    CategoryRule rule = new CategoryRule(Set.of("SC", "ST"));

    assertTrue(
        rule.getFailureMessage().startsWith(
            "Applicant category is not among the permitted categories:"
        )
    );
}
@Test
void shouldProtectAllowedCategoriesFromExternalModification() {
    Set<String> categories = new HashSet<>();
    categories.add("SC");

    CategoryRule rule = new CategoryRule(categories);

    categories.add("OBC");

    assertFalse(rule.evaluate(createApplicant("OBC")));
}
@Test
void shouldListCategoriesInSortedOrderInMessages() {
    CategoryRule rule = new CategoryRule(Set.of("ST", "SC", "OBC"));

    assertTrue(rule.getFailureMessage().endsWith("[OBC, SC, ST]"));
    assertEquals(
        java.util.List.of("OBC", "SC", "ST"),
        java.util.List.copyOf(rule.getAllowedCategories())
    );
}
}