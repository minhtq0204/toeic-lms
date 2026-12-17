package com.toeic.lms.demo.common.error;

import java.util.List;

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

    /** Danh sách lỗi chi tiết đưa vào "details". Mặc định không có, lớp con nào cần thì override. */
    public List<ErrorResponse.FieldErrorDetail> getDetails() {
        return null;
    }
}
