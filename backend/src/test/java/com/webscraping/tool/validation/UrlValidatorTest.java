package com.webscraping.tool.validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UrlValidatorTest {

    private UrlValidator validator;

    @BeforeEach
    void setUp() {
        validator = new UrlValidator();
    }

    @Test
    void normalizesBareDomainToHttps() {
        Optional<String> result = validator.normalizeHttpUrl("Example.COM");
        assertTrue(result.isPresent());
        assertEquals("https://example.com", result.get());
    }

    @Test
    void acceptsHttpAndHttps() {
        assertTrue(validator.isValidHttpUrl("http://docs.example.org/path"));
        assertTrue(validator.isValidHttpUrl("https://docs.example.org/path"));
    }

    @Test
    void rejectsMissingHostAndNonHttpSchemes() {
        assertFalse(validator.isValidHttpUrl("not a url"));
        assertFalse(validator.isValidHttpUrl("ftp://files.example.com"));
        assertFalse(validator.isValidHttpUrl("http://localhost"));
    }
}
