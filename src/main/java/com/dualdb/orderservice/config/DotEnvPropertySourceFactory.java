package com.dualdb.orderservice.config;

import io.github.cdimascio.dotenv.Dotenv;
import org.springframework.core.env.PropertySource;
import org.springframework.core.io.support.DefaultPropertySourceFactory;
import org.springframework.core.io.support.EncodedResource;

import java.io.IOException;
import java.util.Map;

/**
 * Custom PropertySourceFactory to load .env file as a Spring PropertySource
 * This allows .env file to be loaded early in the Spring Boot lifecycle
 */
public class DotEnvPropertySourceFactory extends DefaultPropertySourceFactory {

    @Override
    public PropertySource<?> createPropertySource(String name, EncodedResource resource) throws IOException {
        // Try to load .env file from project root
        Dotenv dotenv = Dotenv.configure()
                .directory(".")
                .ignoreIfMissing()
                .load();

        // Convert Dotenv entries to a MapPropertySource
        return new DotEnvPropertySource("dotenv", dotenv);
    }

    /**
     * Custom PropertySource that wraps Dotenv
     */
    private static class DotEnvPropertySource extends PropertySource<Dotenv> {
        
        public DotEnvPropertySource(String name, Dotenv source) {
            super(name, source);
        }

        @Override
        public Object getProperty(String name) {
            return source.get(name);
        }
    }
}
