package com.bhms.gateway.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** {@code bhms.jwt.secret}: HS256 signing secret shared with identity-service (env {@code JWT_SECRET}). */
@ConfigurationProperties(prefix = "bhms.jwt")
public record JwtProperties(String secret) {}
