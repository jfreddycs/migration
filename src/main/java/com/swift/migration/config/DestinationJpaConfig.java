package com.swift.migration.config;


import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.Objects;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(
        basePackages = "com.example.datamigration.repository.destination",
        entityManagerFactoryRef = "destinationEntityManagerFactory",
        transactionManagerRef = "destinationTransactionManager"
)
public class DestinationJpaConfig {

    @Bean
    public LocalContainerEntityManagerFactoryBean destinationEntityManagerFactory(
            @Qualifier("destinationDataSource") DataSource dataSource,
            EntityManagerFactoryBuilder builder) {
        return builder
                .dataSource(dataSource)
                .packages("com.example.datamigration.entity.destination")
                .persistenceUnit("destinationPU")
                .build();
    }

    @Bean
    public PlatformTransactionManager destinationTransactionManager(
            @Qualifier("destinationEntityManagerFactory") LocalContainerEntityManagerFactoryBean destinationEntityManagerFactory) {
        return new JpaTransactionManager(Objects.requireNonNull(destinationEntityManagerFactory.getObject()));
    }
}