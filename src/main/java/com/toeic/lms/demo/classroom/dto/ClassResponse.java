package com.toeic.lms.demo.classroom.dto;

import com.toeic.lms.demo.classroom.entity.Classroom;

import java.time.Instant;

public record ClassResponse(Long id, String name, String joinCode, Instant createdAt) {
    public static ClassResponse from(Classroom c) {
        return new ClassResponse(c.getId(), c.getName(), c.getJoinCode(), c.getCreatedAt());
    }
}
