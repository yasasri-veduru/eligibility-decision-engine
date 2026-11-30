
package com.eligibility.config;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;

public class PolicyLoader {

    private final ObjectMapper objectMapper;

    public PolicyLoader() {
        this.objectMapper = new ObjectMapper();
    }

    public SchemePolicy load(String resourcePath) throws IOException {

        InputStream inputStream = getClass()
                .getClassLoader()
                .getResourceAsStream(resourcePath);

        if (inputStream == null) {
            throw new IOException(
                "Policy file not found: " + resourcePath
            );
        }

        try (inputStream) {
            return objectMapper.readValue(
                inputStream,
                SchemePolicy.class
            );
        }
    }
}
