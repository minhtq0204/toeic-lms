package com.toeic.lms.demo.common.security;

import com.toeic.lms.demo.common.error.ForbiddenException;
import com.toeic.lms.demo.common.error.UnauthorizedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** Helper lấy người dùng hiện tại từ SecurityContext. */
@Component
public class CurrentUser {

    public AuthPrincipal get() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AuthPrincipal principal)) {
            throw new UnauthorizedException();
        }
        return principal;
    }

    public Long teacherId() {
        AuthPrincipal p = get();
        if (p.role() != Role.TEACHER) {
            throw new ForbiddenException();
        }
        return p.teacherId();
    }

    public Long studentId() {
        AuthPrincipal p = get();
        if (p.role() != Role.STUDENT) {
            throw new ForbiddenException();
        }
        return p.studentId();
    }

    /** Học sinh đang đăng nhập (có cả studentId và classId). Không phải học sinh thì 403. */
    public AuthPrincipal student() {
        AuthPrincipal p = get();
        if (p.role() != Role.STUDENT) {
            throw new ForbiddenException();
        }
        return p;
    }
}
