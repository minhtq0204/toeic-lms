package com.toeic.lms.demo.vocab.csv;

import java.util.List;

/**
 * Kết quả đọc file CSV.
 *
 * @param rows         các dòng hợp lệ
 * @param errors       các lỗi tìm thấy (rỗng nếu file sạch)
 * @param dataRowCount tổng số dòng dữ liệu (không tính tiêu đề, không tính dòng trống), hợp lệ hay không
 */
public record CsvParseResult(List<VocabCsvRow> rows, List<CsvError> errors, int dataRowCount) {

    public boolean hasErrors() {
        return !errors.isEmpty();
    }
}
