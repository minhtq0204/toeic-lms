package com.toeic.lms.demo.common.error;

/** Lớp cha cho các lỗi nghiệp vụ, mỗi lỗi gắn với một ErrorCode. */
public abstract class ApiException extends RuntimeException {
    private final ErrorCode errorCode;
    private final String code;

    protected ApiException(ErrorCode errorCode, String message) {
        this(errorCode, errorCode.name(), message);
    }

    /** code cho phép mã chi tiết hơn, ví dụ NOT_ENOUGH_ITEMS với status 422. */
    protected ApiException(ErrorCode errorCode, String code, String message) {
        super(message);
        this.errorCode = errorCode;
        this.code = code;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }

    public String getCode() {
        return code;
    }
}
