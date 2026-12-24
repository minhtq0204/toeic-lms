-- V5: bài làm của học sinh (Ngày 10, 11)

CREATE TABLE attempt (
    id            BIGINT      NOT NULL AUTO_INCREMENT,
    quiz_id       BIGINT      NOT NULL,
    student_id    BIGINT      NOT NULL,
    status        VARCHAR(20) NOT NULL,          -- IN_PROGRESS | SUBMITTED
    score         INT         NULL,              -- số câu đúng, chỉ có sau khi nộp
    started_at    DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    submitted_at  DATETIME    NULL,
    PRIMARY KEY (id),
    -- mỗi học sinh chỉ làm một quiz một lần
    CONSTRAINT uq_attempt_quiz_student UNIQUE (quiz_id, student_id),
    CONSTRAINT fk_attempt_quiz FOREIGN KEY (quiz_id)
        REFERENCES quiz (id) ON DELETE CASCADE,
    CONSTRAINT fk_attempt_student FOREIGN KEY (student_id)
        REFERENCES student (id) ON DELETE CASCADE,
    INDEX idx_attempt_student (student_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE attempt_answer (
    id            BIGINT   NOT NULL AUTO_INCREMENT,
    attempt_id    BIGINT   NOT NULL,
    question_id   BIGINT   NOT NULL,
    chosen_index  TINYINT  NULL,                 -- null = học sinh bỏ trống câu này
    is_correct    BOOLEAN  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_attempt_answer UNIQUE (attempt_id, question_id),
    CONSTRAINT fk_attempt_answer_attempt FOREIGN KEY (attempt_id)
        REFERENCES attempt (id) ON DELETE CASCADE,
    CONSTRAINT fk_attempt_answer_question FOREIGN KEY (question_id)
        REFERENCES question (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
