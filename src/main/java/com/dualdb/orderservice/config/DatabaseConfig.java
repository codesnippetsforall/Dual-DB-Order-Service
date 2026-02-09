package com.dualdb.orderservice.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.autoconfigure.data.mongo.MongoDataAutoConfiguration;
import org.springframework.boot.autoconfigure.data.mongo.MongoRepositoriesAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.mongo.MongoAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
public class DatabaseConfig {
    
    @Configuration
    @ConditionalOnProperty(name = "app.database", havingValue = "mysql", matchIfMissing = false)
    @Import({DataSourceAutoConfiguration.class, HibernateJpaAutoConfiguration.class})
    static class MySqlConfiguration {
    }
    
    @Configuration
    @ConditionalOnProperty(name = "app.database", havingValue = "mongo", matchIfMissing = false)
    @Import({MongoAutoConfiguration.class, MongoDataAutoConfiguration.class, MongoRepositoriesAutoConfiguration.class})
    static class MongoConfiguration {
    }
}
