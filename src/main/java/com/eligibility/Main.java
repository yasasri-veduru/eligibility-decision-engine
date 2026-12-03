
package com.eligibility;

import com.eligibility.config.PolicyLintFinding;
import com.eligibility.config.PolicyLintSeverity;
import com.eligibility.config.PolicyLinter;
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
import com.eligibility.rules.RuleOutcome;

import java.io.IOException;
import java.util.List;

public class Main {

    private static final String DEFAULT_POLICY =
        "schemes/merit-scholarship.json";

    public static void main(String[] args) {

        String policyPath = args.length > 0 && !args[0].isBlank()
            ? args[0]
            : DEFAULT_POLICY;

        try {
            PolicyLoader policyLoader = new PolicyLoader();

            SchemePolicy policy = policyLoader.load(policyPath);

            // Run semantic policy checks before building rules.
            PolicyLinter policyLinter = new PolicyLinter();

            List<PolicyLintFinding> findings =
                policyLinter.lint(policy);

            if (!findings.isEmpty()) {
                System.out.println("--------------------------------");
                System.out.println("POLICY LINT RESULTS");
                System.out.println("--------------------------------");

                for (PolicyLintFinding finding : findings) {

                    String severity =
                        finding.severity() == PolicyLintSeverity.ERROR
                            ? "[ERROR]"
                            : "[WARNING]";

                    System.out.println(
                        severity + " " + finding.ruleType()
                    );

                    System.out.println("  " + finding.message());
                }

                System.out.println("--------------------------------");
            } else {
                System.out.println(
                    "Policy linting passed. No findings."
                );
            }

            // Stop if the policy contains any semantic errors.
            boolean hasErrors = findings.stream()
                .anyMatch(finding ->
                    finding.severity() == PolicyLintSeverity.ERROR
                );

            if (hasErrors) {
                System.err.println(
                    "Policy contains errors. Eligibility evaluation stopped."
                );
                return;
            }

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

                String indentation = "  ".repeat(result.getDepth());

                String status = result.getOutcome() == RuleOutcome.PASSED
                    ? "[PASS]"
                    : result.getOutcome() == RuleOutcome.FAILED
                        ? "[FAIL]"
                        : "[REVIEW]";

                System.out.println(
                    indentation
                    + "[" + result.getExecutionOrder() + "] "
                    + status + " "
                    + result.getRuleName()
                );

                System.out.println(
                    indentation + "  " + result.getMessage()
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
