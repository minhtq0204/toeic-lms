package com.toeic.lms.demo.classroom.service;

import com.toeic.lms.demo.audit.entity.AuditAction;
import com.toeic.lms.demo.audit.entity.AuditEntityType;
import com.toeic.lms.demo.audit.service.AuditService;
import com.toeic.lms.demo.classroom.dto.ClassResponse;
import com.toeic.lms.demo.classroom.dto.CreateClassRequest;
import com.toeic.lms.demo.classroom.dto.UpdateClassRequest;
import com.toeic.lms.demo.classroom.entity.Classroom;
import com.toeic.lms.demo.classroom.repository.ClassroomRepository;
import com.toeic.lms.demo.common.dto.PageResponse;
import com.toeic.lms.demo.common.error.BusinessRuleException;
import com.toeic.lms.demo.common.error.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

/**
 * Nghiệp vụ quản lý lớp học của giáo viên.
 *
 * Quy tắc quan trọng nhất: giáo viên CHỈ được thao tác trên lớp của chính mình.
 * Mọi truy vấn một lớp cụ thể đều đi qua {@link #findOwnedClass}, hàm này tìm theo
 * cả id lớp lẫn teacherId. Lớp của người khác sẽ "không tìm thấy" => trả 404 (không trả 403
 * để người ngoài không biết lớp đó có tồn tại).
 */
@Service
@RequiredArgsConstructor // Lombok sinh constructor cho các field final => Spring tự inject
public class ClassroomService {

    /** Số lần thử lại tối đa khi mã tham gia sinh ra bị trùng. */
    private static final int MAX_JOIN_CODE_ATTEMPTS = 5;

    /** Kích thước trang lớn nhất cho phép, tránh client xin 1 triệu dòng một lúc. */
    private static final int MAX_PAGE_SIZE = 100;

    private final ClassroomRepository classroomRepository;
    private final JoinCodeGenerator joinCodeGenerator;
    private final AuditService auditService;

    // ------------------------------------------------------------------
    // Tạo lớp
    // ------------------------------------------------------------------

    @Transactional
    public ClassResponse createClass(Long teacherId, CreateClassRequest request) {
        // 1. Sinh mã tham gia chưa ai dùng
        String joinCode = generateUniqueJoinCode();

        // 2. Lưu lớp mới, gắn với giáo viên đang đăng nhập
        Classroom classroom = new Classroom(teacherId, request.name().trim(), joinCode);
        Classroom saved = classroomRepository.save(classroom);

        // 3. Đổi entity sang DTO trả về cho client
        return ClassResponse.from(saved);
    }

    // ------------------------------------------------------------------
    // Xem danh sách và chi tiết
    // ------------------------------------------------------------------

    @Transactional(readOnly = true)
    public PageResponse<ClassResponse> listClasses(Long teacherId, int page, int size) {
        Pageable pageable = buildPageable(page, size);
        Page<Classroom> classes = classroomRepository.findByTeacherId(teacherId, pageable);
        return PageResponse.of(classes, ClassResponse::from);
    }

    @Transactional(readOnly = true)
    public ClassResponse getClass(Long teacherId, Long classId) {
        Classroom classroom = findOwnedClass(teacherId, classId);
        return ClassResponse.from(classroom);
    }

    // ------------------------------------------------------------------
    // Sửa và xóa
    // ------------------------------------------------------------------

    @Transactional
    public ClassResponse updateClass(Long teacherId, Long classId, UpdateClassRequest request) {
        // 1. Kiểm tra lớp có thuộc giáo viên này không (không thì ném 404)
        Classroom classroom = findOwnedClass(teacherId, classId);

        // 2. Đổi tên. Không cần gọi save(): entity đang được JPA quản lý trong transaction,
        //    khi transaction commit, Hibernate tự phát hiện thay đổi và chạy UPDATE (dirty checking).
        classroom.rename(request.name().trim());

        return ClassResponse.from(classroom);
    }

    @Transactional
    public void deleteClass(Long teacherId, Long classId) {
        // 1. Kiểm tra quyền sở hữu
        Classroom classroom = findOwnedClass(teacherId, classId);

        // 2. Ghi nhật ký (cùng transaction: nếu xóa lỗi thì dòng nhật ký cũng bị rollback)
        auditService.record(AuditAction.CLASS_DELETED, AuditEntityType.CLASS, classroom.getId(), teacherId,
                Map.of("name", classroom.getName(), "joinCode", classroom.getJoinCode()), null);

        // 3. Xóa lớp. Học sinh, danh sách từ vựng, bài giao của lớp được DB xóa theo
        //    nhờ khóa ngoại ON DELETE CASCADE trong migration V1, V2.
        classroomRepository.delete(classroom);
    }

    // ------------------------------------------------------------------
    // Hàm dùng chung
    // ------------------------------------------------------------------

    /**
     * Tìm lớp theo id NHƯNG chỉ trong các lớp của giáo viên này.
     * Các service khác (vocab, quiz...) cũng gọi hàm này để kiểm tra quyền trước khi làm việc với lớp.
     *
     * @throws NotFoundException nếu lớp không tồn tại hoặc thuộc giáo viên khác
     */
    @Transactional(readOnly = true)
    public Classroom findOwnedClass(Long teacherId, Long classId) {
        return classroomRepository.findByIdAndTeacherId(classId, teacherId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy lớp"));
    }

    /**
     * Sinh mã tham gia, nếu trùng với mã đã có thì thử lại, tối đa 5 lần.
     * Với 32^6 (khoảng 1 tỷ) tổ hợp, trùng 5 lần liên tiếp gần như không xảy ra.
     */
    private String generateUniqueJoinCode() {
        for (int attempt = 1; attempt <= MAX_JOIN_CODE_ATTEMPTS; attempt++) {
            String code = joinCodeGenerator.next();
            boolean alreadyUsed = classroomRepository.existsByJoinCode(code);
            if (!alreadyUsed) {
                return code;
            }
        }
        throw new BusinessRuleException("JOIN_CODE_EXHAUSTED", "Không tạo được mã lớp, vui lòng thử lại");
    }

    /** Lớp mới nhất hiện trước. page âm thì về 0, size nằm trong khoảng 1..100. */
    private Pageable buildPageable(int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), MAX_PAGE_SIZE);
        return PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.DESC, "id"));
    }
}
