package com.toeic.lms.demo.attempt.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Câu trả lời cho một câu hỏi trong một lượt làm bài (bảng attempt_answer).
 * Khi nộp bài, MỌI câu của quiz đều có một dòng: câu bỏ trống có chosenIndex = null và isCorrect = false.
 */
@Entity
@Table(name = "attempt_answer")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AttemptAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "attempt_id", nullable = false, updatable = false)
    private Long attemptId;

    @Column(name = "question_id", nullable = false, updatable = false)
    private Long questionId;

    @Column(name = "chosen_index", columnDefinition = "TINYINT")
    private Integer chosenIndex;

    @Column(name = "is_correct", nullable = false)
    private boolean correct;

    public AttemptAnswer(Long attemptId, Long questionId, Integer chosenIndex, boolean correct) {
        this.attemptId = attemptId;
        this.questionId = questionId;
        this.chosenIndex = chosenIndex;
        this.correct = correct;
    }
}
