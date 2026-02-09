package com.dualdb.orderservice;

import com.dualdb.orderservice.config.EnvironmentInitializer;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.actuate.autoconfigure.metrics.export.elastic.ElasticMetricsExportAutoConfiguration;
import org.springframework.boot.autoconfigure.data.mongo.MongoDataAutoConfiguration;
import org.springframework.boot.autoconfigure.data.mongo.MongoRepositoriesAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.mongo.MongoAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;

@SpringBootApplication(exclude = {
    // Exclude both auto-configurations - they will be conditionally enabled via DatabaseConfig
    // This prevents conflicts when switching between databases
    DataSourceAutoConfiguration.class,
    HibernateJpaAutoConfiguration.class,
    MongoAutoConfiguration.class,
    MongoDataAutoConfiguration.class,
    MongoRepositoriesAutoConfiguration.class,
    // Exclude Elastic metrics export - it will be conditionally enabled via ElasticMetricsConfig
    // This prevents connection attempts when ELASTIC_METRICS_ENABLED=false
    ElasticMetricsExportAutoConfiguration.class
})
public class DualDbOrderServiceApplication {
    public static void main(String[] args) {
        SpringApplication app = new SpringApplication(DualDbOrderServiceApplication.class);
        // Register EnvironmentInitializer to load .env file before application.yml
        app.addInitializers(new EnvironmentInitializer());
        app.run(args);
    }
}
