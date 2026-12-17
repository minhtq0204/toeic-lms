package com.toeic.lms.demo.common.error;

import java.util.List;

/**
 * Lỗi dữ liệu đầu vào (400 VALIDATION_ERROR) kèm danh sách lỗi chi tiết.
 * Dùng khi dữ liệu không đến từ body JSON nên @Valid không bắt được, ví dụ file CSV.
 */
public class ValidationException extends ApiException {

    private final List<ErrorResponse.FieldErrorDetail> details;

    public ValidationException(String message, List<ErrorResponse.FieldErrorDetail> details) {
        super(ErrorCode.VALIDATION_ERROR, message);
        this.details = details;
    }

    @Override
    public List<ErrorResponse.FieldErrorDetail> getDetails() {
        return details;
    }
}
