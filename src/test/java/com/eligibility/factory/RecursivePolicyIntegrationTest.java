
package com.eligibility.factory;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.eligibility.config.PolicyLoader;
import com.eligibility.config.PolicyValidator;
import com.eligibility.config.SchemePolicy;
import com.eligibility.engine.AllMustPassStrategy;
import com.eligibility.engine.DecisionStrategy;
import com.eligibility.engine.EvaluationResult;
import com.eligibility.engine.RuleEngine;
import com.eligibility.model.Applicant;
import com.eligibility.model.Decision;
import com.eligibility.model.DecisionStatus;
import com.eligibility.rules.Rule;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RecursivePolicyIntegrationTest {

    private static final String POLICY_JSON = """
        {
          "schemeName": "Merit Scholarship",
          "policyVersion": "2.0",
          "rules": [
            {
              "type": "AND",
              "parameters": {},
              "children": [
                {
                  "type": "INCOME_BELOW",
                  "parameters": {
                    "limit": 600000
                  }
                },
                {
                  "type": "OR",
                  "parameters": {},
                  "children": [
                    {
                      "type": "MINIMUM_MARKS",
                      "parameters": {
                        "minimum": 85.0
                      }
                    },
                    {
                      "type": "CATEGORY",
                      "parameters": {
                        "allowed": ["SC", "ST"]
                      }
                    }
                  ]
                }
              ]
            }
          ]
        }
        """;

    @Test
    void shouldDeserializeBuildAndEvaluateNestedPolicy() throws Exception {

        // 1. Deserialize JSON into a policy
        ObjectMapper mapper = new ObjectMapper();

        SchemePolicy policy = mapper.readValue(
            POLICY_JSON,
            SchemePolicy.class
        );

        assertNotNull(policy);
        assertEquals("Merit Scholarship", policy.getSchemeName());
        assertEquals("2.0", policy.getPolicyVersion());

        // 2. Validate the policy
        PolicyValidator validator = new PolicyValidator();

        assertDoesNotThrow(
            () -> validator.validate(policy)
        );

        // 3. Build recursive rules
        RuleFactory factory = new RuleFactory();

        PolicyRuleBuilder builder =
            new PolicyRuleBuilder(factory);

        List<Rule> rules = builder.buildRules(policy);

        assertEquals(1, rules.size());

        // 4. Create applicant
        Applicant applicant = new Applicant(
            "Test Applicant",
            "APP001",
            20,
            400000,
            78.0,
            "SC",
            "Government",
            "Andhra Pradesh",
            "B.Tech"
        );

        // 5. Construct engine using the actual project API
        RuleEngine engine = new RuleEngine(
            rules,
            new AllMustPassStrategy(),
            policy.getPolicyVersion()
        );

        EvaluationResult result = engine.evaluate(applicant);

        assertNotNull(result);
        assertTrue(result.isPassed());
    }

    @Test
    void shouldEvaluateRelaxedScholarshipForDifferentCategories()
            throws Exception {

        // 1. Load the actual relaxed scholarship JSON resource
        PolicyLoader policyLoader = new PolicyLoader();

        SchemePolicy policy = policyLoader.load(
            "schemes/relaxed-scholarship.json"
        );

        assertEquals(
            "Merit Scholarship (Relaxed)",
            policy.getSchemeName()
        );

        assertEquals("2.0", policy.getPolicyVersion());

        // 2. Validate the policy
        PolicyValidator validator = new PolicyValidator();

        assertDoesNotThrow(
            () -> validator.validate(policy)
        );

        // 3. Build rules from the JSON configuration
        RuleFactory factory = new RuleFactory();

        PolicyRuleBuilder builder =
            new PolicyRuleBuilder(factory);

        List<Rule> rules = builder.buildRules(policy);

        // 4. Create the decision engine
        DecisionStrategy strategy = new AllMustPassStrategy();

        RuleEngine engine = new RuleEngine(
            rules,
            strategy,
            policy.getPolicyVersion()
        );

        // 5. SC applicant: income condition fails,
        // but category condition passes.
        Applicant scApplicant = new Applicant(
            "SC Applicant",
            "APP002",
            20,
            820000,
            78.0,
            "SC",
            "Government",
            "Andhra Pradesh",
            "B.Tech"
        );

        Decision scDecision = engine.decide(scApplicant);

        assertEquals(
            DecisionStatus.ELIGIBLE,
            scDecision.getStatus()
        );

        assertEquals(
            "2.0",
            scDecision.getPolicyVersion()
        );

        // 6. GENERAL applicant: both income and category
        // conditions fail, so the OR condition fails.
        Applicant generalApplicant = new Applicant(
            "General Applicant",
            "APP003",
            20,
            820000,
            78.0,
            "GENERAL",
            "Government",
            "Andhra Pradesh",
            "B.Tech"
        );

        Decision generalDecision = engine.decide(generalApplicant);

        assertEquals(
            DecisionStatus.NOT_ELIGIBLE,
            generalDecision.getStatus()
        );

        assertEquals(
            "2.0",
            generalDecision.getPolicyVersion()
        );
    }
}
