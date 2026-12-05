package com.eligibility.config;

import com.eligibility.model.Applicant;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ApplicantLoaderTest {

    private final ApplicantLoader loader = new ApplicantLoader();

    private static final String VALID = """
        {
          "name": "Lakshmi",
          "applicantId": "APP002",
          "age": 20,
          "annualFamilyIncome": 900000,
          "academicPercentage": 82.5,
          "category": "SC",
          "institutionType": "GOVERNMENT",
          "state": "Andhra Pradesh",
          "course": "B.Sc"
        }
        """;

    private Path write(Path dir, String json) throws IOException {
        Path file = dir.resolve("applicant.json");
        Files.writeString(file, json);
        return file;
    }

    @Test
    void shouldLoadValidApplicant(@TempDir Path dir) throws IOException {

        Applicant applicant = loader.load(write(dir, VALID).toString());

        assertEquals("Lakshmi", applicant.getName());
        assertEquals(20, applicant.getAge());
        assertEquals(900000L, applicant.getAnnualFamilyIncome());
        assertEquals(82.5, applicant.getAcademicPercentage());
        assertEquals("SC", applicant.getCategory());
    }

    @Test
    void shouldThrowIoExceptionWhenFileIsMissing() {

        IOException e = assertThrows(
            IOException.class,
            () -> loader.load("no/such/applicant.json")
        );

        assertTrue(e.getMessage().contains("not found"));
    }

    @Test
    void shouldRejectMissingNumericField(@TempDir Path dir) throws IOException {

        String json = VALID.replace("\"age\": 20,", "");

        IllegalArgumentException e = assertThrows(
            IllegalArgumentException.class,
            () -> loader.load(write(dir, json).toString())
        );

        assertTrue(e.getMessage().contains("age"));
    }

    @Test
    void shouldRejectInvalidValuesViaApplicantValidation(@TempDir Path dir)
            throws IOException {

        String json = VALID.replace("\"age\": 20", "\"age\": -1");

        assertThrows(
            IllegalArgumentException.class,
            () -> loader.load(write(dir, json).toString())
        );
    }

    @Test
    void shouldRejectBlankStringField(@TempDir Path dir) throws IOException {

        String json = VALID.replace("\"SC\"", "\" \"");

        assertThrows(
            IllegalArgumentException.class,
            () -> loader.load(write(dir, json).toString())
        );
    }

    @Test
    void shouldRejectUnknownFields(@TempDir Path dir) throws IOException {

        String json = VALID.replace(
            "\"course\": \"B.Sc\"",
            "\"course\": \"B.Sc\", \"agee\": 5"
        );

        assertThrows(
            IOException.class,
            () -> loader.load(write(dir, json).toString())
        );
    }

    @Test
    void shouldRejectFractionalAge(@TempDir Path dir) throws IOException {

        String json = VALID.replace("\"age\": 20", "\"age\": 20.5");

        assertThrows(
            IOException.class,
            () -> loader.load(write(dir, json).toString())
        );
    }

    @Test
    void shouldRejectMalformedJson(@TempDir Path dir) throws IOException {

        assertThrows(
            IOException.class,
            () -> loader.load(write(dir, "{ not json").toString())
        );
    }
}