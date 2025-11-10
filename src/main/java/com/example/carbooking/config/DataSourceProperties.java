package com.example.carbooking.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "db")
public record DataSourceProperties(
        String url,
        String username,
        String password,
        int poolSize
) {}