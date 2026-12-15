package com.toeic.lms.demo.classroom.controller;

import com.toeic.lms.demo.classroom.dto.ClassResponse;
import com.toeic.lms.demo.classroom.dto.CreateClassRequest;
import com.toeic.lms.demo.classroom.service.ClassroomService;
import com.toeic.lms.demo.common.dto.PageResponse;
import com.toeic.lms.demo.common.security.CurrentUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/classes")
@PreAuthorize("hasRole('TEACHER')")
@Tag(name = "Classes")
public class ClassroomController {

    private final ClassroomService classroomService;
    private final CurrentUser currentUser;

    public ClassroomController(ClassroomService classroomService, CurrentUser currentUser) {
        this.classroomService = classroomService;
        this.currentUser = currentUser;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Tạo lớp, hệ thống sinh mã tham gia 6 ký tự")
    public ClassResponse create(@Valid @RequestBody CreateClassRequest req) {
        return classroomService.create(currentUser.teacherId(), req);
    }

    @GetMapping
    @Operation(summary = "Danh sách lớp của giáo viên đang đăng nhập (mới nhất trước)")
    public PageResponse<ClassResponse> list(@RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "20") int size) {
        return classroomService.list(currentUser.teacherId(), page, size);
    }
}
