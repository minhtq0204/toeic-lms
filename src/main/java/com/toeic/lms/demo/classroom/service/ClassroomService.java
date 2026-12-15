package com.toeic.lms.demo.classroom.service;

import com.toeic.lms.demo.classroom.dto.ClassResponse;
import com.toeic.lms.demo.classroom.dto.CreateClassRequest;
import com.toeic.lms.demo.classroom.entity.Classroom;
import com.toeic.lms.demo.classroom.repository.ClassroomRepository;
import com.toeic.lms.demo.common.dto.PageResponse;
import com.toeic.lms.demo.common.error.BusinessRuleException;
import com.toeic.lms.demo.common.error.NotFoundException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClassroomService {

    static final int MAX_JOIN_CODE_ATTEMPTS = 5;
    static final int MAX_PAGE_SIZE = 100;

    private final ClassroomRepository classroomRepository;
    private final JoinCodeGenerator joinCodeGenerator;

    public ClassroomService(ClassroomRepository classroomRepository, JoinCodeGenerator joinCodeGenerator) {
        this.classroomRepository = classroomRepository;
        this.joinCodeGenerator = joinCodeGenerator;
    }

    @Transactional
    public ClassResponse create(Long teacherId, CreateClassRequest req) {
        String code = uniqueJoinCode();
        Classroom saved = classroomRepository.save(new Classroom(teacherId, req.name().trim(), code));
        return ClassResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public PageResponse<ClassResponse> list(Long teacherId, int page, int size) {
        var pageable = PageRequest.of(Math.max(page, 0), Math.clamp(size, 1, MAX_PAGE_SIZE),
                Sort.by(Sort.Direction.DESC, "id"));
        return PageResponse.of(classroomRepository.findByTeacherId(teacherId, pageable), ClassResponse::from);
    }

    @Transactional(readOnly = true)
    public ClassResponse get(Long teacherId, Long id) {
        return ClassResponse.from(findOwned(teacherId, id));
    }

    /** Dùng chung cho các service khác (vocab, quiz) để kiểm tra lớp thuộc giáo viên. */
    @Transactional(readOnly = true)
    public Classroom findOwned(Long teacherId, Long id) {
        return classroomRepository.findByIdAndTeacherId(id, teacherId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy lớp"));
    }

    private String uniqueJoinCode() {
        for (int i = 0; i < MAX_JOIN_CODE_ATTEMPTS; i++) {
            String code = joinCodeGenerator.next();
            if (!classroomRepository.existsByJoinCode(code)) {
                return code;
            }
        }
        throw new BusinessRuleException("JOIN_CODE_EXHAUSTED", "Không tạo được mã lớp, vui lòng thử lại");
    }
}
