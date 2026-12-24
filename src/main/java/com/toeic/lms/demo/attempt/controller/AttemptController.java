package com.toeic.lms.demo.attempt.controller;

import com.toeic.lms.demo.attempt.dto.AttemptInProgressView;
import com.toeic.lms.demo.attempt.dto.AttemptResultView;
import com.toeic.lms.demo.attempt.dto.AttemptView;
import com.toeic.lms.demo.attempt.dto.SubmitAttemptRequest;
import com.toeic.lms.demo.attempt.service.AttemptService;
import com.toeic.lms.demo.common.security.CurrentUser;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@Tag(name = "Attempts")
@RequiredArgsConstructor
public class AttemptController {

    private final AttemptService attemptService;
    private final CurrentUser currentUser;

    @PostMapping("/quizzes/{quizId}/attempts")
    @PreAuthorize("hasRole('STUDENT')")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Học sinh bắt đầu làm quiz đã được giao (câu hỏi không kèm đáp án)")
    public AttemptInProgressView start(@PathVariable Long quizId) {
        return attemptService.startAttempt(currentUser.student(), quizId);
    }

    @PostMapping("/attempts/{attemptId}/submit")
    @PreAuthorize("hasRole('STUDENT')")
    @Operation(summary = "Học sinh nộp bài, nhận điểm và đáp án đúng từng câu")
    public AttemptResultView submit(@PathVariable Long attemptId, @Valid @RequestBody SubmitAttemptRequest request) {
        return attemptService.submitAttempt(currentUser.student(), attemptId, request);
    }

    @GetMapping("/attempts/{attemptId}")
    @Operation(summary = "Xem bài làm (học sinh chủ bài hoặc giáo viên của lớp). Chưa nộp thì không có đáp án",
            responses = @ApiResponse(responseCode = "200", content = @Content(schema = @Schema(
                    oneOf = {AttemptInProgressView.class, AttemptResultView.class}))))
    public AttemptView get(@PathVariable Long attemptId) {
        return attemptService.getAttempt(currentUser.get(), attemptId);
    }
}
