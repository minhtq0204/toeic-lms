-- V1: giáo viên, lớp, học sinh, danh sách từ vựng (tuần 1)
-- MySQL 8, InnoDB, utf8mb4 (cần cho tiếng Việt và ký tự phiên âm)

CREATE TABLE teacher (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    email         VARCHAR(255) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    full_name     VARCHAR(100) NOT NULL,
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uq_teacher_email UNIQUE (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE classroom (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    teacher_id  BIGINT       NOT NULL,
    name        VARCHAR(100) NOT NULL,
    join_code   CHAR(8)      NOT NULL,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uq_classroom_join_code UNIQUE (join_code),
    CONSTRAINT fk_classroom_teacher FOREIGN KEY (teacher_id)
        REFERENCES teacher (id) ON DELETE CASCADE,
    INDEX idx_classroom_teacher (teacher_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE student (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    classroom_id  BIGINT       NOT NULL,
    display_name  VARCHAR(100) NOT NULL,
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    -- cùng tên trong cùng lớp = cùng một học sinh (US-07)
    CONSTRAINT uq_student_class_name UNIQUE (classroom_id, display_name),
    CONSTRAINT fk_student_classroom FOREIGN KEY (classroom_id)
        REFERENCES classroom (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE vocab_list (
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    classroom_id  BIGINT       NOT NULL,
    title         VARCHAR(150) NOT NULL,
    created_at    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_vocab_list_classroom FOREIGN KEY (classroom_id)
        REFERENCES classroom (id) ON DELETE CASCADE,
    INDEX idx_vocab_list_classroom (classroom_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE vocab_item (
    id                BIGINT       NOT NULL AUTO_INCREMENT,
    vocab_list_id     BIGINT       NOT NULL,
    word              VARCHAR(100) NOT NULL,
    part_of_speech    VARCHAR(20)  NOT NULL,   -- noun, verb, adj, adv...
    meaning           VARCHAR(255) NOT NULL,
    example_sentence  VARCHAR(500) NULL,
    PRIMARY KEY (id),
    -- cho phép cùng một từ khác loại từ (vd: "plant" noun / verb)
    CONSTRAINT uq_vocab_item UNIQUE (vocab_list_id, word, part_of_speech),
    CONSTRAINT fk_vocab_item_list FOREIGN KEY (vocab_list_id)
        REFERENCES vocab_list (id) ON DELETE CASCADE,
    -- phục vụ chọn đáp án nhiễu cùng loại từ trong cùng danh sách
    INDEX idx_vocab_item_list_pos (vocab_list_id, part_of_speech)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;