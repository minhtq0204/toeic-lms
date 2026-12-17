package com.toeic.lms.demo.common.error;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;
import java.util.List;

/** Định dạng lỗi chung cho mọi phản hồi 4xx và 5xx. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        Instant timestamp,
        int status,
        String code,
        String message,
        String path,
        List<FieldErrorDetail> details) {

    /**
     * Một lỗi chi tiết. line chỉ có khi lỗi đến từ file (ví dụ CSV), lỗi body JSON thì line = null
     * và không xuất hiện trong JSON trả về.
     */
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record FieldErrorDetail(Integer line, String field, String message) {
        public FieldErrorDetail(String field, String message) {
            this(null, field, message);
        }
    }

    public static ErrorResponse of(ErrorCode code, String message, String path, List<FieldErrorDetail> details) {
        return new ErrorResponse(Instant.now(), code.status().value(), code.name(), message, path, details);
    }
}
