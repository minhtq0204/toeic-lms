package com.toeic.lms.demo.attempt.repository;

import com.toeic.lms.demo.attempt.entity.Attempt;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AttemptRepository extends JpaRepository<Attempt, Long> {

    boolean existsByQuizIdAndStudentId(Long quizId, Long studentId);

    /** Bài làm của chính học sinh này. */
    Optional<Attempt> findByIdAndStudentId(Long id, Long studentId);

    /** Bài làm của học sinh thuộc lớp do giáo viên teacherId sở hữu: attempt -> student -> classroom -> teacher. */
    @Query("""
            select a from Attempt a, Student s, Classroom c
            where a.id = :attemptId
              and s.id = a.studentId
              and c.id = s.classroomId
              and c.teacherId = :teacherId
            """)
    Optional<Attempt> findOwnedByTeacher(@Param("attemptId") Long attemptId, @Param("teacherId") Long teacherId);
}
