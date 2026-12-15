package com.toeic.lms.demo.common.error;

public class UnauthorizedException extends ApiException {
    public UnauthorizedException(String message) {
        super(ErrorCode.UNAUTHORIZED, message);
    }

    public UnauthorizedException() {
        this("Chưa xác thực");
    }
}
