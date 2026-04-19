package com.matchfinder.config;

import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.security.Key;

@Configuration
public class JwtConfig {

    @Value("${app.jwt.secret}")
    private String jwtSecret;

    @Value("${app.jwt.expiration}")
    private long jwtExpiration;

    @Bean
    public Key jwtSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes());
    }

    public long getJwtExpiration() {
        return jwtExpiration;
    }
}