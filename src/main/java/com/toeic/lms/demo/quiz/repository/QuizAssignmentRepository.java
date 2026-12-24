package com.toeic.lms.demo.quiz.repository;

import com.toeic.lms.demo.quiz.dto.StudentAssignmentView;
import com.toeic.lms.demo.quiz.entity.QuizAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface QuizAssignmentRepository extends JpaRepository<QuizAssignment, Long> {

    boolean existsByQuizIdAndClassroomId(Long quizId, Long classroomId);

    Optional<QuizAssignment> findByQuizIdAndClassroomId(Long quizId, Long classroomId);

    /** Các bài đã giao cho một lớp, kèm tên quiz, mới giao nhất trước. Dựng thẳng DTO trong câu query. */
    @Query("""
            select new com.toeic.lms.demo.quiz.dto.StudentAssignmentView(a.id, q.id, q.title, a.assignedAt, a.dueAt)
            from QuizAssignment a, Quiz q
            where q.id = a.quizId
              and a.classroomId = :classId
            order by a.assignedAt desc
            """)
    List<StudentAssignmentView> findViewsForClass(@Param("classId") Long classId);
}
