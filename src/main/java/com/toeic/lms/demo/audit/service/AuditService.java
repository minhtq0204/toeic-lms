package com.toeic.lms.demo.audit.service;

import com.toeic.lms.demo.audit.entity.AuditAction;
import com.toeic.lms.demo.audit.entity.AuditLog;
import com.toeic.lms.demo.audit.repository.AuditLogRepository;
import com.toeic.lms.demo.common.security.AuthPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.util.Map;

/**
 * Ghi nhật ký thao tác quan trọng.
 *
 * Cách dùng: gọi record(...) TRỰC TIẾP trong service, ngay trong hàm đang làm thao tác chính.
 * Propagation.MANDATORY bắt buộc phải có transaction đang chạy (không có thì ném lỗi ngay khi dev),
 * nhờ vậy dòng audit và thao tác chính cùng commit hoặc cùng rollback: không bao giờ có
 * "audit ghi là đã xóa" trong khi việc xóa thật ra bị lỗi.
 *
 * before và after chỉ chứa các trường cần thiết (truyền Map tự chọn), KHÔNG BAO GIỜ đưa vào
 * mật khẩu, hash mật khẩu hay token.
 */
@Service
@RequiredArgsConstructor
public class AuditService {

    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    @Transactional(propagation = Propagation.MANDATORY)
    public void record(AuditAction action, String entityType, Long entityId, Long ownerTeacherId,
                       Map<String, ?> before, Map<String, ?> after) {
        // 1. Ai đang thao tác? Lấy từ SecurityContext (token của request hiện tại)
        AuthPrincipal actor = currentActorOrNull();
        String actorType = actor == null ? "SYSTEM" : actor.role().name();
        Long actorId = actor == null ? null : actor.actorId();

        // 2. Đổi before / after sang chuỗi JSON
        String beforeJson = toJsonOrNull(before);
        String afterJson = toJsonOrNull(after);

        // 3. Lưu (cùng transaction với thao tác chính)
        auditLogRepository.save(new AuditLog(ownerTeacherId, actorType, actorId, action,
                entityType, entityId, beforeJson, afterJson));
    }

    private AuthPrincipal currentActorOrNull() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getPrincipal() instanceof AuthPrincipal principal) {
            return principal;
        }
        return null;
    }

    private String toJsonOrNull(Map<String, ?> data) {
        return data == null ? null : objectMapper.writeValueAsString(data);
    }
}
