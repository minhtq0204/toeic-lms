package com.toeic.lms.demo.classroom.repository;

import com.toeic.lms.demo.classroom.entity.Classroom;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClassroomRepository extends JpaRepository<Classroom, Long> {
    Page<Classroom> findByTeacherId(Long teacherId, Pageable pageable);

    /** Luôn truy vấn kèm teacherId để giáo viên khác nhận 404. */
    Optional<Classroom> findByIdAndTeacherId(Long id, Long teacherId);

    Optional<Classroom> findByJoinCode(String joinCode);

    boolean existsByJoinCode(String joinCode);
}
