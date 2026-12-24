package com.toeic.lms.demo.quiz.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

/** Giao một quiz cho một lớp (bảng quiz_assignment, migration V2). Mỗi quiz chỉ giao một lần cho mỗi lớp. */
@Entity
@Table(name = "quiz_assignment")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class QuizAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "quiz_id", nullable = false, updatable = false)
    private Long quizId;

    @Column(name = "classroom_id", nullable = false, updatable = false)
    private Long classroomId;

    @Column(name = "assigned_at", nullable = false, updatable = false)
    private Instant assignedAt;

    /** Hạn nộp. null = không có hạn. */
    @Column(name = "due_at")
    private Instant dueAt;

    /** Cột có sẵn trong V2, chưa dùng tới. */
    @Column(name = "time_limit_minutes")
    private Integer timeLimitMinutes;

    public QuizAssignment(Long quizId, Long classroomId, Instant assignedAt, Instant dueAt) {
        this.quizId = quizId;
        this.classroomId = classroomId;
        this.assignedAt = assignedAt;
        this.dueAt = dueAt;
    }

    /** Đã quá hạn nộp tại thời điểm now chưa? */
    public boolean isOverdue(Instant now) {
        return dueAt != null && now.isAfter(dueAt);
    }
}
