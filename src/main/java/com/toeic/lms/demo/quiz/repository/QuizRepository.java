package com.toeic.lms.demo.quiz.repository;

import com.toeic.lms.demo.quiz.entity.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface QuizRepository extends JpaRepository<Quiz, Long> {

    /**
     * Tìm quiz, nhưng chỉ khi nó thuộc giáo viên teacherId.
     * Chuỗi kiểm tra quyền: quiz -> vocab_list -> classroom -> teacher.
     */
    @Query("""
            select q from Quiz q, VocabList vl, Classroom c
            where q.id = :quizId
              and vl.id = q.vocabListId
              and c.id = vl.classroomId
              and c.teacherId = :teacherId
            """)
    Optional<Quiz> findOwnedByTeacher(@Param("quizId") Long quizId, @Param("teacherId") Long teacherId);
}
