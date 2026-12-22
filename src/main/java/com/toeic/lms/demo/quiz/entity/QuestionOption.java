package com.toeic.lms.demo.quiz.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Một đáp án của câu hỏi (bảng question_option). Mỗi câu có đúng 4 đáp án, đúng 1 đáp án đúng.
 *
 * position đi từ 0 đến 3 và chính là "chỉ số đáp án" (index) mà API trả về:
 * correctIndex = position của đáp án có isCorrect = true.
 */
@Entity
@Table(name = "question_option")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class QuestionOption {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "question_id", nullable = false, updatable = false)
    private Long questionId;

    @Column(nullable = false, length = 255)
    private String content;

    @Column(name = "is_correct", nullable = false)
    private boolean correct;

    @Column(nullable = false, columnDefinition = "TINYINT")
    private int position;

    public QuestionOption(Long questionId, String content, boolean correct, int position) {
        this.questionId = questionId;
        this.content = content;
        this.correct = correct;
        this.position = position;
    }
}
