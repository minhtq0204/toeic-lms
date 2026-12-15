package com.toeic.lms.demo.auth.dto;

/** expiresIn tính bằng giây. */
public record TokenResponse(String accessToken, long expiresIn) {
}
