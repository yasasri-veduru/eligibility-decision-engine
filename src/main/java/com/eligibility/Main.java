package com.eligibility;

import com.eligibility.config.ApplicantLoader;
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
import java.io.PrintStream;
import java.util.List;

public class Main {

    private static final String DEFAULT_POLICY =
        "schemes/merit-scholarship.json";

    static final int EXIT_OK = 0;
    static final int EXIT_POLICY_ERROR = 1;
    static final int EXIT_USAGE_ERROR = 2;

    private static final String USAGE =
        "Usage: Main [<policy.json>] [--applicant <applicant.json>] [--what-if]";

    public static void main(String[] args) {
        System.exit(run(args, System.out, System.err));
    }

    /**
     * Runs the CLI and returns the exit code:
     * 0 success, 1 policy error (missing, invalid or failing lint),
     * 2 usage or applicant input error.
     */
    static int run(String[] args, PrintStream out, PrintStream err) {

        boolean whatIfMode = false;
        String policyPath = null;
        String applicantPath = null;

        for (int i = 0; i < args.length; i++) {

            String arg = args[i];

            if (arg.equals("--what-if")) {
                whatIfMode = true;

            } else if (arg.equals("--applicant")) {

                if (i + 1 >= args.length || args[i + 1].startsWith("--")) {
                    return usageError(err, "--applicant requires a file path");
                }

                applicantPath = args[++i];

            } else if (arg.startsWith("--")) {
                return usageError(err, "Unknown option: " + arg);

            } else if (arg.isBlank()) {
                continue;

            } else if (policyPath != null) {
                return usageError(err, "Unexpected extra argument: " + arg);

            } else {
                policyPath = arg;
            }
        }

        if (policyPath == null) {
            policyPath = DEFAULT_POLICY;
        }

        Applicant applicant;

        try {
            applicant = applicantPath == null
                ? defaultApplicant()
                : new com.eligibility.config.ApplicantLoader().load(applicantPath);

        } catch (IOException e) {
            err.println("Unable to load applicant: " + e.getMessage());
            return EXIT_USAGE_ERROR;

        } catch (IllegalArgumentException e) {
            err.println("Invalid applicant data: " + e.getMessage());
            return EXIT_USAGE_ERROR;
        }

        try {
            PolicyLoader policyLoader = new PolicyLoader();

            SchemePolicy policy = policyLoader.load(policyPath);

            // Run semantic policy checks before building rules.
            PolicyLinter policyLinter = new PolicyLinter();

            List<PolicyLintFinding> findings =
                policyLinter.lint(policy);

            if (!findings.isEmpty()) {

                out.println("--------------------------------");
                out.println("POLICY LINT RESULTS");
                out.println("--------------------------------");

                for (PolicyLintFinding finding : findings) {

                    String severity =
                        finding.severity() == PolicyLintSeverity.ERROR
                            ? "[ERROR]"
                            : "[WARNING]";

                    out.println(
                        severity + " " + finding.ruleType()
                    );

                    out.println("  " + finding.message());
                }

                out.println("--------------------------------");

            } else {

                out.println(
                    "Policy linting passed. No findings."
                );
            }

            // Stop if the policy contains semantic errors.
            boolean hasErrors = findings.stream()
                .anyMatch(finding ->
                    finding.severity() == PolicyLintSeverity.ERROR
                );

            if (hasErrors) {

                err.println(
                    "Policy contains errors. Eligibility evaluation stopped."
                );

                return EXIT_POLICY_ERROR;
            }

            RuleFactory ruleFactory = new RuleFactory();

            PolicyRuleBuilder ruleBuilder =
                new PolicyRuleBuilder(ruleFactory);

            var rules = ruleBuilder.buildRules(policy);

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
            out.println("================================");
            out.println("     ELIGIBILITY REPORT");
            out.println("================================");

            out.println("Scheme: " + policy.getSchemeName());
            out.println(
                "Policy Version: " + decision.getPolicyVersion()
            );
            out.println("Applicant: " + applicant.getName());
            out.println(
                "Applicant ID: " + applicant.getApplicantId()
            );

            // Print audit log.
            out.println("--------------------------------");
            out.println("AUDIT LOG");
            out.println("--------------------------------");

            for (RuleResult result : evaluationResult.getAuditLog()) {

                String indentation =
                    "  ".repeat(result.getDepth());

                String status =
                    result.getOutcome() == RuleOutcome.PASSED
                        ? "[PASS]"
                        : result.getOutcome() == RuleOutcome.FAILED
                            ? "[FAIL]"
                            : "[REVIEW]";

                out.println(
                    indentation
                    + "[" + result.getExecutionOrder() + "] "
                    + status + " "
                    + result.getRuleName()
                );

                out.println(
                    indentation + "  " + result.getMessage()
                );
            }

            // Print final decision and reasons.
            out.println("--------------------------------");
            out.println(
                "Final Decision: " + decision.getStatus()
            );

            out.println("Reasons:");

            for (String reason : decision.getReasons()) {
                out.println("- " + reason);
            }

            out.println("================================");

            // Run What-if analysis only when explicitly requested.
            if (whatIfMode) {
                runWhatIfAnalysis(applicant, rules, out);
            }

            return EXIT_OK;

        } catch (IOException e) {

            err.println(
                "Unable to load policy: " + e.getMessage()
            );

            return EXIT_POLICY_ERROR;

        } catch (IllegalArgumentException e) {

            err.println(
                "Invalid policy: " + e.getMessage()
            );

            return EXIT_POLICY_ERROR;
        }
    }

