package com.eligibility.config;

import com.eligibility.model.Applicant;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;

public class ApplicantLoader {

    private final ObjectMapper objectMapper;

    public ApplicantLoader() {
        this.objectMapper = new ObjectMapper()
            // Reject 21.5 for an int field instead of truncating it.
            .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT);
    }

    /**
     * Reads an applicant JSON file.
     *
     * @throws IOException if the file is missing or is not valid JSON of
     *         the expected shape (unknown fields are rejected)
     * @throws IllegalArgumentException if a field is missing or invalid
     */
    public Applicant load(String applicantPath) throws IOException {

        if (applicantPath == null || applicantPath.isBlank()) {
            throw new IOException("Applicant path cannot be null or blank");
        }

        Path path;

        try {
            path = Path.of(applicantPath);
        } catch (InvalidPathException e) {
            throw new IOException(
                "Invalid applicant file path: " + applicantPath
            );
        }

        if (!Files.isRegularFile(path)) {
            throw new IOException(
                "Applicant file not found: " + applicantPath
            );
        }

        ApplicantInput input;

        try (InputStream inputStream = Files.newInputStream(path)) {
            input = objectMapper.readValue(
                inputStream,
                ApplicantInput.class
            );
        }

        if (input == null) {
            throw new IOException(
                "Applicant file is empty: " + applicantPath
            );
        }

        return input.toApplicant();
    }

    /**
     * JSON shape of an applicant file. Fields are boxed so that a missing
     * value is detected instead of silently becoming 0. All other validation
     * is done by the Applicant constructor.
     */
    public record ApplicantInput(
            String name,
            String applicantId,
            Integer age,
            Long annualFamilyIncome,
            Double academicPercentage,
            String category,
            String institutionType,
            String state,
            String course) {

        public Applicant toApplicant() {

            return new Applicant(
                name,
                applicantId,
                require(age, "age"),
                require(annualFamilyIncome, "annualFamilyIncome"),
                require(academicPercentage, "academicPercentage"),
                category,
                institutionType,
                state,
                course
            );
        }

        private static <T> T require(T value, String field) {

            if (value == null) {
                throw new IllegalArgumentException(
                    "Missing required field: " + field
                );
            }

            return value;
        }
    }
}