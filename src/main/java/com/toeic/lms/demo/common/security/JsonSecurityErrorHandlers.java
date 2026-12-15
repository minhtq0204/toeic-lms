package com.toeic.lms.demo.common.security;

import tools.jackson.databind.ObjectMapper;
import com.toeic.lms.demo.common.error.ErrorCode;
import com.toeic.lms.demo.common.error.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/** Trả 401 và 403 dạng JSON cùng định dạng lỗi chung, thay vì trang HTML mặc định. */
@Component
public class JsonSecurityErrorHandlers {

    private final ObjectMapper objectMapper;

    public JsonSecurityErrorHandlers(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public AuthenticationEntryPoint entryPoint() {
        return (req, res, ex) -> write(res, req, ErrorCode.UNAUTHORIZED, "Chưa đăng nhập hoặc token không hợp lệ");
    }

    public AccessDeniedHandler accessDeniedHandler() {
        return (req, res, ex) -> write(res, req, ErrorCode.FORBIDDEN, "Không có quyền truy cập");
    }

    private void write(HttpServletResponse res, HttpServletRequest req, ErrorCode code, String message)
            throws IOException {
        res.setStatus(code.status().value());
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        res.setCharacterEncoding(StandardCharsets.UTF_8.name());
        objectMapper.writeValue(res.getOutputStream(), ErrorResponse.of(code, message, req.getRequestURI(), null));
    }
}
