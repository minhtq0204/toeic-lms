package com.toeic.lms.demo.quiz.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.toeic.lms.demo.common.dto.PageResponse;
import com.toeic.lms.demo.quiz.entity.QuizStatus;

import java.time.Instant;

/**
 * Quiz nhìn từ phía giáo viên, kèm một trang câu hỏi.
 *
 * @param skippedWords chỉ có khi vừa tạo quiz: số từ không sinh được câu (ví dụ thiếu câu ví dụ)
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record QuizTeacherView(Long id, Long vocabListId, String title, QuizStatus status, Instant createdAt,
                              Integer skippedWords, PageResponse<QuestionTeacherView> questions) {
}
