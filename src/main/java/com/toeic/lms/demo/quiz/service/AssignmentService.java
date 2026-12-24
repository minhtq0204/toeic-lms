package com.toeic.lms.demo.quiz.service;

import com.toeic.lms.demo.audit.entity.AuditAction;
import com.toeic.lms.demo.audit.entity.AuditEntityType;
import com.toeic.lms.demo.audit.service.AuditService;
import com.toeic.lms.demo.classroom.entity.Classroom;
import com.toeic.lms.demo.classroom.service.ClassroomService;
import com.toeic.lms.demo.common.error.ConflictException;
import com.toeic.lms.demo.common.error.NotFoundException;
import com.toeic.lms.demo.quiz.dto.AssignQuizRequest;
import com.toeic.lms.demo.quiz.dto.AssignmentResponse;
import com.toeic.lms.demo.quiz.dto.StudentAssignmentView;
import com.toeic.lms.demo.quiz.entity.Quiz;
import com.toeic.lms.demo.quiz.entity.QuizAssignment;
import com.toeic.lms.demo.quiz.repository.QuizAssignmentRepository;
import com.toeic.lms.demo.quiz.repository.QuizRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Giáo viên giao quiz cho lớp; học sinh xem các bài được giao cho lớp mình. */
@Service
@RequiredArgsConstructor
public class AssignmentService {

    private final QuizRepository quizRepository;
    private final QuizAssignmentRepository assignmentRepository;
    private final ClassroomService classroomService;
    private final AuditService auditService;
    private final Clock clock;

    @Transactional
    public AssignmentResponse assign(Long teacherId, Long quizId, AssignQuizRequest request) {
        // 1. Quiz và lớp đều phải thuộc giáo viên này (không thì 404)
        Quiz quiz = quizRepository.findOwnedByTeacher(quizId, teacherId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy quiz"));
        Classroom classroom = classroomService.findOwnedClass(teacherId, request.classroomId());

        // 2. Không giao 2 lần cho cùng một lớp
        if (assignmentRepository.existsByQuizIdAndClassroomId(quiz.getId(), classroom.getId())) {
            throw new ConflictException("Quiz này đã được giao cho lớp");
        }

        // 3. Lưu. saveAndFlush + bắt lỗi unique để chặn cả trường hợp 2 request giao cùng lúc.
        QuizAssignment assignment;
        try {
            assignment = assignmentRepository.saveAndFlush(
                    new QuizAssignment(quiz.getId(), classroom.getId(), clock.instant(), request.dueAt()));
        } catch (DataIntegrityViolationException e) {
            throw new ConflictException("Quiz này đã được giao cho lớp");
        }

        // 4. Ghi nhật ký. Dùng LinkedHashMap vì dueAt có thể null (Map.of không nhận null).
        Map<String, Object> after = new LinkedHashMap<>();
        after.put("quizId", quiz.getId());
        after.put("classroomId", classroom.getId());
        after.put("dueAt", request.dueAt() == null ? null : request.dueAt().toString());
        auditService.record(AuditAction.QUIZ_ASSIGNED, AuditEntityType.ASSIGNMENT, assignment.getId(),
                teacherId, null, after);

        return AssignmentResponse.from(assignment);
    }

    @Transactional(readOnly = true)
    public List<StudentAssignmentView> listForClass(Long classId) {
        return assignmentRepository.findViewsForClass(classId);
    }
}
