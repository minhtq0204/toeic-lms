package com.toeic.lms.demo.audit.controller;

import com.toeic.lms.demo.audit.dto.AuditLogResponse;
import com.toeic.lms.demo.audit.repository.AuditLogRepository;
import com.toeic.lms.demo.common.dto.PageResponse;
import com.toeic.lms.demo.common.security.CurrentUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Giáo viên xem nhật ký thao tác trên dữ liệu của mình (chỉ thấy log có owner_teacher_id là mình).
 * Chỉ đọc dữ liệu, không có logic, nên controller gọi thẳng repository.
 */
@RestController
@RequestMapping("/api/audit-logs")
@PreAuthorize("hasRole('TEACHER')")
@Tag(name = "Audit logs")
@RequiredArgsConstructor
public class AuditLogController {

    private static final int MAX_PAGE_SIZE = 100;

    private final AuditLogRepository auditLogRepository;
    private final CurrentUser currentUser;

    @GetMapping
    @Operation(summary = "Nhật ký thao tác, mới nhất trước. Lọc theo entityType (CLASS, QUIZ, QUESTION, ASSIGNMENT, ATTEMPT) và entityId")
    public PageResponse<AuditLogResponse> list(@RequestParam(required = false) String entityType,
                                               @RequestParam(required = false) Long entityId,
                                               @RequestParam(defaultValue = "0") int page,
                                               @RequestParam(defaultValue = "20") int size) {
        var pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), MAX_PAGE_SIZE),
                Sort.by(Sort.Direction.DESC, "createdAt").and(Sort.by(Sort.Direction.DESC, "id")));
        var logs = auditLogRepository.search(currentUser.teacherId(), entityType, entityId, pageable);
        return PageResponse.of(logs, AuditLogResponse::from);
    }
}
