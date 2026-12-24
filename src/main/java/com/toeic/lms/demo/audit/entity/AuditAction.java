package com.toeic.lms.demo.audit.entity;

/** Các thao tác được ghi nhật ký. */
public enum AuditAction {
    CLASS_DELETED,
    QUIZ_CREATED,
    QUESTION_UPDATED,
    QUESTION_DELETED,
    QUIZ_ASSIGNED,
    ATTEMPT_SUBMITTED
}
