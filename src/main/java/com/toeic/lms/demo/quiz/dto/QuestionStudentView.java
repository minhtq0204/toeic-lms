package com.toeic.lms.demo.quiz.dto;

import com.toeic.lms.demo.quiz.entity.QuestionType;

import java.util.List;

/**
 * Câu hỏi nhìn từ phía HỌC SINH khi đang làm bài: KHÔNG có correctIndex.
 * Đây là DTO riêng (không dùng chung QuestionTeacherView rồi gán null), nên không thể lỡ tay lộ đáp án.
 */
public record QuestionStudentView(Long id, int position, QuestionType type, String prompt, List<String> options) {
}
