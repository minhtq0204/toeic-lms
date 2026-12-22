package com.toeic.lms.demo.quiz.generator;

/**
 * Dữ liệu một từ vựng mà bộ sinh câu hỏi cần.
 * Dùng record riêng thay vì entity VocabItem để bộ sinh không phụ thuộc JPA và test dễ dàng.
 */
public record VocabWord(Long id, String word, String partOfSpeech, String meaning, String example) {
}
