package com.toeic.lms.demo.quiz.service;

import com.toeic.lms.demo.quiz.entity.Question;
import com.toeic.lms.demo.quiz.entity.QuestionOption;
import com.toeic.lms.demo.quiz.repository.QuestionOptionRepository;
import com.toeic.lms.demo.quiz.repository.QuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Đọc câu hỏi cùng đáp án từ DB. Dùng chung cho QuizService (giáo viên xem quiz)
 * và AttemptService (học sinh làm bài, chấm điểm).
 */
@Component
@RequiredArgsConstructor
public class QuestionLoader {

    private final QuestionRepository questionRepository;
    private final QuestionOptionRepository questionOptionRepository;

    /** Toàn bộ câu hỏi của quiz, theo thứ tự position. */
    public List<QuestionWithOptions> loadAllOfQuiz(Long quizId) {
        return attachOptions(questionRepository.findByQuizIdOrderByPositionAsc(quizId));
    }

    /**
     * Gắn đáp án cho một danh sách câu hỏi.
     * Lấy đáp án của TẤT CẢ câu trong một query (tránh N+1 query), rồi nhóm theo câu hỏi.
     */
    public List<QuestionWithOptions> attachOptions(List<Question> questions) {
        if (questions.isEmpty()) {
            return List.of();
        }
        List<Long> questionIds = questions.stream().map(Question::getId).toList();

        Map<Long, List<QuestionOption>> optionsByQuestion = new HashMap<>();
        for (QuestionOption option : questionOptionRepository.findByQuestionIdInOrderByQuestionIdAscPositionAsc(questionIds)) {
            optionsByQuestion.computeIfAbsent(option.getQuestionId(), id -> new ArrayList<>()).add(option);
        }

        List<QuestionWithOptions> result = new ArrayList<>();
        for (Question question : questions) {
            List<QuestionOption> options = optionsByQuestion.getOrDefault(question.getId(), List.of());
            result.add(toQuestionWithOptions(question, options));
        }
        return result;
    }

    private QuestionWithOptions toQuestionWithOptions(Question question, List<QuestionOption> options) {
        List<String> contents = new ArrayList<>();
        int correctIndex = -1;
        for (QuestionOption option : options) { // đã sắp theo position 0..3
            contents.add(option.getContent());
            if (option.isCorrect()) {
                correctIndex = option.getPosition();
            }
        }
        return new QuestionWithOptions(question, contents, correctIndex);
    }
}
