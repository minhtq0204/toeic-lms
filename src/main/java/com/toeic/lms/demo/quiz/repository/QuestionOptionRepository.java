package com.toeic.lms.demo.quiz.repository;

import com.toeic.lms.demo.quiz.entity.QuestionOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface QuestionOptionRepository extends JpaRepository<QuestionOption, Long> {

    /** Lấy đáp án của nhiều câu trong MỘT câu query (tránh lỗi N+1: mỗi câu hỏi một query). */
    List<QuestionOption> findByQuestionIdInOrderByQuestionIdAscPositionAsc(Collection<Long> questionIds);

    List<QuestionOption> findByQuestionIdOrderByPositionAsc(Long questionId);

    /** Xóa ngay bằng một câu DELETE (không đợi Hibernate flush), dùng khi thay toàn bộ đáp án. */
    @Modifying
    @Query("delete from QuestionOption o where o.questionId = :questionId")
    void deleteAllOfQuestion(@Param("questionId") Long questionId);
}
