package com.toeic.lms.demo.quiz.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

/** Một bài quiz sinh từ một danh sách từ vựng (bảng quiz). */
@Entity
@Table(name = "quiz")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Quiz {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "vocab_list_id", nullable = false, updatable = false)
    private Long vocabListId;

    @Column(nullable = false, length = 150)
    private String title;

    @Enumerated(EnumType.STRING) // lưu chữ "DRAFT" thay vì số 0, đọc DB dễ hiểu hơn
    @Column(nullable = false, length = 20)
    private QuizStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public Quiz(Long vocabListId, String title) {
        this.vocabListId = vocabListId;
        this.title = title;
        this.status = QuizStatus.DRAFT;
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }
}
