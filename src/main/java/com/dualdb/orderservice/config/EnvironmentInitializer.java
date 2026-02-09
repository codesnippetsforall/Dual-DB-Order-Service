package com.dualdb.orderservice.config;

import io.github.cdimascio.dotenv.Dotenv;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

/**
 * ApplicationContextInitializer to load .env file before Spring Boot processes application.yml
 * This ensures environment variables from .env are available when Spring Boot resolves ${} placeholders
 */
public class EnvironmentInitializer implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    private static final Logger logger = LoggerFactory.getLogger(EnvironmentInitializer.class);
    private static final String DOTENV_PROPERTY_SOURCE_NAME = "dotenv";

    @Override
    public void initialize(ConfigurableApplicationContext applicationContext) {
        ConfigurableEnvironment environment = applicationContext.getEnvironment();
        
        try {
            // Try to load .env file from project root (where mvn is executed)
            File envFile = new File(".env");
            
            Dotenv dotenv;
            if (envFile.exists()) {
                logger.info("Loading .env file from project root: {}", envFile.getAbsolutePath());
                dotenv = Dotenv.configure()
                        .directory(".")
                        .ignoreIfMissing()
                        .load();
            } else {
                // Try to load from classpath or user directory
                logger.info("Looking for .env file in alternative locations...");
                dotenv = Dotenv.configure()
                        .ignoreIfMissing()
                        .load();
            }

            // Convert Dotenv entries to a Map
            Map<String, Object> envMap = new HashMap<>();
            dotenv.entries().forEach(entry -> {
                String key = entry.getKey();
                String value = entry.getValue();
                envMap.put(key, value);
                
                // Also set as system property if not already set (environment variables take precedence)
                if (System.getProperty(key) == null && System.getenv(key) == null) {
                    System.setProperty(key, value);
                }
            });

            // Add as a PropertySource with highest priority (before application.yml)
            MapPropertySource dotenvPropertySource = new MapPropertySource(DOTENV_PROPERTY_SOURCE_NAME, envMap);
            environment.getPropertySources().addFirst(dotenvPropertySource);
            
            logger.info("Successfully loaded {} environment variables from .env file", envMap.size());
            
            // Log loaded variables (without sensitive values)
            dotenv.entries().forEach(entry -> {
                String key = entry.getKey();
                String value = entry.getValue();
                if (key.toLowerCase().contains("password") || key.toLowerCase().contains("secret")) {
                    logger.debug("Loaded {} = ****", key);
                } else {
                    logger.debug("Loaded {} = {}", key, value);
                }
            });
            
        } catch (Exception e) {
            logger.warn("Could not load .env file: {}. Using system environment variables and defaults.", e.getMessage());
            logger.debug("Exception details:", e);
        }
    }
}
