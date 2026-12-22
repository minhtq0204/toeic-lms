package com.toeic.lms.demo.quiz.dto;

import com.toeic.lms.demo.quiz.entity.QuestionType;

import java.util.List;

/**
 * Câu hỏi nhìn từ phía GIÁO VIÊN: có correctIndex.
 * Học sinh sẽ dùng một DTO riêng không có field này (Ngày 10), thay vì dùng chung DTO và gán null,
 * để không bao giờ lỡ tay trả đáp án cho học sinh.
 */
public record QuestionTeacherView(Long id, int position, QuestionType type, String prompt,
                                  List<String> options, int correctIndex) {
}
