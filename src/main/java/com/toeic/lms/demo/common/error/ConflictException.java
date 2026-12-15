package com.toeic.lms.demo.common.error;

public class ConflictException extends ApiException {
    public ConflictException(String message) {
        super(ErrorCode.CONFLICT, message);
    }

    public ConflictException() {
        this("Dữ liệu bị trùng");
    }
}
