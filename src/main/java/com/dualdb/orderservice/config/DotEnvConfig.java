package com.dualdb.orderservice.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class for DotEnv support
 * Note: Actual .env loading is handled by EnvironmentInitializer
 * which runs before Spring Boot processes application.yml
 * 
 * This class is kept for potential future use or additional configuration
 */
@Configuration
public class DotEnvConfig {

    private static final Logger logger = LoggerFactory.getLogger(DotEnvConfig.class);

    // Environment variables are now loaded by EnvironmentInitializer
    // which runs before application.yml is processed
    // This ensures .env variables are available when Spring Boot resolves ${} placeholders
}
