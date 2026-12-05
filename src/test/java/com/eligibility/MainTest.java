package com.eligibility;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class MainTest {

    private static final String APPLICANT_JSON = """
        {
          "name": "Test Applicant",
          "applicantId": "APP900",
          "age": 22,
          "annualFamilyIncome": 400000,
          "academicPercentage": 80.0,
          "category": "GENERAL",
          "institutionType": "GOVERNMENT",
          "state": "Andhra Pradesh",
          "course": "B.Tech"
        }
        """;

    private record Run(int exitCode, String out, String err) { }

    private static Run run(String... args) {

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ByteArrayOutputStream err = new ByteArrayOutputStream();

        int code = Main.run(
            args,
            new PrintStream(out, true, StandardCharsets.UTF_8),
            new PrintStream(err, true, StandardCharsets.UTF_8)
        );

        return new Run(
            code,
            out.toString(StandardCharsets.UTF_8),
            err.toString(StandardCharsets.UTF_8)
        );
    }

    @Test
    void shouldExitZeroForBundledPolicyWithSampleApplicant() {

        Run result = run();

        assertEquals(0, result.exitCode());
        assertTrue(result.out().contains("ELIGIBILITY REPORT"));
        assertTrue(result.out().contains("Applicant: Rahul"));
    }

    @Test
    void shouldExitOneWhenPolicyIsMissing() {

        Run result = run("no/such/policy.json");

        assertEquals(1, result.exitCode());
        assertTrue(result.err().contains("Unable to load policy"));
    }

    @Test
    void shouldExitOneWhenLintFindsErrors() {

        Run result = run("schemes/lint-test.json");

        assertEquals(1, result.exitCode());
        assertFalse(result.out().contains("ELIGIBILITY REPORT"));
    }

    @Test
    void shouldLoadPolicyFromFileSystemPath(@TempDir Path dir)
            throws IOException {

        Path policy = dir.resolve("policy.json");

        Files.writeString(policy, """
            {
              "schemeName": "Custom Scheme",
              "policyVersion": "3.0",
              "rules": [
                { "type": "MINIMUM_MARKS", "parameters": { "minimum": 50 } }
              ]
            }
            """);

        Run result = run(policy.toString());

        assertEquals(0, result.exitCode());
        assertTrue(result.out().contains("Scheme: Custom Scheme"));
        assertTrue(result.out().contains("Policy Version: 3.0"));
    }

    @Test
    void shouldUseApplicantFileWhenProvided(@TempDir Path dir)
            throws IOException {

        Path applicant = dir.resolve("applicant.json");
        Files.writeString(applicant, APPLICANT_JSON);

        Run result = run(
            "schemes/merit-scholarship.json",
            "--applicant", applicant.toString()
        );

        assertEquals(0, result.exitCode());
        assertTrue(result.out().contains("Applicant: Test Applicant"));
        assertTrue(result.out().contains("Applicant ID: APP900"));
    }

    @Test
    void shouldRunWhatIfWithApplicantFile(@TempDir Path dir)
            throws IOException {

        Path applicant = dir.resolve("applicant.json");
        Files.writeString(applicant, APPLICANT_JSON);

        Run result = run(
            "schemes/merit-scholarship.json",
            "--applicant", applicant.toString(),
            "--what-if"
        );

        assertEquals(0, result.exitCode());
        assertTrue(result.out().contains("WHAT-IF ANALYSIS"));
    }

    @Test
    void shouldExitTwoWhenApplicantFileIsMissing() {

        Run result = run("--applicant", "no/such/applicant.json");

        assertEquals(2, result.exitCode());
        assertTrue(result.err().contains("Unable to load applicant"));
    }

    @Test
    void shouldExitTwoWhenApplicantFlagHasNoValue() {

        Run result = run("--applicant");

        assertEquals(2, result.exitCode());
        assertTrue(result.err().contains("--applicant requires a file path"));
    }

    @Test
    void shouldExitTwoForUnknownOption() {

        Run result = run("--bogus");

        assertEquals(2, result.exitCode());
        assertTrue(result.err().contains("Unknown option: --bogus"));
    }

    @Test
    void shouldExitTwoForExtraPolicyArgument() {

        Run result = run("a.json", "b.json");

        assertEquals(2, result.exitCode());
    }
}