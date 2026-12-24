-- V6: nhật ký thao tác quan trọng (Ngày 12)
-- before_json / after_json dùng TEXT chứa chuỗi JSON (ứng dụng tự đổi sang JSON bằng Jackson).
-- Không dùng kiểu JSON của MySQL để H2 trong test chạy cùng một migration.

CREATE TABLE audit_log (
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    owner_teacher_id  BIGINT       NOT NULL,   -- giáo viên sở hữu dữ liệu (kể cả khi học sinh thao tác)
    actor_type        VARCHAR(20)  NOT NULL,   -- TEACHER | STUDENT | SYSTEM
    actor_id          BIGINT       NULL,
    action            VARCHAR(50)  NOT NULL,
    entity_type       VARCHAR(50)  NOT NULL,
    entity_id         BIGINT       NOT NULL,
    before_json       TEXT         NULL,
    after_json        TEXT         NULL,
    created_at        DATETIME(6)  NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    INDEX idx_audit_entity (entity_type, entity_id, created_at),
    INDEX idx_audit_owner (owner_teacher_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
