package com.toeic.lms.demo.common.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(String secret, long teacherTtlMinutes, long studentTtlMinutes) {
}
