package com.toeic.lms.demo.attempt.service;

import com.toeic.lms.demo.quiz.service.QuestionWithOptions;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Chấm điểm một bài làm. Chỉ tính toán, không đụng DB, nên unit test rất dễ.
 *
 * Quy tắc: mỗi câu đúng được 1 điểm. Câu không trả lời tính là sai.
 */
public final class AttemptGrader {

    private AttemptGrader() {
    }

    /** Kết quả chấm một câu. chosenIndex = null nghĩa là bỏ trống. */
    public record GradedAnswer(Long questionId, Integer chosenIndex, boolean correct) {
    }

    public record GradingResult(List<GradedAnswer> answers, int score) {
    }

    /**
     * @param questions         toàn bộ câu hỏi của quiz (kèm đáp án đúng)
     * @param chosenByQuestion  lựa chọn của học sinh: questionId -> chosenIndex (câu bỏ trống thì không có trong map)
     */
    public static GradingResult grade(List<QuestionWithOptions> questions, Map<Long, Integer> chosenByQuestion) {
        List<GradedAnswer> answers = new ArrayList<>();
        int score = 0;

        for (QuestionWithOptions question : questions) {
            Long questionId = question.question().getId();
            Integer chosenIndex = chosenByQuestion.get(questionId); // null nếu bỏ trống

            boolean isCorrect = chosenIndex != null && chosenIndex == question.correctIndex();
            if (isCorrect) {
                score++;
            }
            answers.add(new GradedAnswer(questionId, chosenIndex, isCorrect));
        }
        return new GradingResult(answers, score);
    }
}
