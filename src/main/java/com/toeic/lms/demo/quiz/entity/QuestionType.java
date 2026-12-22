package com.toeic.lms.demo.quiz.entity;

/**
 * Dạng câu hỏi. Tên enum trùng với giá trị cột question.type (ràng buộc CHECK trong migration V2).
 * WORD_TO_MEANING: cho từ, chọn nghĩa đúng (tài liệu gọi là MEANING).
 * CLOZE: câu ví dụ có chỗ trống, chọn từ điền vào (tài liệu gọi là BLANK, giống phần 5 TOEIC).
 */
public enum QuestionType {
    WORD_TO_MEANING,
    CLOZE
}
