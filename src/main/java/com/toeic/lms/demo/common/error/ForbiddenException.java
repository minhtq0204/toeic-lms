package com.toeic.lms.demo.common.error;

public class ForbiddenException extends ApiException {
    public ForbiddenException(String message) {
        super(ErrorCode.FORBIDDEN, message);
    }

    public ForbiddenException() {
        this("Không có quyền truy cập");
    }
}
