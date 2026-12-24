package com.toeic.lms.demo.auth.service;

import com.toeic.lms.demo.auth.dto.StudentJoinRequest;
import com.toeic.lms.demo.auth.dto.StudentTokenResponse;
import com.toeic.lms.demo.classroom.entity.Classroom;
import com.toeic.lms.demo.classroom.entity.Student;
import com.toeic.lms.demo.classroom.repository.ClassroomRepository;
import com.toeic.lms.demo.classroom.repository.StudentRepository;
import com.toeic.lms.demo.common.error.ConflictException;
import com.toeic.lms.demo.common.error.NotFoundException;
import com.toeic.lms.demo.common.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

/**
 * Học sinh vào lớp bằng mã lớp và tên hiển thị.
 *
 * Hạn chế đã biết (ghi trong README): chưa có "đăng nhập lại" cho học sinh. Hết token 4 giờ,
 * học sinh không vào lại được bằng cùng tên vì tên đã tồn tại (409).
 */
@Service
@RequiredArgsConstructor
public class StudentJoinService {

    private final ClassroomRepository classroomRepository;
    private final StudentRepository studentRepository;
    private final JwtService jwtService;

    @Transactional
    public StudentTokenResponse join(StudentJoinRequest request) {
        // 1. Tìm lớp theo mã (mã luôn viết hoa, nên đổi chữ học sinh gõ sang chữ hoa)
        String joinCode = request.joinCode().trim().toUpperCase(Locale.ROOT);
        Classroom classroom = classroomRepository.findByJoinCode(joinCode)
                .orElseThrow(() -> new NotFoundException("Mã lớp không đúng"));

        // 2. Tên không được trùng với học sinh khác trong lớp
        String displayName = request.displayName().trim();
        if (studentRepository.existsByClassroomIdAndDisplayNameIgnoreCase(classroom.getId(), displayName)) {
            throw new ConflictException("Tên này đã có trong lớp, hãy chọn tên khác");
        }

        // 3. Tạo học sinh. saveAndFlush để nếu 2 người cùng gửi một tên một lúc,
        //    ràng buộc unique trong DB báo lỗi ngay tại đây và ta đổi thành 409.
        Student student;
        try {
            student = studentRepository.saveAndFlush(new Student(classroom.getId(), displayName));
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException("Tên này đã có trong lớp, hãy chọn tên khác");
        }

        // 4. Cấp token vai trò STUDENT, mang studentId và classId
        JwtService.IssuedToken token = jwtService.issueStudentToken(student.getId(), classroom.getId());
        return new StudentTokenResponse(token.token(), token.expiresInSeconds(), student.getId(),
                classroom.getId(), student.getDisplayName());
    }
}
