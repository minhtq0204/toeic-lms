package com.toeic.lms.demo.vocab.csv;

/** Một lỗi trong file CSV: dòng nào, cột nào, sai gì. */
public record CsvError(int line, String field, String message) {
}
