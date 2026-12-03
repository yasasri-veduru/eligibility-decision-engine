
package com.eligibility.factory;

import com.eligibility.config.PolicyValidator;
import com.eligibility.config.SchemePolicy;
import com.eligibility.config.RuleConfig;
import com.eligibility.rules.Rule;

import java.util.ArrayList;
import java.util.List;

public class PolicyRuleBuilder {

    private final RuleFactory ruleFactory;
    private final PolicyValidator policyValidator;

    public PolicyRuleBuilder(RuleFactory ruleFactory) {

        if (ruleFactory == null) {
            throw new IllegalArgumentException(
                "RuleFactory cannot be null"
            );
        }

        this.ruleFactory = ruleFactory;
        this.policyValidator = new PolicyValidator(ruleFactory);
    }

    public List<Rule> buildRules(SchemePolicy policy) {

        policyValidator.validate(policy);

        List<Rule> rules = new ArrayList<>();

        for (RuleConfig config : policy.getRules()) {
            rules.add(ruleFactory.createRule(config));
        }

        return List.copyOf(rules);
    }
}
