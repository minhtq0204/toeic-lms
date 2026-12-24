package com.toeic.lms.demo.auth.dto;

/** Token của học sinh (hết hạn sau 4 giờ) kèm id học sinh và id lớp. expiresIn tính bằng giây. */
public record StudentTokenResponse(String accessToken, long expiresIn, Long studentId, Long classId,
                                   String displayName) {
}
