package com.toeic.lms.demo.quiz.generator;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Chuẩn hóa nội dung đáp án để so sánh hai đáp án có "giống nhau" không.
 *
 * Vì sao phải bỏ cả dấu tiếng Việt? Bảng question_option có unique (question_id, content)
 * và collation utf8mb4_unicode_ci của MySQL coi "bàn" và "ban", "Hóa đơn" và "hoa don" là BẰNG nhau.
 * Nếu Java coi là khác nhau mà MySQL coi là trùng, lúc lưu sẽ lỗi 500. Nên ta so sánh giống MySQL:
 * không phân biệt hoa thường, không phân biệt dấu, bỏ khoảng trắng thừa.
 */
public final class AnswerNormalizer {

    private AnswerNormalizer() {
    }

    public static String normalize(String text) {
        String lower = text.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
        // Tách chữ có dấu thành chữ gốc + dấu ("á" -> "a" + "´"), rồi xóa phần dấu
        String withoutAccents = Normalizer.normalize(lower, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        // "đ" không tách được theo cách trên nên đổi tay
        return withoutAccents.replace('đ', 'd');
    }
}
