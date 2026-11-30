
package com.eligibility;

import com.eligibility.config.PolicyLoader;
import com.eligibility.config.SchemePolicy;
import com.eligibility.engine.AllMustPassStrategy;
import com.eligibility.engine.DecisionStrategy;
import com.eligibility.engine.EvaluationResult;
import com.eligibility.engine.RuleEngine;
import com.eligibility.engine.RuleResult;
import com.eligibility.factory.PolicyRuleBuilder;
import com.eligibility.factory.RuleFactory;
import com.eligibility.model.Applicant;
import com.eligibility.model.Decision;
import com.eligibility.model.DecisionStatus;
import com.eligibility.rules.*;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class PolicyIntegrationTest {

    private final PolicyLoader policyLoader = new PolicyLoader();

    private final PolicyRuleBuilder ruleBuilder =
        new PolicyRuleBuilder(new RuleFactory());

    private final DecisionStrategy strategy =
        new AllMustPassStrategy();

    private RuleEngine createRuleEngine() throws IOException {

        SchemePolicy policy = policyLoader.load(
            "schemes/merit-scholarship.json"
        );

        return new RuleEngine(
            ruleBuilder.buildRules(policy),
            strategy,
            policy.getPolicyVersion()
        );
    }

    private Applicant createApplicant(
        long income,
        double marks,
        String category
    ) {
        return new Applicant(
            "Test Applicant",
            "APP001",
            21,
            income,
            marks,
            category,
            "GOVERNMENT",
            "Andhra Pradesh",
            "B.Tech"
        );
    }

    private RuleEngine createEngineWithRules(List<Rule> rules) {

        return new RuleEngine(
            rules,
            strategy,
            "TEST-1.0"
        );
    }

    private Rule createReviewRule() {

        return new Rule() {

            @Override
            public boolean evaluate(Applicant applicant) {
                return false;
            }

            @Override
            public RuleOutcome evaluateOutcome(Applicant applicant) {
                return RuleOutcome.NEEDS_REVIEW;
            }

            @Override
            public String getFailureMessage() {
                return "Verification failed";
            }

            @Override
            public String getReviewMessage() {
                return "Manual verification required";
            }
        };
    }

    // Existing policy integration tests

    @Test
    void shouldReturnEligibleForQualifiedApplicant() throws IOException {

        RuleEngine engine = createRuleEngine();

        Applicant applicant = new Applicant(
            "Rahul",
            "APP001",
            21,
            450000,
            85.5,
            "GENERAL",
            "GOVERNMENT",
            "Andhra Pradesh",
            "B.Tech"
        );

        Decision decision = engine.decide(applicant);

        assertEquals(DecisionStatus.ELIGIBLE, decision.getStatus());
        assertEquals("1.0", decision.getPolicyVersion());

        assertEquals(
            List.of("All eligibility conditions satisfied."),
            decision.getReasons()
        );
    }

    @Test
    void shouldRejectApplicantWhoFailsMultipleRules() throws IOException {

        RuleEngine engine = createRuleEngine();

        Applicant applicant = new Applicant(
            "Rahul",
            "APP002",
            21,
            800000,
            65.0,
            "GENERAL",
            "GOVERNMENT",
            "Andhra Pradesh",
            "B.Tech"
        );

        Decision decision = engine.decide(applicant);

        assertEquals(DecisionStatus.NOT_ELIGIBLE, decision.getStatus());
        assertEquals("1.0", decision.getPolicyVersion());

        assertEquals(2, decision.getReasons().size());

        assertTrue(
            decision.getReasons().get(0).contains("income")
        );

        assertTrue(
            decision.getReasons().get(1).contains("percentage")
        );
    }

    @Test
    void shouldLoadPolicyAndBuildExpectedRules() throws IOException {

        SchemePolicy policy = policyLoader.load(
            "schemes/merit-scholarship.json"
        );

        assertEquals("Merit Scholarship", policy.getSchemeName());
        assertEquals("1.0", policy.getPolicyVersion());

        List<Rule> rules = ruleBuilder.buildRules(policy);

        assertEquals(3, rules.size());

        assertEquals("INCOME_BELOW", rules.get(0).getRuleName());
        assertEquals("MINIMUM_MARKS", rules.get(1).getRuleName());
        assertEquals("AGE_BETWEEN", rules.get(2).getRuleName());
    }

    @Test
    void shouldRejectInvalidPolicyBeforeBuildingRules() {

        SchemePolicy invalidPolicy = new SchemePolicy(
            "Merit Scholarship",
            "1.0",
            List.of()
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> ruleBuilder.buildRules(invalidPolicy)
        );
    }

    // Nested composite integration tests

    @Test
    void shouldReturnEligibleWhenNestedOrRulePasses() {

        Rule nestedRule = new AndRule(List.of(
            new IncomeBelowRule(600000),

            new OrRule(List.of(
                new MinimumMarksRule(90),
                new CategoryRule(Set.of("SC", "ST"))
            ))
        ));

        RuleEngine engine = createEngineWithRules(
            List.of(nestedRule)
        );

        Applicant applicant = createApplicant(
            450000,
            80,
            "SC"
        );

        Decision decision = engine.decide(applicant);

        assertEquals(DecisionStatus.ELIGIBLE, decision.getStatus());
    }

    @Test
    void shouldReturnNotEligibleWhenNestedConditionsFail() {

        Rule nestedRule = new AndRule(List.of(
            new IncomeBelowRule(600000),

            new OrRule(List.of(
                new MinimumMarksRule(90),
                new CategoryRule(Set.of("SC", "ST"))
            ))
        ));

        RuleEngine engine = createEngineWithRules(
            List.of(nestedRule)
        );

        Applicant applicant = createApplicant(
            450000,
            80,
            "GENERAL"
        );

        Decision decision = engine.decide(applicant);

        assertEquals(
            DecisionStatus.NOT_ELIGIBLE,
            decision.getStatus()
        );
    }

    @Test
    void shouldPreserveNeedsReviewThroughNestedNotAndRules() {

        Rule nestedRule = new NotRule(
            new AndRule(List.of(
                new IncomeBelowRule(600000),
                createReviewRule()
            ))
        );

        RuleEngine engine = createEngineWithRules(
            List.of(nestedRule)
        );

        Applicant applicant = createApplicant(
            450000,
            80,
            "GENERAL"
        );

        Decision decision = engine.decide(applicant);

        assertEquals(
            DecisionStatus.NEEDS_REVIEW,
            decision.getStatus()
        );

        assertEquals(
            List.of("Manual verification required"),
            decision.getReasons()
        );
    }

    @Test
    void shouldGenerateAuditLogFromLoadedPolicy() throws IOException {

        RuleEngine engine = createRuleEngine();

        EvaluationResult result = engine.evaluate(
            createApplicant(450000, 85.5, "GENERAL")
        );

        assertEquals(3, result.getRuleResults().size());
        assertEquals(3, result.getAuditLog().size());

        assertEquals(
            List.of(
                "INCOME_BELOW",
                "MINIMUM_MARKS",
                "AGE_BETWEEN"
            ),
            result.getAuditLog().stream()
                .map(RuleResult::getRuleName)
                .toList()
        );

        assertTrue(
            result.getAuditLog().stream()
                .allMatch(entry -> entry.getEvaluatedAt() != null)
        );
    }

}
