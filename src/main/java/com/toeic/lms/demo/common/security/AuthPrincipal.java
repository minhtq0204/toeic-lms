package com.toeic.lms.demo.common.security;

/**
 * Người dùng đã xác thực, lấy từ JWT. Giáo viên có teacherId; học sinh có studentId và classId.
 */
public record AuthPrincipal(Role role, Long teacherId, Long studentId, Long classId) {

    public static AuthPrincipal teacher(Long teacherId) {
        return new AuthPrincipal(Role.TEACHER, teacherId, null, null);
    }

    public static AuthPrincipal student(Long studentId, Long classId) {
        return new AuthPrincipal(Role.STUDENT, null, studentId, classId);
    }

    /** id của người thao tác, dùng cho audit log. */
    public Long actorId() {
        return role == Role.TEACHER ? teacherId : studentId;
    }
}
