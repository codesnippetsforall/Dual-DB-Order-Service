package com.dualdb.orderservice.config;

import org.springframework.boot.actuate.autoconfigure.metrics.export.elastic.ElasticMetricsExportAutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * Conditional configuration for Elastic metrics export.
 * Only enables Elastic metrics export when ELASTIC_METRICS_ENABLED=true
 * 
 * This prevents the Elastic registry from being created and attempting connections
 * when Elastic metrics are disabled in the .env file.
 */
@Configuration
public class ElasticMetricsConfig {
    
    /**
     * Only import Elastic metrics export auto-configuration when explicitly enabled.
     * This prevents connection attempts when Elastic metrics are disabled.
     * 
     * The ElasticMetricsExportAutoConfiguration is excluded globally in DualDbOrderServiceApplication
     * and conditionally imported here only when management.metrics.export.elastic.enabled=true
     */
    @Configuration
    @ConditionalOnProperty(
        name = "management.metrics.export.elastic.enabled",
        havingValue = "true",
        matchIfMissing = false
    )
    @Import(ElasticMetricsExportAutoConfiguration.class)
    static class ElasticMetricsEnabledConfiguration {
    }
}
