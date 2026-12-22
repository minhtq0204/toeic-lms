package com.toeic.lms.demo.quiz.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Một câu hỏi trong quiz (bảng question).
 * 4 đáp án của câu nằm ở bảng question_option, xem {@link QuestionOption}.
 */
@Entity
@Table(name = "question")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "quiz_id", nullable = false, updatable = false)
    private Long quizId;

    /** Từ vựng mà câu hỏi này kiểm tra. */
    @Column(name = "vocab_item_id", nullable = false, updatable = false)
    private Long vocabItemId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private QuestionType type;

    @Column(nullable = false, length = 600)
    private String prompt;

    /** Thứ tự câu trong quiz, bắt đầu từ 1 và luôn liên tục (1, 2, 3...). */
    @Column(nullable = false)
    private int position;

    public Question(Long quizId, Long vocabItemId, QuestionType type, String prompt, int position) {
        this.quizId = quizId;
        this.vocabItemId = vocabItemId;
        this.type = type;
        this.prompt = prompt;
        this.position = position;
    }

    public void changePrompt(String prompt) {
        this.prompt = prompt;
    }
}
