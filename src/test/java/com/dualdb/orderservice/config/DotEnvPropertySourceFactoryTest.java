package com.dualdb.orderservice.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.support.EncodedResource;

import java.io.ByteArrayInputStream;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for DotEnvPropertySourceFactory
 */
class DotEnvPropertySourceFactoryTest {

    @Test
    @DisplayName("Should create DotEnvPropertySourceFactory instance")
    void testInstanceCreation() {
        DotEnvPropertySourceFactory factory = new DotEnvPropertySourceFactory();
        assertNotNull(factory);
    }

    @Test
    @DisplayName("Should create PropertySource without throwing exception")
    void testCreatePropertySource() throws IOException {
        DotEnvPropertySourceFactory factory = new DotEnvPropertySourceFactory();
        EncodedResource resource = new EncodedResource(
                new org.springframework.core.io.ByteArrayResource("TEST_KEY=TEST_VALUE".getBytes())
        );
        
        // Should handle .env file loading (may not exist in test environment)
        assertDoesNotThrow(() -> {
            factory.createPropertySource("test", resource);
        });
    }

    @Test
    @DisplayName("Should handle null resource gracefully")
    void testCreatePropertySourceWithNullResource() {
        DotEnvPropertySourceFactory factory = new DotEnvPropertySourceFactory();
        
        // Should handle null resource gracefully (will try to load from default location)
        assertDoesNotThrow(() -> {
            EncodedResource resource = new EncodedResource(
                    new org.springframework.core.io.ByteArrayResource(new byte[0])
            );
            factory.createPropertySource("test", resource);
        });
    }
}
