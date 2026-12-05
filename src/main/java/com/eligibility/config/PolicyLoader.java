package com.eligibility.config;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;

public class PolicyLoader {

    private final ObjectMapper objectMapper;

    public PolicyLoader() {
        this.objectMapper = new ObjectMapper();
    }

    /**
     * Loads a policy from a file path first, then falls back to the
     * classpath (for the bundled schemes/ policies).
     */
    public SchemePolicy load(String policyPath) throws IOException {

        if (policyPath == null || policyPath.isBlank()) {
            throw new IOException("Policy path cannot be null or blank");
        }

        Path filePath = toPath(policyPath);

        if (filePath != null && Files.isRegularFile(filePath)) {

            try (InputStream inputStream = Files.newInputStream(filePath)) {
                return objectMapper.readValue(
                    inputStream,
                    SchemePolicy.class
                );
            }
        }

        InputStream classpathStream = getClass()
                .getClassLoader()
                .getResourceAsStream(policyPath);

        if (classpathStream == null) {
            throw new IOException(
                "Policy file not found (checked file system and classpath): "
                + policyPath
            );
        }

        try (classpathStream) {
            return objectMapper.readValue(
                classpathStream,
                SchemePolicy.class
            );
        }
    }

    private static Path toPath(String value) {

        try {
            return Path.of(value);
        } catch (InvalidPathException e) {
            return null;
        }
    }
}