package com.toeic.lms.demo.audit.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

/** Một dòng nhật ký (bảng audit_log, migration V6). Chỉ thêm mới, không bao giờ sửa. */
@Entity
@Table(name = "audit_log")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "owner_teacher_id", nullable = false, updatable = false)
    private Long ownerTeacherId;

    @Column(name = "actor_type", nullable = false, updatable = false, length = 20)
    private String actorType;

    @Column(name = "actor_id", updatable = false)
    private Long actorId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false, length = 50)
    private AuditAction action;

    @Column(name = "entity_type", nullable = false, updatable = false, length = 50)
    private String entityType;

    @Column(name = "entity_id", nullable = false, updatable = false)
    private Long entityId;

    @Column(name = "before_json", updatable = false, columnDefinition = "TEXT")
    private String beforeJson;

    @Column(name = "after_json", updatable = false, columnDefinition = "TEXT")
    private String afterJson;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public AuditLog(Long ownerTeacherId, String actorType, Long actorId, AuditAction action,
                    String entityType, Long entityId, String beforeJson, String afterJson) {
        this.ownerTeacherId = ownerTeacherId;
        this.actorType = actorType;
        this.actorId = actorId;
        this.action = action;
        this.entityType = entityType;
        this.entityId = entityId;
        this.beforeJson = beforeJson;
        this.afterJson = afterJson;
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }
}
