package com.eligibility.engine;

import com.eligibility.model.Decision;

public interface DecisionStrategy {

    Decision decide(EvaluationResult evaluationResult, String policyVersion);
}