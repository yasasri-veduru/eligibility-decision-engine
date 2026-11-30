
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

import java.io.IOException;

public class Main {

    public static void main(String[] args) {

        try {
            PolicyLoader policyLoader = new PolicyLoader();

            SchemePolicy policy = policyLoader.load(
                "schemes/merit-scholarship.json"
            );

            RuleFactory ruleFactory = new RuleFactory();

            PolicyRuleBuilder ruleBuilder =
                new PolicyRuleBuilder(ruleFactory);

            var rules = ruleBuilder.buildRules(policy);

            Applicant applicant = new Applicant(
                "Rahul",
                "APP001",
                21,
                800000,
                65.0,
                "GENERAL",
                "GOVERNMENT",
                "Andhra Pradesh",
                "B.Tech"
            );

            DecisionStrategy strategy = new AllMustPassStrategy();

            RuleEngine ruleEngine = new RuleEngine(
                rules,
                strategy,
                policy.getPolicyVersion()
            );

            EvaluationResult evaluationResult =
                ruleEngine.evaluate(applicant);

            Decision decision = strategy.decide(
                evaluationResult,
                policy.getPolicyVersion()
            );

            System.out.println("================================");
            System.out.println("     ELIGIBILITY REPORT");
            System.out.println("================================");

            System.out.println("Scheme: " + policy.getSchemeName());
            System.out.println("Policy Version: " + decision.getPolicyVersion());
            System.out.println("Applicant: " + applicant.getName());
            System.out.println("Applicant ID: " + applicant.getApplicantId());

            System.out.println("--------------------------------");
            System.out.println("AUDIT LOG");
            System.out.println("--------------------------------");

            for (RuleResult result : evaluationResult.getAuditLog()) {

                System.out.println(
                    "[" + result.getExecutionOrder() + "] "
                    + result.getRuleName()
                );

                System.out.println(
                    "    Status: " + result.getOutcome()
                );

                System.out.println("    Message: " + result.getMessage());

                System.out.println(
                    "    Evaluated At: " + result.getEvaluatedAt()
                );
            }

            System.out.println("--------------------------------");
            System.out.println("Final Decision: " + decision.getStatus());

            System.out.println("Reasons:");

            for (String reason : decision.getReasons()) {
                System.out.println("- " + reason);
            }

            System.out.println("================================");

        } catch (IOException e) {

            System.err.println(
                "Unable to load policy: " + e.getMessage()
            );

        } catch (IllegalArgumentException e) {

            System.err.println(
                "Invalid policy or applicant data: " + e.getMessage()
            );
        }
    }
}
