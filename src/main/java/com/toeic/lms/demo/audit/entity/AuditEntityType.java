package com.toeic.lms.demo.audit.entity;

/** Tên loại dữ liệu ghi vào cột entity_type. Gom về một chỗ để không gõ sai chữ ở nhiều nơi. */
public final class AuditEntityType {

    public static final String CLASS = "CLASS";
    public static final String QUIZ = "QUIZ";
    public static final String QUESTION = "QUESTION";
    public static final String ASSIGNMENT = "ASSIGNMENT";
    public static final String ATTEMPT = "ATTEMPT";

    private AuditEntityType() {
    }
}
