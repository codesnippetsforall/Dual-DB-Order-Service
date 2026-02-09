package com.dualdb.orderservice.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.Environment;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for EnvironmentInitializer
 */
class EnvironmentInitializerTest {

    @Test
    @DisplayName("Should initialize without throwing exception")
    void testInitialize() {
        EnvironmentInitializer initializer = new EnvironmentInitializer();
        ConfigurableApplicationContext context = new AnnotationConfigApplicationContext();
        
        // Should not throw exception even if .env file doesn't exist
        assertDoesNotThrow(() -> initializer.initialize(context));
    }

    @Test
    @DisplayName("Should handle missing .env file gracefully")
    void testInitializeWithMissingEnvFile() {
        EnvironmentInitializer initializer = new EnvironmentInitializer();
        ConfigurableApplicationContext context = new AnnotationConfigApplicationContext();
        
        // Should handle missing .env file gracefully
        assertDoesNotThrow(() -> initializer.initialize(context));
        
        ConfigurableEnvironment environment = context.getEnvironment();
        assertNotNull(environment);
    }

    @Test
    @DisplayName("Should create EnvironmentInitializer instance")
    void testInstanceCreation() {
        EnvironmentInitializer initializer = new EnvironmentInitializer();
        assertNotNull(initializer);
    }
}
