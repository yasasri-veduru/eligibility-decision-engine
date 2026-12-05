package com.eligibility;

import java.util.ArrayList;
import java.util.List;

public class WhatIfResult {

   public enum Status {
    ALREADY_ELIGIBLE,
    ALREADY_SATISFIED,
    SUGGESTIONS_AVAILABLE,
    IMPOSSIBLE,
    NEEDS_REVIEW
}

    private final Status status;
    private final List<List<SuggestedChange>> alternatives;
    private final String explanation;

    public WhatIfResult(
            Status status,
            List<List<SuggestedChange>> alternatives,
            String explanation) {

        if (status == null) {
            throw new IllegalArgumentException(
                "What-if status cannot be null"
            );
        }

        if (alternatives == null) {
            throw new IllegalArgumentException(
                "Alternatives cannot be null"
            );
        }

        if (explanation == null || explanation.isBlank()) {
            throw new IllegalArgumentException(
                "Explanation cannot be null or blank"
            );
        }

        List<List<SuggestedChange>> copiedAlternatives =
            new ArrayList<>();

        for (List<SuggestedChange> alternative : alternatives) {

            if (alternative == null) {
                throw new IllegalArgumentException(
                    "An alternative cannot be null"
                );
            }

            copiedAlternatives.add(List.copyOf(alternative));
        }

        this.status = status;
        this.alternatives = List.copyOf(copiedAlternatives);
        this.explanation = explanation;
    }

    public Status getStatus() {
        return status;
    }

    public List<List<SuggestedChange>> getAlternatives() {
        return alternatives;
    }

    public String getExplanation() {
        return explanation;
    }
}