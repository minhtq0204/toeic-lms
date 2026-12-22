package com.toeic.lms.demo.quiz.generator;

import com.toeic.lms.demo.quiz.entity.QuestionType;

import java.util.List;

/**
 * Một câu hỏi vừa sinh ra, chưa lưu DB.
 *
 * @param options      đúng 4 đáp án, đã xáo trộn
 * @param correctIndex vị trí (0..3) của đáp án đúng trong options
 * @param vocabItemId  id của từ được hỏi
 */
public record GeneratedQuestion(QuestionType type, String prompt, List<String> options,
                                int correctIndex, Long vocabItemId) {
}
