package com.eligibility;

import com.eligibility.model.Applicant;
import com.eligibility.rules.AgeBetweenRule;
import com.eligibility.rules.AndRule;
import com.eligibility.rules.CategoryRule;
import com.eligibility.rules.IncomeBelowRule;
import com.eligibility.rules.MinimumMarksRule;
import com.eligibility.rules.NotRule;
import com.eligibility.rules.OrRule;
import com.eligibility.rules.Rule;
import com.eligibility.rules.XorRule;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class WhatIfVisitorTest {

    @Test
    void shouldSuggestIncomeReductionWhenApplicantExceedsLimit() {

        Applicant applicant = new Applicant(
            "Yash", "APP001", 20, 800000, 85.0,
            "GENERAL", "PRIVATE", "Andhra Pradesh", "B.Tech"
        );

        IncomeBelowRule rule = new IncomeBelowRule(600000);
        WhatIfVisitor visitor = new WhatIfVisitor(applicant);
        WhatIfResult result = rule.accept(visitor);

        assertEquals(
            WhatIfResult.Status.SUGGESTIONS_AVAILABLE,
            result.getStatus()
        );
        assertEquals(1, result.getAlternatives().size());

        SuggestedChange suggestion =
            result.getAlternatives().get(0).get(0);

        assertEquals("annualFamilyIncome", suggestion.getField());
        assertEquals(800000L, suggestion.getCurrentValue());
        assertTrue(suggestion.isChangeable());
        assertTrue(
            suggestion.getExplanation().contains(
                "Reduce annual family income"
            )
        );
    }

    @Test
    void shouldSuggestMarksImprovementWhenApplicantIsBelowMinimum() {

        Applicant applicant = new Applicant(
            "Yash", "APP002", 20, 400000, 65.0,
            "GENERAL", "PRIVATE", "Andhra Pradesh", "B.Tech"
        );

        MinimumMarksRule rule = new MinimumMarksRule(75.0);
        WhatIfVisitor visitor = new WhatIfVisitor(applicant);
        WhatIfResult result = rule.accept(visitor);

        assertEquals(
            WhatIfResult.Status.SUGGESTIONS_AVAILABLE,
            result.getStatus()
        );

        SuggestedChange suggestion =
            result.getAlternatives().get(0).get(0);

        assertEquals("academicPercentage", suggestion.getField());
        assertEquals(65.0, suggestion.getCurrentValue());
        assertTrue(suggestion.isChangeable());
        assertTrue(
            suggestion.getExplanation().contains(
                "Increase academic percentage"
            )
        );
    }

    @Test
    void shouldReturnImpossibleWhenCategoryCannotBeChanged() {

        Applicant applicant = new Applicant(
            "Yash", "APP003", 20, 400000, 85.0,
            "GENERAL", "PRIVATE", "Andhra Pradesh", "B.Tech"
        );

        CategoryRule rule = new CategoryRule(Set.of("SC", "ST"));
        WhatIfVisitor visitor = new WhatIfVisitor(applicant);
        WhatIfResult result = rule.accept(visitor);

        assertEquals(
            WhatIfResult.Status.IMPOSSIBLE,
            result.getStatus()
        );

        SuggestedChange suggestion =
            result.getAlternatives().get(0).get(0);

        assertEquals("category", suggestion.getField());
        assertFalse(suggestion.isChangeable());
    }

    @Test
    void shouldCombineChangesForAndRule() {

        Applicant applicant = new Applicant(
            "Yash", "APP004", 20, 800000, 65.0,
            "GENERAL", "PRIVATE", "Andhra Pradesh", "B.Tech"
        );

        AndRule rule = new AndRule(List.of(
            new IncomeBelowRule(600000),
            new MinimumMarksRule(75.0)
        ));

        WhatIfVisitor visitor = new WhatIfVisitor(applicant);
        WhatIfResult result = rule.accept(visitor);

        assertEquals(
            WhatIfResult.Status.SUGGESTIONS_AVAILABLE,
            result.getStatus()
        );
        assertEquals(1, result.getAlternatives().size());

        List<SuggestedChange> changes =
            result.getAlternatives().get(0);

        assertEquals(2, changes.size());

        assertTrue(changes.stream().anyMatch(
            change -> change.getField().equals("annualFamilyIncome")
        ));

        assertTrue(changes.stream().anyMatch(
            change -> change.getField().equals("academicPercentage")
        ));
    }

    @Test
    void shouldProvideAlternativePlansForOrRule() {

        Applicant applicant = new Applicant(
            "Yash", "APP005", 20, 800000, 65.0,
            "GENERAL", "PRIVATE", "Andhra Pradesh", "B.Tech"
        );

        OrRule rule = new OrRule(List.of(
            new IncomeBelowRule(600000),
            new MinimumMarksRule(75.0)
        ));

        WhatIfVisitor visitor = new WhatIfVisitor(applicant);
        WhatIfResult result = rule.accept(visitor);

        assertEquals(
            WhatIfResult.Status.SUGGESTIONS_AVAILABLE,
            result.getStatus()
        );
        assertEquals(2, result.getAlternatives().size());

        for (List<SuggestedChange> plan : result.getAlternatives()) {
            assertEquals(1, plan.size());
        }

        assertTrue(result.getAlternatives().stream().anyMatch(
            plan -> plan.get(0).getField().equals("annualFamilyIncome")
        ));

        assertTrue(result.getAlternatives().stream().anyMatch(
            plan -> plan.get(0).getField().equals("academicPercentage")
        ));
    }

    @Test
    void shouldReverseDesiredOutcomeForNotRule() {

        Applicant applicant = new Applicant(
            "Yash", "APP006", 20, 400000, 85.0,
            "GENERAL", "PRIVATE", "Andhra Pradesh", "B.Tech"
        );

        NotRule rule = new NotRule(new IncomeBelowRule(600000));
        WhatIfVisitor visitor = new WhatIfVisitor(applicant);
        WhatIfResult result = rule.accept(visitor);

        assertEquals(
            WhatIfResult.Status.SUGGESTIONS_AVAILABLE,
            result.getStatus()
        );

        SuggestedChange suggestion =
            result.getAlternatives().get(0).get(0);

        assertEquals("annualFamilyIncome", suggestion.getField());
        assertTrue(
            suggestion.getExplanation().contains(
                "Increase annual family income"
            )
        );
    }

    @Test
    void shouldCreateAlternativePlansForXorRule() {

        Applicant applicant = new Applicant(
            "Yash", "APP007", 20, 800000, 65.0,
            "GENERAL", "PRIVATE", "Andhra Pradesh", "B.Tech"
        );

        XorRule rule = new XorRule(List.of(
            new IncomeBelowRule(600000),
            new MinimumMarksRule(75.0)
        ));

        WhatIfVisitor visitor = new WhatIfVisitor(applicant);
        WhatIfResult result = rule.accept(visitor);

        assertEquals(
            WhatIfResult.Status.SUGGESTIONS_AVAILABLE,
            result.getStatus()
        );
        assertEquals(2, result.getAlternatives().size());

        for (List<SuggestedChange> plan : result.getAlternatives()) {
            assertEquals(1, plan.size());
        }
    }

    @Test
    void shouldReturnAlreadySatisfiedWhenIncomeRuleAlreadyPasses() {

        Applicant applicant = new Applicant(
            "Yash", "APP008", 20, 400000, 85.0,
            "GENERAL", "PRIVATE", "Andhra Pradesh", "B.Tech"
        );

        IncomeBelowRule rule = new IncomeBelowRule(600000);
        WhatIfVisitor visitor = new WhatIfVisitor(applicant);
        WhatIfResult result = rule.accept(visitor);

        assertEquals(
            WhatIfResult.Status.ALREADY_SATISFIED,
            result.getStatus()
        );
        assertEquals(1, result.getAlternatives().size());
        assertTrue(result.getAlternatives().get(0).isEmpty());
    }

    @Test
    void shouldSuggestChangesToMakeXorRuleFail() {

        Applicant applicant = new Applicant(
            "Rahul", "APP001", 21, 800000, 65.0,
            "GENERAL", "GOVERNMENT", "Andhra Pradesh", "B.Tech"
        );

        Rule xorRule = new XorRule(List.of(
            new IncomeBelowRule(600000),
            new MinimumMarksRule(75.0),
            new AgeBetweenRule(18, 25)
        ));

        WhatIfResult result =
            xorRule.accept(new WhatIfVisitor(applicant, false));

        assertEquals(
            WhatIfResult.Status.SUGGESTIONS_AVAILABLE,
            result.getStatus()
        );
        assertEquals(2, result.getAlternatives().size());

        assertTrue(result.getAlternatives().stream().anyMatch(
            plan -> plan.size() == 1 &&
                plan.get(0).getField().equals("annualFamilyIncome")
        ));

        assertTrue(result.getAlternatives().stream().anyMatch(
            plan -> plan.size() == 1 &&
                plan.get(0).getField().equals("academicPercentage")
        ));
    }

    @Test
    void shouldHandleNestedAndOrRules() {

        Applicant applicant = new Applicant(
            "Rahul", "APP001", 21, 800000, 65.0,
            "GENERAL", "GOVERNMENT", "Andhra Pradesh", "B.Tech"
        );

        Rule nestedRule = new AndRule(List.of(
            new IncomeBelowRule(600000),
            new OrRule(List.of(
                new MinimumMarksRule(75.0),
                new CategoryRule(Set.of("SC", "ST"))
            ))
        ));

        WhatIfResult result =
            nestedRule.accept(new WhatIfVisitor(applicant));

        assertEquals(
            WhatIfResult.Status.SUGGESTIONS_AVAILABLE,
            result.getStatus()
        );
        assertEquals(1, result.getAlternatives().size());

        List<SuggestedChange> plan = result.getAlternatives().get(0);

        assertEquals(2, plan.size());

        assertTrue(plan.stream().anyMatch(
            change -> change.getField().equals("annualFamilyIncome")
        ));

        assertTrue(plan.stream().anyMatch(
            change -> change.getField().equals("academicPercentage")
        ));
    }

    @Test
    void shouldHandleNestedOrAndRules() {

        Applicant applicant = new Applicant(
            "Rahul", "APP001", 21, 800000, 65.0,
            "GENERAL", "GOVERNMENT", "Andhra Pradesh", "B.Tech"
        );

        Rule nestedRule = new OrRule(List.of(
            new AndRule(List.of(
                new IncomeBelowRule(600000),
                new MinimumMarksRule(75.0)
            )),
            new CategoryRule(Set.of("SC", "ST"))
        ));

        WhatIfResult result =
            nestedRule.accept(new WhatIfVisitor(applicant));

        assertEquals(
            WhatIfResult.Status.SUGGESTIONS_AVAILABLE,
            result.getStatus()
        );
        assertEquals(1, result.getAlternatives().size());

        List<SuggestedChange> plan = result.getAlternatives().get(0);

        assertEquals(2, plan.size());

        assertTrue(plan.stream().anyMatch(
            change -> change.getField().equals("annualFamilyIncome")
        ));

        assertTrue(plan.stream().anyMatch(
            change -> change.getField().equals("academicPercentage")
        ));
    }

    @Test
    void shouldHandleNestedAndNotRules() {

        Applicant applicant = new Applicant(
            "Rahul", "APP001", 21, 800000, 65.0,
            "GENERAL", "GOVERNMENT", "Andhra Pradesh", "B.Tech"
        );

        Rule nestedRule = new AndRule(List.of(
            new IncomeBelowRule(600000),
            new NotRule(
                new CategoryRule(Set.of("GENERAL"))
            )
        ));

        WhatIfResult result =
            nestedRule.accept(new WhatIfVisitor(applicant));

        assertEquals(
            WhatIfResult.Status.IMPOSSIBLE,
            result.getStatus()
        );
    }

    @Test
    void shouldHandleNestedOrNotRules() {

        Applicant applicant = new Applicant(
            "Rahul", "APP001", 21, 800000, 65.0,
            "GENERAL", "GOVERNMENT", "Andhra Pradesh", "B.Tech"
        );

        Rule nestedRule = new OrRule(List.of(
            new NotRule(
                new CategoryRule(Set.of("GENERAL"))
            ),
            new IncomeBelowRule(600000)
        ));

        WhatIfResult result =
            nestedRule.accept(new WhatIfVisitor(applicant));

        assertEquals(
            WhatIfResult.Status.SUGGESTIONS_AVAILABLE,
            result.getStatus()
        );
        assertEquals(1, result.getAlternatives().size());
        assertEquals(1, result.getAlternatives().get(0).size());

        assertEquals(
            "annualFamilyIncome",
            result.getAlternatives().get(0).get(0).getField()
        );
    }

    @Test
    void shouldHandleDeeplyNestedAndOrNotRules() {

        Applicant applicant = new Applicant(
            "Rahul", "APP001", 21, 800000, 65.0,
            "GENERAL", "GOVERNMENT", "Andhra Pradesh", "B.Tech"
        );

        Rule nestedRule = new AndRule(List.of(
            new IncomeBelowRule(600000),
            new OrRule(List.of(
                new MinimumMarksRule(75.0),
                new NotRule(
                    new CategoryRule(Set.of("GENERAL"))
                )
            ))
        ));

        WhatIfResult result =
            nestedRule.accept(new WhatIfVisitor(applicant));

        assertEquals(
            WhatIfResult.Status.SUGGESTIONS_AVAILABLE,
            result.getStatus()
        );
        assertEquals(1, result.getAlternatives().size());

        List<SuggestedChange> plan = result.getAlternatives().get(0);

        assertEquals(2, plan.size());

        assertTrue(plan.stream().anyMatch(
            change -> change.getField().equals("annualFamilyIncome")
        ));

        assertTrue(plan.stream().anyMatch(
            change -> change.getField().equals("academicPercentage")
        ));
    }

    @Test
    void shouldHandleNestedXorOrAndRules() {

        Applicant applicant = new Applicant(
            "Rahul", "APP001", 17, 800000, 65.0,
            "GENERAL", "GOVERNMENT", "Andhra Pradesh", "B.Tech"
        );

        Rule nestedRule = new AndRule(List.of(
            new XorRule(List.of(
                new OrRule(List.of(
                    new IncomeBelowRule(600000),
                    new MinimumMarksRule(75.0)
                )),
                new AgeBetweenRule(18, 25)
            )),
            new AndRule(List.of(
                new CategoryRule(Set.of("GENERAL"))
            ))
        ));

        WhatIfResult result =
            nestedRule.accept(new WhatIfVisitor(applicant));

        assertEquals(
            WhatIfResult.Status.SUGGESTIONS_AVAILABLE,
            result.getStatus()
        );

        assertEquals(2, result.getAlternatives().size());

        assertTrue(result.getAlternatives().stream().anyMatch(
            plan -> plan.stream().anyMatch(
                change -> change.getField().equals("annualFamilyIncome")
            )
        ));

        assertTrue(result.getAlternatives().stream().anyMatch(
            plan -> plan.stream().anyMatch(
                change -> change.getField().equals("academicPercentage")
            )
        ));
    }

    @Test
    void shouldAvoidDuplicateSuggestionsForSameField() {

        Applicant applicant = new Applicant(
            "Rahul", "APP001", 21, 800000, 65.0,
            "GENERAL", "GOVERNMENT", "Andhra Pradesh", "B.Tech"
        );

        Rule nestedRule = new AndRule(List.of(
            new OrRule(List.of(
                new IncomeBelowRule(600000),
                new MinimumMarksRule(75.0)
            )),
            new IncomeBelowRule(600000)
        ));

        WhatIfResult result =
            nestedRule.accept(new WhatIfVisitor(applicant));

        assertEquals(
            WhatIfResult.Status.SUGGESTIONS_AVAILABLE,
            result.getStatus()
        );

        assertEquals(2, result.getAlternatives().size());

        for (List<SuggestedChange> plan : result.getAlternatives()) {

            long uniqueFields = plan.stream()
                .map(SuggestedChange::getField)
                .distinct()
                .count();

            assertEquals(plan.size(), uniqueFields);
        }
    }


    private static Applicant boundTestApplicant(long income, double marks) {
        return new Applicant(
            "Test", "APP100", 20, income, marks,
            "GENERAL", "PRIVATE", "Andhra Pradesh", "B.Tech"
        );
    }

    @Test
    void shouldKeepStricterUpperBoundForTwoIncomeLimits() {

        AndRule rule = new AndRule(List.of(
            new IncomeBelowRule(600000),
            new IncomeBelowRule(300000)
        ));

        WhatIfResult result =
            rule.accept(new WhatIfVisitor(boundTestApplicant(800000, 80.0)));

        assertEquals(
            WhatIfResult.Status.SUGGESTIONS_AVAILABLE,
            result.getStatus()
        );
        assertEquals(1, result.getAlternatives().size());

        List<SuggestedChange> plan = result.getAlternatives().get(0);

        assertEquals(1, plan.size());
        assertEquals("annualFamilyIncome", plan.get(0).getField());
        assertEquals("Below 300000", plan.get(0).getRequiredValue());
        assertEquals(300000.0, plan.get(0).getBound());
        assertEquals(
            SuggestedChange.Direction.BELOW,
            plan.get(0).getDirection()
        );
    }

    @Test
    void shouldKeepStricterBoundRegardlessOfOrder() {

        AndRule rule = new AndRule(List.of(
            new IncomeBelowRule(300000),
            new IncomeBelowRule(600000)
        ));

        WhatIfResult result =
            rule.accept(new WhatIfVisitor(boundTestApplicant(800000, 80.0)));

        assertEquals(
            WhatIfResult.Status.SUGGESTIONS_AVAILABLE,
            result.getStatus()
        );
        assertEquals(
            "Below 300000",
            result.getAlternatives().get(0).get(0).getRequiredValue()
        );
    }

    @Test
    void shouldKeepStricterLowerBoundForTwoMarksMinimums() {

        AndRule rule = new AndRule(List.of(
            new MinimumMarksRule(60.0),
            new MinimumMarksRule(75.0)
        ));

        WhatIfResult result =
            rule.accept(new WhatIfVisitor(boundTestApplicant(100000, 50.0)));

        assertEquals(
            WhatIfResult.Status.SUGGESTIONS_AVAILABLE,
            result.getStatus()
        );

        List<SuggestedChange> plan = result.getAlternatives().get(0);

        assertEquals(1, plan.size());
        assertEquals(75.0, plan.get(0).getBound());
        assertEquals(
            SuggestedChange.Direction.AT_LEAST,
            plan.get(0).getDirection()
        );
    }

    @Test
    void shouldNotDropAlternativesWhenBoundsAreMerged() {

        // OR of two alternatives, ANDed with a stricter income limit.
        AndRule rule = new AndRule(List.of(
            new OrRule(List.of(
                new IncomeBelowRule(600000),
                new MinimumMarksRule(90.0)
            )),
            new IncomeBelowRule(300000)
        ));

        WhatIfResult result =
            rule.accept(new WhatIfVisitor(boundTestApplicant(800000, 50.0)));

        assertEquals(
            WhatIfResult.Status.SUGGESTIONS_AVAILABLE,
            result.getStatus()
        );
        assertEquals(2, result.getAlternatives().size());
    }

    @Test
    void shouldReportImpossibleWhenLowerBoundMeetsUpperBound() {

        // Needs income below 300000 AND income at least 600000.
        AndRule rule = new AndRule(List.of(
            new IncomeBelowRule(300000),
            new NotRule(new IncomeBelowRule(600000))
        ));

        WhatIfResult result =
            rule.accept(new WhatIfVisitor(boundTestApplicant(400000, 80.0)));

        assertEquals(
            WhatIfResult.Status.IMPOSSIBLE,
            result.getStatus()
        );
    }

    @Test
    void shouldTreatSuggestionWithoutBoundAsNonNumeric() {

        SuggestedChange a = new SuggestedChange(
            "x", 1, "A", true, "a"
        );

        assertFalse(a.hasBound());
        assertNull(a.getBound());
        assertNull(a.getDirection());
    }

    @Test
    void shouldRequireBoundAndDirectionTogether() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new SuggestedChange(
                "x", 1, "A", true, "a", 5.0, null
            )
        );
    }
}