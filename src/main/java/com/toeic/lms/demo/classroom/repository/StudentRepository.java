package com.toeic.lms.demo.classroom.repository;

import com.toeic.lms.demo.classroom.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Long> {

    boolean existsByClassroomIdAndDisplayNameIgnoreCase(Long classroomId, String displayName);
}
