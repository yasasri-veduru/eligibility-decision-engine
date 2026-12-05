package com.eligibility;

import com.eligibility.model.Applicant;
import com.eligibility.rules.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class WhatIfVisitor implements RuleVisitor<WhatIfResult> {

    private final Applicant applicant;
    private final boolean desiredPass;

    public WhatIfVisitor(Applicant applicant) {
        this(applicant, true);
    }

    public WhatIfVisitor(Applicant applicant, boolean desiredPass) {

        if (applicant == null) {
            throw new IllegalArgumentException(
                "Applicant cannot be null"
            );
        }

        this.applicant = applicant;
        this.desiredPass = desiredPass;
    }

    @Override
    public WhatIfResult visitIncomeBelow(IncomeBelowRule rule) {

        long currentIncome = applicant.getAnnualFamilyIncome();
        long incomeLimit = rule.getIncomeLimit();

        boolean currentlyPasses = rule.evaluate(applicant);

        if (currentlyPasses == desiredPass) {
            return new WhatIfResult(
                WhatIfResult.Status.ALREADY_SATISFIED,
                List.of(List.of()),
                "The income rule already has the desired outcome."
            );
        }

        String requiredValue;
        String explanation;

        if (desiredPass) {
            requiredValue = "Below " + incomeLimit;
            explanation = "Reduce annual family income below " + incomeLimit;
        } else {
            requiredValue = "At least " + incomeLimit;
            explanation = "Increase annual family income to at least " + incomeLimit;
        }

        SuggestedChange suggestion = new SuggestedChange(
            "annualFamilyIncome",
            currentIncome,
            requiredValue,
            true,
            explanation,
            (double) incomeLimit,
            desiredPass
                ? SuggestedChange.Direction.BELOW
                : SuggestedChange.Direction.AT_LEAST
        );

        return new WhatIfResult(
            WhatIfResult.Status.SUGGESTIONS_AVAILABLE,
            List.of(List.of(suggestion)),
            "A change in annual family income is required."
        );
    }

    @Override
    public WhatIfResult visitMinimumMarks(MinimumMarksRule rule) {

        double currentMarks = applicant.getAcademicPercentage();
        double minimumMarks = rule.getMinimumPercentage();

        boolean currentlyPasses = rule.evaluate(applicant);

        if (currentlyPasses == desiredPass) {
            return new WhatIfResult(
                WhatIfResult.Status.ALREADY_SATISFIED,
                List.of(List.of()),
                "The marks rule already has the desired outcome."
            );
        }

        String requiredValue;
        String explanation;

        if (desiredPass) {
            requiredValue = "At least " + minimumMarks;
            explanation = "Increase academic percentage to at least " + minimumMarks;
        } else {
            requiredValue = "Below " + minimumMarks;
            explanation = "Reduce academic percentage below " + minimumMarks;
        }

        SuggestedChange suggestion = new SuggestedChange(
            "academicPercentage",
            currentMarks,
            requiredValue,
            true,
            explanation,
            minimumMarks,
            desiredPass
                ? SuggestedChange.Direction.AT_LEAST
                : SuggestedChange.Direction.BELOW
        );

        return new WhatIfResult(
            WhatIfResult.Status.SUGGESTIONS_AVAILABLE,
            List.of(List.of(suggestion)),
            "A change in academic percentage is required."
        );
    }

    @Override
    public WhatIfResult visitCategory(CategoryRule rule) {

        boolean currentlyPasses = rule.evaluate(applicant);

        if (currentlyPasses == desiredPass) {
            return new WhatIfResult(
                WhatIfResult.Status.ALREADY_SATISFIED,
                List.of(List.of()),
                "The category rule already has the desired outcome."
            );
        }

        String requiredValue = desiredPass
            ? rule.getAllowedCategories().toString()
            : "A category outside the allowed categories";

        SuggestedChange suggestion = new SuggestedChange(
            "category",
            applicant.getCategory(),
            requiredValue,
            false,
            "The category condition cannot be changed through the What-if engine."
        );

        return new WhatIfResult(
            WhatIfResult.Status.IMPOSSIBLE,
            List.of(List.of(suggestion)),
            "The requested category outcome cannot be achieved through supported profile changes."
        );
    }

    @Override
    public WhatIfResult visitAgeBetween(AgeBetweenRule rule) {

        boolean currentlyPasses = rule.evaluate(applicant);

        if (currentlyPasses == desiredPass) {
            return new WhatIfResult(
                WhatIfResult.Status.ALREADY_SATISFIED,
                List.of(List.of()),
                "The age rule already has the desired outcome."
            );
        }

        String requiredValue = desiredPass
            ? "Between " + rule.getMinimumAge()
                + " and " + rule.getMaximumAge()
            : "Outside the permitted age range";

        SuggestedChange suggestion = new SuggestedChange(
            "age",
            applicant.getAge(),
            requiredValue,
            false,
            "Age cannot be changed through the What-if engine."
        );

        return new WhatIfResult(
            WhatIfResult.Status.IMPOSSIBLE,
            List.of(List.of(suggestion)),
            "The requested age outcome cannot be achieved through supported profile changes."
        );
    }

    @Override
    public WhatIfResult visitAnd(AndRule rule) {

        List<List<SuggestedChange>> plans =
            new ArrayList<>();

        if (desiredPass) {

            plans.add(new ArrayList<>());

            for (Rule child : rule.getRules()) {

                WhatIfResult result =
                    child.accept(new WhatIfVisitor(applicant, true));

                if (result.getStatus() == WhatIfResult.Status.NEEDS_REVIEW) {
                    return new WhatIfResult(
                        WhatIfResult.Status.NEEDS_REVIEW,
                        List.of(),
                        "At least one condition requires manual verification."
                    );
                }

                if (result.getStatus() == WhatIfResult.Status.IMPOSSIBLE) {
                    return new WhatIfResult(
                        WhatIfResult.Status.IMPOSSIBLE,
                        result.getAlternatives(),
                        "At least one AND condition cannot be satisfied through supported profile changes."
                    );
                }

                List<List<SuggestedChange>> nextPlans =
                    new ArrayList<>();

                for (List<SuggestedChange> existing : plans) {

                    for (List<SuggestedChange> childPlan :
                            result.getAlternatives()) {

                        // Merge suggestions without duplicating fields.
                        List<SuggestedChange> merged =
                            mergeSuggestions(existing, childPlan);

                        if (merged != null) {
                            nextPlans.add(merged);
                        }
                    }
                }

                plans = nextPlans;

                if (plans.isEmpty()) {
                    return new WhatIfResult(
                        WhatIfResult.Status.IMPOSSIBLE,
                        List.of(),
                        "The AND conditions contain conflicting suggestions that cannot form a valid plan."
                    );
                }
            }

            for (List<SuggestedChange> plan : plans) {
                if (plan.isEmpty()) {
                    return new WhatIfResult(
                        WhatIfResult.Status.ALREADY_SATISFIED,
                        List.of(List.of()),
                        "All AND conditions are already satisfied."
                    );
                }
            }

        } else {

            for (Rule child : rule.getRules()) {

                WhatIfResult result =
                    child.accept(new WhatIfVisitor(applicant, false));

                if (result.getStatus() == WhatIfResult.Status.NEEDS_REVIEW) {
                    return new WhatIfResult(
                        WhatIfResult.Status.NEEDS_REVIEW,
                        List.of(),
                        "At least one condition requires manual verification."
                    );
                }

                if (result.getStatus() == WhatIfResult.Status.IMPOSSIBLE) {
                    continue;
                }

                for (List<SuggestedChange> plan :
                        result.getAlternatives()) {

                    if (plan.isEmpty()) {
                        return new WhatIfResult(
                            WhatIfResult.Status.ALREADY_SATISFIED,
                            List.of(List.of()),
                            "The AND condition already fails because at least one child condition fails."
                        );
                    }

                    plans.add(new ArrayList<>(plan));
                }
            }

            if (plans.isEmpty()) {
                return new WhatIfResult(
                    WhatIfResult.Status.IMPOSSIBLE,
                    List.of(),
                    "None of the AND conditions can be made to fail through supported profile changes."
                );
            }
        }

        return new WhatIfResult(
            WhatIfResult.Status.SUGGESTIONS_AVAILABLE,
            plans,
            desiredPass
                ? "All AND conditions can be satisfied using the suggested changes."
                : "At least one AND condition can be made to fail."
        );
    }

    @Override
    public WhatIfResult visitOr(OrRule rule) {

        List<List<SuggestedChange>> plans =
            new ArrayList<>();

        if (desiredPass) {

            boolean reviewRequired = false;

            for (Rule child : rule.getRules()) {

                WhatIfResult result =
                    child.accept(new WhatIfVisitor(applicant, true));

                if (result.getStatus() == WhatIfResult.Status.ALREADY_SATISFIED) {
                    return new WhatIfResult(
                        WhatIfResult.Status.ALREADY_SATISFIED,
                        List.of(List.of()),
                        "At least one OR condition is already satisfied."
                    );
                }

                if (result.getStatus() == WhatIfResult.Status.NEEDS_REVIEW) {
                    reviewRequired = true;
                    continue;
                }

                if (result.getStatus() == WhatIfResult.Status.IMPOSSIBLE) {
                    continue;
                }

                plans.addAll(result.getAlternatives());
            }

            if (!plans.isEmpty()) {
                return new WhatIfResult(
                    WhatIfResult.Status.SUGGESTIONS_AVAILABLE,
                    plans,
                    "Any one of the suggested alternatives can satisfy the OR condition."
                );
            }

            if (reviewRequired) {
                return new WhatIfResult(
                    WhatIfResult.Status.NEEDS_REVIEW,
                    List.of(),
                    "The OR condition requires manual verification."
                );
            }

            return new WhatIfResult(
                WhatIfResult.Status.IMPOSSIBLE,
                List.of(),
                "None of the OR conditions can be satisfied through supported profile changes."
            );

        } else {

            plans.add(new ArrayList<>());

            for (Rule child : rule.getRules()) {

                WhatIfResult result =
                    child.accept(new WhatIfVisitor(applicant, false));

                if (result.getStatus() == WhatIfResult.Status.NEEDS_REVIEW) {
                    return new WhatIfResult(
                        WhatIfResult.Status.NEEDS_REVIEW,
                        List.of(),
                        "At least one OR condition requires manual verification."
                    );
                }

                if (result.getStatus() == WhatIfResult.Status.IMPOSSIBLE) {
                    return new WhatIfResult(
                        WhatIfResult.Status.IMPOSSIBLE,
                        result.getAlternatives(),
                        "At least one OR condition cannot be made to fail through supported profile changes."
                    );
                }

                List<List<SuggestedChange>> nextPlans =
                    new ArrayList<>();

                for (List<SuggestedChange> existing : plans) {

                    for (List<SuggestedChange> childPlan :
                            result.getAlternatives()) {

                        List<SuggestedChange> merged =
                            mergeSuggestions(existing, childPlan);

                        if (merged != null) {
                            nextPlans.add(merged);
                        }
                    }
                }

                plans = nextPlans;

                if (plans.isEmpty()) {
                    return new WhatIfResult(
                        WhatIfResult.Status.IMPOSSIBLE,
                        List.of(),
                        "The OR conditions contain conflicting suggestions that cannot form a valid plan."
                    );
                }
            }

            for (List<SuggestedChange> plan : plans) {
                if (plan.isEmpty()) {
                    return new WhatIfResult(
                        WhatIfResult.Status.ALREADY_SATISFIED,
                        List.of(List.of()),
                        "All OR conditions already fail."
                    );
                }
            }
        }

        return new WhatIfResult(
            WhatIfResult.Status.SUGGESTIONS_AVAILABLE,
            plans,
            "All OR conditions can be made to fail using the suggested changes."
        );
    }

    @Override
    public WhatIfResult visitNot(NotRule rule) {

        WhatIfResult result =
            rule.getRule().accept(
                new WhatIfVisitor(applicant, !desiredPass)
            );

        return new WhatIfResult(
            result.getStatus(),
            result.getAlternatives(),
            "NOT rule evaluation: " + result.getExplanation()
        );
    }

    @Override
    public WhatIfResult visitXor(XorRule rule) {

        List<Rule> children = rule.getChildren();

        List<Boolean> currentStates =
            new ArrayList<>();

        int passingCount = 0;

        for (Rule child : children) {

            RuleOutcome outcome = child.evaluateOutcome(applicant);

            if (outcome == RuleOutcome.NEEDS_REVIEW) {
                return new WhatIfResult(
                    WhatIfResult.Status.NEEDS_REVIEW,
                    List.of(),
                    "At least one XOR condition requires manual verification."
                );
            }

            boolean passes = outcome == RuleOutcome.PASSED;
            currentStates.add(passes);

            if (passes) {
                passingCount++;
            }
        }

        boolean currentlyPasses = passingCount == 1;

        if (currentlyPasses == desiredPass) {
            return new WhatIfResult(
                WhatIfResult.Status.ALREADY_SATISFIED,
                List.of(List.of()),
                "The XOR rule already has the desired outcome."
            );
        }

        List<List<SuggestedChange>> plans =
            new ArrayList<>();

        boolean reviewRequired = false;

        if (desiredPass) {

            for (int passingCandidate = 0;
                    passingCandidate < children.size();
                    passingCandidate++) {

                List<List<SuggestedChange>> candidatePlans =
                    new ArrayList<>();

                candidatePlans.add(new ArrayList<>());

                boolean impossible = false;

                for (int i = 0; i < children.size(); i++) {

                    boolean targetPass = i == passingCandidate;

                    WhatIfResult result =
                        children.get(i).accept(
                            new WhatIfVisitor(applicant, targetPass)
                        );

                    if (result.getStatus() == WhatIfResult.Status.NEEDS_REVIEW) {
                        reviewRequired = true;
                        impossible = true;
                        break;
                    }

                    if (result.getStatus() == WhatIfResult.Status.IMPOSSIBLE) {
                        impossible = true;
                        break;
                    }

                    List<List<SuggestedChange>> nextPlans =
                        new ArrayList<>();

                    for (List<SuggestedChange> existing : candidatePlans) {

                        for (List<SuggestedChange> childPlan :
                                result.getAlternatives()) {

                            // Apply the same safe merging used by AND and OR.
                            List<SuggestedChange> merged =
                                mergeSuggestions(existing, childPlan);

                            if (merged != null) {
                                nextPlans.add(merged);
                            }
                        }
                    }

                    candidatePlans = nextPlans;

                    if (candidatePlans.isEmpty()) {
                        impossible = true;
                        break;
                    }
                }

                if (!impossible) {
                    plans.addAll(candidatePlans);
                }
            }

        } else {

            for (int i = 0; i < children.size(); i++) {

                boolean targetPass = !currentStates.get(i);

                WhatIfResult result =
                    children.get(i).accept(
                        new WhatIfVisitor(applicant, targetPass)
                    );

                if (result.getStatus() == WhatIfResult.Status.NEEDS_REVIEW) {
                    reviewRequired = true;
                    continue;
                }

                if (result.getStatus() == WhatIfResult.Status.IMPOSSIBLE) {
                    continue;
                }

                plans.addAll(result.getAlternatives());
            }
        }

        if (!plans.isEmpty()) {
            return new WhatIfResult(
                WhatIfResult.Status.SUGGESTIONS_AVAILABLE,
                plans,
                desiredPass
                    ? "The suggested plans make exactly one XOR condition pass."
                    : "The suggested plans make the XOR condition fail."
            );
        }

        if (reviewRequired) {
            return new WhatIfResult(
                WhatIfResult.Status.NEEDS_REVIEW,
                List.of(),
                "The XOR condition requires manual verification."
            );
        }

        return new WhatIfResult(
            WhatIfResult.Status.IMPOSSIBLE,
            List.of(),
            "The requested XOR outcome cannot be achieved through supported profile changes."
        );
    }

    @Override
    public WhatIfResult visitNamed(NamedRule rule) {
        return rule.getDelegate().accept(this);
    }

    @Override
    public WhatIfResult visitUnknown(Rule rule) {

        return new WhatIfResult(
            WhatIfResult.Status.NEEDS_REVIEW,
            List.of(),
            "What-if analysis is not supported for rule type: "
                + rule.getRuleName()
        );
    }

    /**
     * Combines two partial plans into one, or returns null when they
     * cannot both hold. Numeric bounds on the same field are merged by
     * keeping the stricter bound; a lower and an upper bound on the same
     * field conflict only when no value can satisfy both.
     */
    private List<SuggestedChange> mergeSuggestions(
            List<SuggestedChange> existing,
            List<SuggestedChange> additions) {

        List<SuggestedChange> merged =
            new ArrayList<>(existing);

        for (SuggestedChange addition : additions) {

            if (!mergeOne(merged, addition)) {
                return null;
            }
        }

        return merged;
    }

    private boolean mergeOne(
            List<SuggestedChange> merged,
            SuggestedChange addition) {

        if (!addition.hasBound()) {

            for (SuggestedChange current : merged) {

                if (current.getField().equals(addition.getField())) {

                    // Non-numeric suggestions must agree exactly.
                    return Objects.equals(
                        current.getRequiredValue(),
                        addition.getRequiredValue()
                    );
                }
            }

            merged.add(addition);
            return true;
        }

        int sameDirectionIndex = -1;

        for (int i = 0; i < merged.size(); i++) {

            SuggestedChange current = merged.get(i);

            if (!current.getField().equals(addition.getField())) {
                continue;
            }

            if (!current.hasBound()) {
                // A numeric bound cannot be combined with a non-numeric one.
                return false;
            }

            if (current.getDirection() == addition.getDirection()) {
                sameDirectionIndex = i;
            }
        }

        // Keep the stricter of two bounds in the same direction.
        SuggestedChange effective = addition;

        if (sameDirectionIndex >= 0
                && !addition.isStricterThan(merged.get(sameDirectionIndex))) {
            effective = merged.get(sameDirectionIndex);
        }

        // A lower and an upper bound must leave room for a value:
        // lower <= value < upper, so lower must be < upper.
        for (SuggestedChange current : merged) {

            if (!current.getField().equals(effective.getField())
                    || !current.hasBound()
                    || current.getDirection() == effective.getDirection()) {
                continue;
            }

            SuggestedChange lower =
                effective.getDirection() == SuggestedChange.Direction.AT_LEAST
                    ? effective : current;

            SuggestedChange upper =
                lower == effective ? current : effective;

            if (lower.getBound() >= upper.getBound()) {
                return false;
            }
        }

        if (sameDirectionIndex >= 0) {
            merged.set(sameDirectionIndex, effective);
        } else {
            merged.add(effective);
        }

        return true;
    }
}