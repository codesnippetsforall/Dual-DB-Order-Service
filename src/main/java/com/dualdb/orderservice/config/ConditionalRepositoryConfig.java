package com.dualdb.orderservice.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@Configuration
public class ConditionalRepositoryConfig {
    
    @Configuration
    @ConditionalOnProperty(name = "app.database", havingValue = "mysql", matchIfMissing = false)
    @EnableJpaRepositories(basePackages = "com.dualdb.orderservice.repository.mysql")
    static class MySqlRepositoryConfiguration {
    }
    
    @Configuration
    @ConditionalOnProperty(name = "app.database", havingValue = "mongo", matchIfMissing = false)
    @EnableMongoRepositories(basePackages = "com.dualdb.orderservice.repository.mongo")
    static class MongoRepositoryConfiguration {
    }
}
