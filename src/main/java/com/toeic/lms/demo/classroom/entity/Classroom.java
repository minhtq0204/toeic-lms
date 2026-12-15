package com.toeic.lms.demo.classroom.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "classroom")
public class Classroom {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "teacher_id", nullable = false, updatable = false)
    private Long teacherId;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "join_code", nullable = false, unique = true, length = 6, updatable = false)
    private String joinCode;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Classroom() {
    }

    public Classroom(Long teacherId, String name, String joinCode) {
        this.teacherId = teacherId;
        this.name = name;
        this.joinCode = joinCode;
    }

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public void rename(String name) {
        this.name = name;
    }

    public Long getId() { return id; }
    public Long getTeacherId() { return teacherId; }
    public String getName() { return name; }
    public String getJoinCode() { return joinCode; }
    public Instant getCreatedAt() { return createdAt; }
}
