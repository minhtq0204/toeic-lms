package com.toeic.lms.demo.quiz.repository;

import com.toeic.lms.demo.quiz.entity.Question;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface QuestionRepository extends JpaRepository<Question, Long> {

    Page<Question> findByQuizId(Long quizId, Pageable pageable);

    List<Question> findByQuizIdOrderByPositionAsc(Long quizId);

    Optional<Question> findByIdAndQuizId(Long id, Long quizId);

    /*
     * Hai câu UPDATE dưới đây dùng để đánh lại số thứ tự sau khi xóa một câu.
     *
     * Vì sao không chỉ chạy "position = position - 1"? Bảng question có ràng buộc
     * unique (quiz_id, position) và MySQL kiểm tra ràng buộc này sau TỪNG dòng.
     * Ví dụ còn các câu 3, 4: nếu đổi câu 4 thành 3 trước khi câu 3 thành 2 thì bị trùng.
     *
     * Cách làm 2 bước, không bao giờ trùng:
     *   Bước 1: các câu phía sau chuyển sang số âm: 3 -> -2, 4 -> -3 (số âm không đụng số dương nào)
     *   Bước 2: đổi dấu lại: -2 -> 2, -3 -> 3
     */
    @Modifying
    @Query("update Question q set q.position = -(q.position - 1) where q.quizId = :quizId and q.position > :deletedPosition")
    void moveFollowingQuestionsToNegative(@Param("quizId") Long quizId, @Param("deletedPosition") int deletedPosition);

    @Modifying
    @Query("update Question q set q.position = -q.position where q.quizId = :quizId and q.position < 0")
    void flipNegativePositions(@Param("quizId") Long quizId);
}
