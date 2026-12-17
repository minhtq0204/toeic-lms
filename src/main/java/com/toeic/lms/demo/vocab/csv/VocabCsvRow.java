package com.toeic.lms.demo.vocab.csv;

/**
 * Một dòng hợp lệ đọc được từ file CSV.
 *
 * @param line         số dòng trong file (dòng tiêu đề là dòng 1), dùng khi cần báo lỗi
 * @param partOfSpeech đã chuẩn hóa về chữ thường
 * @param example      null nếu bỏ trống
 */
public record VocabCsvRow(int line, String word, String partOfSpeech, String meaning, String example) {
}
