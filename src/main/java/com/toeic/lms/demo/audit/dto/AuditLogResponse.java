package com.toeic.lms.demo.audit.dto;

import com.toeic.lms.demo.audit.entity.AuditAction;
import com.toeic.lms.demo.audit.entity.AuditLog;

import java.time.Instant;

/** before và after là chuỗi JSON như đã lưu. */
public record AuditLogResponse(Long id, AuditAction action, String entityType, Long entityId,
                               String actorType, Long actorId, String before, String after, Instant createdAt) {

    public static AuditLogResponse from(AuditLog log) {
        return new AuditLogResponse(log.getId(), log.getAction(), log.getEntityType(), log.getEntityId(),
                log.getActorType(), log.getActorId(), log.getBeforeJson(), log.getAfterJson(), log.getCreatedAt());
    }
}
