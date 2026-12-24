package com.toeic.lms.demo.attempt.dto;

/**
 * Kết quả của GET /api/attempts/{id}. Có 2 dạng:
 * - {@link AttemptInProgressView}: chưa nộp, KHÔNG có đáp án đúng
 * - {@link AttemptResultView}: đã nộp, có đáp án đúng, lựa chọn của học sinh và điểm
 * sealed: chỉ 2 class này được cài đặt interface, đọc code là biết đủ các trường hợp.
 */
public sealed interface AttemptView permits AttemptInProgressView, AttemptResultView {
}
