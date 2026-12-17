package com.toeic.lms.demo.classroom.controller;

import com.toeic.lms.demo.classroom.dto.ClassResponse;
import com.toeic.lms.demo.classroom.dto.CreateClassRequest;
import com.toeic.lms.demo.classroom.dto.UpdateClassRequest;
import com.toeic.lms.demo.classroom.service.ClassroomService;
import com.toeic.lms.demo.common.dto.PageResponse;
import com.toeic.lms.demo.common.security.CurrentUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * API quản lý lớp học. Chỉ giáo viên được gọi (token học sinh nhận 403).
 * Controller chỉ làm 3 việc: nhận request, lấy teacherId đang đăng nhập, gọi service.
 * Toàn bộ logic nằm ở ClassroomService.
 */
@RestController
@RequestMapping("/api/classes")
@PreAuthorize("hasRole('TEACHER')")
@Tag(name = "Classes")
@RequiredArgsConstructor
public class ClassroomController {

    private final ClassroomService classroomService;
    private final CurrentUser currentUser;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Tạo lớp, hệ thống sinh mã tham gia 6 ký tự")
    public ClassResponse create(@Valid @RequestBody CreateClassRequest request) {
        return classroomService.createClass(currentUser.teacherId(), request);
    }

    @GetMapping
    @Operation(summary = "Danh sách lớp của giáo viên đang đăng nhập (mới nhất trước)")
    public PageResponse<ClassResponse> list(@RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "20") int size) {
        return classroomService.listClasses(currentUser.teacherId(), page, size);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Xem một lớp. Lớp của giáo viên khác trả 404")
    public ClassResponse get(@PathVariable Long id) {
        return classroomService.getClass(currentUser.teacherId(), id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Đổi tên lớp. Mã tham gia giữ nguyên")
    public ClassResponse update(@PathVariable Long id, @Valid @RequestBody UpdateClassRequest request) {
        return classroomService.updateClass(currentUser.teacherId(), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Xóa lớp và toàn bộ dữ liệu của lớp (học sinh, từ vựng, bài giao)")
    public void delete(@PathVariable Long id) {
        classroomService.deleteClass(currentUser.teacherId(), id);
    }
}
