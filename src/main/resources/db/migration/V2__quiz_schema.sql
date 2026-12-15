-- V2: bài trắc nghiệm, câu hỏi, đáp án, giao bài (tuần 2–3)

CREATE TABLE quiz (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    vocab_list_id  BIGINT       NOT NULL,
    title          VARCHAR(150) NOT NULL,
    created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT fk_quiz_vocab_list FOREIGN KEY (vocab_list_id)
        REFERENCES vocab_list (id) ON DELETE CASCADE,
    INDEX idx_quiz_vocab_list (vocab_list_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE question (
    id             BIGINT       NOT NULL AUTO_INCREMENT,
    quiz_id        BIGINT       NOT NULL,
    vocab_item_id  BIGINT       NOT NULL,
    type           VARCHAR(30)  NOT NULL,   -- WORD_TO_MEANING | CLOZE
    prompt         VARCHAR(600) NOT NULL,
    position       INT          NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT chk_question_type CHECK (type IN ('WORD_TO_MEANING', 'CLOZE')),
    CONSTRAINT fk_question_quiz FOREIGN KEY (quiz_id)
        REFERENCES quiz (id) ON DELETE CASCADE,
    CONSTRAINT fk_question_vocab_item FOREIGN KEY (vocab_item_id)
        REFERENCES vocab_item (id) ON DELETE CASCADE,
    CONSTRAINT uq_question_position UNIQUE (quiz_id, position),
    INDEX idx_question_vocab_item (vocab_item_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE question_option (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    question_id  BIGINT       NOT NULL,
    content      VARCHAR(255) NOT NULL,
    is_correct   BOOLEAN      NOT NULL DEFAULT FALSE,
    position     TINYINT      NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_option_question FOREIGN KEY (question_id)
        REFERENCES question (id) ON DELETE CASCADE,
    CONSTRAINT uq_option_position UNIQUE (question_id, position),
    -- không cho hai đáp án trùng nội dung trong cùng một câu
    CONSTRAINT uq_option_content UNIQUE (question_id, content)
    -- "đúng 1 đáp án đúng mỗi câu" được kiểm tra ở service + test (MySQL không có ràng buộc này)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE quiz_assignment (
    id                  BIGINT   NOT NULL AUTO_INCREMENT,
    quiz_id             BIGINT   NOT NULL,
    classroom_id        BIGINT   NOT NULL,
    assigned_at         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    due_at              DATETIME NULL,
    time_limit_minutes  INT      NULL,
    PRIMARY KEY (id),
    -- không giao trùng một bài cho cùng một lớp (US-06)
    CONSTRAINT uq_assignment UNIQUE (quiz_id, classroom_id),
    CONSTRAINT fk_assignment_quiz FOREIGN KEY (quiz_id)
        REFERENCES quiz (id) ON DELETE CASCADE,
    CONSTRAINT fk_assignment_classroom FOREIGN KEY (classroom_id)
        REFERENCES classroom (id) ON DELETE CASCADE,
    INDEX idx_assignment_classroom (classroom_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;