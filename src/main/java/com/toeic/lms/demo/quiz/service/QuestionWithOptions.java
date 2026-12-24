package com.toeic.lms.demo.quiz.service;

import com.toeic.lms.demo.quiz.dto.QuestionStudentView;
import com.toeic.lms.demo.quiz.dto.QuestionTeacherView;
import com.toeic.lms.demo.quiz.entity.Question;

import java.util.List;

/**
 * Một câu hỏi kèm 4 đáp án đã đọc từ DB. Dùng nội bộ giữa các service, không trả thẳng ra API.
 * Muốn trả ra API thì đổi sang view phù hợp: giáo viên (có đáp án) hoặc học sinh (không có).
 */
public record QuestionWithOptions(Question question, List<String> options, int correctIndex) {

    public QuestionTeacherView toTeacherView() {
        return new QuestionTeacherView(question.getId(), question.getPosition(), question.getType(),
                question.getPrompt(), options, correctIndex);
    }

    public QuestionStudentView toStudentView() {
        return new QuestionStudentView(question.getId(), question.getPosition(), question.getType(),
                question.getPrompt(), options);
    }
}
