package com.toeic.lms.demo.quiz.generator;

import com.toeic.lms.demo.quiz.entity.QuestionType;

import java.util.List;
import java.util.Optional;

/**
 * Bộ sinh câu hỏi cho MỘT từ.
 * Mỗi dạng câu hỏi (từ sang nghĩa, điền chỗ trống) là một class cài đặt interface này.
 */
public interface QuestionGenerator {

    /** Dạng câu hỏi mà bộ sinh này tạo ra. */
    QuestionType type();

    /**
     * Sinh một câu hỏi cho từ target.
     *
     * @param target   từ cần hỏi
     * @param allWords toàn bộ từ trong danh sách (dùng để chọn đáp án nhiễu)
     * @return câu hỏi, hoặc Optional rỗng nếu không sinh được cho từ này
     *         (ví dụ không đủ 3 đáp án nhiễu khác nhau, hoặc từ không có câu ví dụ)
     */
    Optional<GeneratedQuestion> generateFor(VocabWord target, List<VocabWord> allWords);
}
