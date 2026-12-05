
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
import com.eligibility.rules.AndRule;
import com.eligibility.rules.Rule;
import com.eligibility.rules.RuleOutcome;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class Main {

    private static final String DEFAULT_POLICY =
        "schemes/merit-scholarship.json";

    public static void main(String[] args) {

        boolean whatIfMode =
            Arrays.asList(args).contains("--what-if");

        String policyPath = Arrays.stream(args)
            .filter(arg -> !arg.startsWith("--") && !arg.isBlank())
            .findFirst()
            .orElse(DEFAULT_POLICY);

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

            // Stop if the policy contains semantic errors.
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

            // Print eligibility report.
            System.out.println("================================");
            System.out.println("     ELIGIBILITY REPORT");
            System.out.println("================================");

            System.out.println("Scheme: " + policy.getSchemeName());
            System.out.println(
                "Policy Version: " + decision.getPolicyVersion()
            );
            System.out.println("Applicant: " + applicant.getName());
            System.out.println(
                "Applicant ID: " + applicant.getApplicantId()
            );

            // Print audit log.
            System.out.println("--------------------------------");
            System.out.println("AUDIT LOG");
            System.out.println("--------------------------------");

            for (RuleResult result : evaluationResult.getAuditLog()) {

                String indentation =
                    "  ".repeat(result.getDepth());

                String status =
                    result.getOutcome() == RuleOutcome.PASSED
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

            // Print final decision and reasons.
            System.out.println("--------------------------------");
            System.out.println(
                "Final Decision: " + decision.getStatus()
            );

            System.out.println("Reasons:");

            for (String reason : decision.getReasons()) {
                System.out.println("- " + reason);
            }

            System.out.println("================================");

            // Run What-if analysis only when explicitly requested.
            if (whatIfMode) {
                runWhatIfAnalysis(applicant, rules);
            }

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

    private static void runWhatIfAnalysis(
            Applicant applicant,
            List<Rule> rules) {

        System.out.println();
        System.out.println("================================");
        System.out.println("       WHAT-IF ANALYSIS");
        System.out.println("================================");

        // All top-level policy rules must pass.
        Rule overallRule = new AndRule(rules);

        WhatIfVisitor visitor =
            new WhatIfVisitor(applicant);

        WhatIfResult result =
            overallRule.accept(visitor);

        System.out.println("Status: " + result.getStatus());
        System.out.println(
            "Explanation: " + result.getExplanation()
        );

        switch (result.getStatus()) {

            case ALREADY_SATISFIED:

                System.out.println(
                    "The applicant already satisfies all policy conditions."
                );

                break;

            case SUGGESTIONS_AVAILABLE:

                int planNumber = 1;

                for (List<SuggestedChange> plan :
                        result.getAlternatives()) {

                    System.out.println();
                    System.out.println(
                        "Alternative Plan " + planNumber++
                    );

                    System.out.println("--------------------------------");

                    if (plan.isEmpty()) {

                        System.out.println("No changes required.");
                        continue;
                    }

                    for (SuggestedChange change : plan) {

                        System.out.println(
                            "Field: " + change.getField()
                        );

                        System.out.println(
                            "Current value: "
                            + change.getCurrentValue()
                        );

                        System.out.println(
                            "Required value: "
                            + change.getRequiredValue()
                        );

                        System.out.println(
                            "Changeable: "
                            + change.isChangeable()
                        );

                        System.out.println(
                            "Explanation: "
                            + change.getExplanation()
                        );

                        System.out.println();
                    }
                }

                break;

            case IMPOSSIBLE:

                System.out.println(
                    "The requested eligibility outcome cannot be achieved "
                    + "through the currently supported profile changes."
                );

                break;

            case NEEDS_REVIEW:

                System.out.println(
                    "Manual verification is required before reliable "
                    + "suggestions can be generated."
                );

                break;

            default:

                System.out.println(
                    "Unexpected What-if result."
                );
        }

        System.out.println("================================");
    }
}
