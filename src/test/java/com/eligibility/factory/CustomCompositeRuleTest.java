
package com.eligibility.factory;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.eligibility.config.PolicyValidator;
import com.eligibility.config.SchemePolicy;
import com.eligibility.model.Applicant;
import com.eligibility.rules.Rule;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CustomCompositeRuleTest {

    @Test
    void shouldSupportCustomXorWithoutChangingRuleFactory()
            throws Exception {

        // Register XOR externally. RuleFactory itself is not modified.
        RuleFactory factory = new RuleFactory();

        factory.registerComposite(
            "XOR",
            2,
            Integer.MAX_VALUE,
            children -> new com.eligibility.rules.XorRule(children)
        );

        String policyJson = """
            {
              "schemeName": "Custom XOR Scholarship",
              "policyVersion": "1.0",
              "rules": [
                {
                  "type": "XOR",
                  "parameters": {},
                  "children": [
                    {
                      "type": "INCOME_BELOW",
                      "parameters": {
                        "limit": 600000
                      }
                    },
                    {
                      "type": "MINIMUM_MARKS",
                      "parameters": {
                        "minimum": 85.0
                      }
                    }
                  ]
                }
              ]
            }
            """;

        // Deserialize the policy.
        ObjectMapper mapper = new ObjectMapper();

        SchemePolicy policy = mapper.readValue(
            policyJson,
            SchemePolicy.class
        );

        // Validate using the same factory that knows about XOR.
        PolicyValidator validator = new PolicyValidator(factory);

        assertDoesNotThrow(() -> validator.validate(policy));

        // Build the rules using that factory.
        PolicyRuleBuilder builder = new PolicyRuleBuilder(factory);

        List<Rule> rules = builder.buildRules(policy);

        assertEquals(1, rules.size());

        // Income passes, marks fail: exactly one passes.
        Applicant oneConditionPasses = new Applicant(
            "Applicant One",
            "APP101",
            20,
            400000,
            78.0,
            "GENERAL",
            "Government",
            "Andhra Pradesh",
            "B.Tech"
        );

        assertTrue(rules.get(0).evaluate(oneConditionPasses));

        // Both conditions fail: XOR must fail.
        Applicant noConditionsPass = new Applicant(
            "Applicant Two",
            "APP102",
            20,
            820000,
            78.0,
            "GENERAL",
            "Government",
            "Andhra Pradesh",
            "B.Tech"
        );

        assertFalse(rules.get(0).evaluate(noConditionsPass));
    }
}
