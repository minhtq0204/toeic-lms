package com.toeic.lms.demo.common.error;

public class NotFoundException extends ApiException {
    public NotFoundException(String message) {
        super(ErrorCode.NOT_FOUND, message);
    }

    public NotFoundException() {
        this("Không tìm thấy dữ liệu");
    }
}
