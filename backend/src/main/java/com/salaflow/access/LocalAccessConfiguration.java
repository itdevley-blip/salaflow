package com.salaflow.access;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration(proxyBeanMethods = false)
@Profile("keycloak-local & school-local")
class LocalAccessConfiguration {
    @Bean(destroyMethod = "close")
    HikariDataSource schoolPool(@Value("${SF_DB_PORT}") int port,
            @Value("${SF_DB_PASSWORD_FILE}") Path passwordFile) throws IOException {
        var config = new HikariConfig();
        config.setJdbcUrl("jdbc:postgresql://127.0.0.1:" + port + "/salaflow");
        config.setUsername("sf_access");
        config.setPassword(Files.readString(passwordFile).strip());
        config.setReadOnly(true);
        config.setMaximumPoolSize(1);
        config.setConnectionTimeout(5000);
        return new HikariDataSource(config);
    }

    @Bean
    SchoolAccess schoolAccess(HikariDataSource schoolPool) {
        return new SchoolAccess(schoolPool);
    }
}
