package com.toeic.lms.demo.vocab.dto;

/** Kết quả import CSV thành công: id danh sách mới và số từ đã lưu. */
public record ImportVocabResponse(Long id, int itemCount) {
}
