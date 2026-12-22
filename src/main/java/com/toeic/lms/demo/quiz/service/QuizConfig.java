package com.toeic.lms.demo.quiz.service;

import com.toeic.lms.demo.quiz.generator.BlankQuestionGenerator;
import com.toeic.lms.demo.quiz.generator.MeaningQuestionGenerator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Random;

/**
 * Tạo bean cho bộ sinh câu hỏi.
 * Các bộ sinh nhận Random qua constructor (không tự new bên trong) để unit test truyền seed cố định.
 * Khi chạy thật, dùng chung một Random không seed.
 */
@Configuration
public class QuizConfig {

    @Bean
    public QuizGenerationService quizGenerationService() {
        Random random = new Random();
        return new QuizGenerationService(
                List.of(new MeaningQuestionGenerator(random), new BlankQuestionGenerator(random)),
                random);
    }
}