    private static int usageError(PrintStream err, String message) {
        err.println(message);
        err.println(USAGE);
        return EXIT_USAGE_ERROR;
    }

    // Built-in sample used when --applicant is not given.
    private static Applicant defaultApplicant() {
        return new Applicant(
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
    }

    private static void runWhatIfAnalysis(
            Applicant applicant,
            List<Rule> rules,
            PrintStream out) {

        out.println();
        out.println("================================");
        out.println("       WHAT-IF ANALYSIS");
        out.println("================================");

        // All top-level policy rules must pass.
        Rule overallRule = new AndRule(rules);

        WhatIfVisitor visitor =
            new WhatIfVisitor(applicant);

        WhatIfResult result =
            overallRule.accept(visitor);

        out.println("Status: " + result.getStatus());
        out.println(
            "Explanation: " + result.getExplanation()
        );

        switch (result.getStatus()) {

            case ALREADY_SATISFIED:

                out.println(
                    "The applicant already satisfies all policy conditions."
                );

                break;

            case SUGGESTIONS_AVAILABLE:

                int planNumber = 1;

                for (List<SuggestedChange> plan :
                        result.getAlternatives()) {

                    out.println();
                    out.println(
                        "Alternative Plan " + planNumber++
                    );

                    out.println("--------------------------------");

                    if (plan.isEmpty()) {

                        out.println("No changes required.");
                        continue;
                    }

                    for (SuggestedChange change : plan) {

                        out.println(
                            "Field: " + change.getField()
                        );

                        out.println(
                            "Current value: "
                            + change.getCurrentValue()
                        );

                        out.println(
                            "Required value: "
                            + change.getRequiredValue()
                        );

                        out.println(
                            "Changeable: "
                            + change.isChangeable()
                        );

                        out.println(
                            "Explanation: "
                            + change.getExplanation()
                        );

                        out.println();
                    }
                }

                break;

            case IMPOSSIBLE:

                out.println(
                    "The requested eligibility outcome cannot be achieved "
                    + "through the currently supported profile changes."
                );

                break;

            case NEEDS_REVIEW:

                out.println(
                    "Manual verification is required before reliable "
                    + "suggestions can be generated."
                );

                break;

            default:

                out.println(
                    "Unexpected What-if result."
                );
        }

        out.println("================================");
    }
}