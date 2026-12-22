package com.toeic.lms.demo.quiz.controller;

import com.toeic.lms.demo.common.security.CurrentUser;
import com.toeic.lms.demo.quiz.dto.CreateQuizRequest;
import com.toeic.lms.demo.quiz.dto.QuestionTeacherView;
import com.toeic.lms.demo.quiz.dto.QuizTeacherView;
import com.toeic.lms.demo.quiz.dto.UpdateQuestionRequest;
import com.toeic.lms.demo.quiz.service.QuizService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/** API quản lý quiz cho giáo viên. */
@RestController
@RequestMapping("/api")
@PreAuthorize("hasRole('TEACHER')")
@Tag(name = "Quizzes")
@RequiredArgsConstructor
public class QuizController {

    private final QuizService quizService;
    private final CurrentUser currentUser;

    @PostMapping("/vocab-lists/{listId}/quizzes")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Sinh quiz từ danh sách từ vựng. types: WORD_TO_MEANING, CLOZE")
    public QuizTeacherView create(@PathVariable Long listId, @Valid @RequestBody CreateQuizRequest request) {
        return quizService.createQuiz(currentUser.teacherId(), listId, request);
    }

    @GetMapping("/quizzes/{quizId}")
    @Operation(summary = "Xem quiz và câu hỏi theo thứ tự, có đáp án đúng (correctIndex)")
    public QuizTeacherView get(@PathVariable Long quizId,
                               @RequestParam(defaultValue = "0") int page,
                               @RequestParam(defaultValue = "20") int size) {
        return quizService.getQuiz(currentUser.teacherId(), quizId, page, size);
    }

    @PutMapping("/quizzes/{quizId}/questions/{questionId}")
    @Operation(summary = "Sửa đề bài, 4 đáp án và đáp án đúng của một câu")
    public QuestionTeacherView updateQuestion(@PathVariable Long quizId, @PathVariable Long questionId,
                                              @Valid @RequestBody UpdateQuestionRequest request) {
        return quizService.updateQuestion(currentUser.teacherId(), quizId, questionId, request);
    }

    @DeleteMapping("/quizzes/{quizId}/questions/{questionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Xóa một câu, các câu sau được đánh lại số thứ tự")
    public void deleteQuestion(@PathVariable Long quizId, @PathVariable Long questionId) {
        quizService.deleteQuestion(currentUser.teacherId(), quizId, questionId);
    }
}
