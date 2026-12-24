package com.toeic.lms.demo.attempt.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

/** Một lượt làm quiz của một học sinh (bảng attempt, migration V5). */
@Entity
@Table(name = "attempt")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Attempt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "quiz_id", nullable = false, updatable = false)
    private Long quizId;

    @Column(name = "student_id", nullable = false, updatable = false)
    private Long studentId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AttemptStatus status;

    /** Số câu đúng. null khi chưa nộp. */
    private Integer score;

    @Column(name = "started_at", nullable = false, updatable = false)
    private Instant startedAt;

    @Column(name = "submitted_at")
    private Instant submittedAt;

    public Attempt(Long quizId, Long studentId, Instant startedAt) {
        this.quizId = quizId;
        this.studentId = studentId;
        this.startedAt = startedAt;
        this.status = AttemptStatus.IN_PROGRESS;
    }

    public boolean isSubmitted() {
        return status == AttemptStatus.SUBMITTED;
    }

    /** Đánh dấu đã nộp, lưu điểm và giờ nộp. */
    public void markSubmitted(int score, Instant submittedAt) {
        this.status = AttemptStatus.SUBMITTED;
        this.score = score;
        this.submittedAt = submittedAt;
    }
}
