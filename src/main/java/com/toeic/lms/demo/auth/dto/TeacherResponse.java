package com.toeic.lms.demo.auth.dto;

import java.time.Instant;

public record TeacherResponse(Long id, String email, String fullName, Instant createdAt) {
}
