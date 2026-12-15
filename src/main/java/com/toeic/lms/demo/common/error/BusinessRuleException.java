package com.toeic.lms.demo.common.error;

/** Lỗi quy tắc nghiệp vụ (422). code có thể cụ thể hơn, ví dụ NOT_ENOUGH_ITEMS. */
public class BusinessRuleException extends ApiException {
    public BusinessRuleException(String message) {
        super(ErrorCode.BUSINESS_RULE, message);
    }

    public BusinessRuleException(String code, String message) {
        super(ErrorCode.BUSINESS_RULE, code, message);
    }
}
