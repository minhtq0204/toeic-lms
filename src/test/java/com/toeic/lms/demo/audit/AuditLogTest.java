package com.toeic.lms.demo.audit;

import com.toeic.lms.demo.audit.entity.AuditAction;
import com.toeic.lms.demo.audit.repository.AuditLogRepository;
import com.toeic.lms.demo.audit.service.AuditService;
import com.toeic.lms.demo.common.security.AuthPrincipal;
import com.toeic.lms.demo.support.ApiTestBase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.support.TransactionTemplate;
import tools.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Ngày 12: nhật ký thao tác. */
class AuditLogTest extends ApiTestBase {

    @Autowired
    AuditService auditService;

    @Autowired
    AuditLogRepository auditLogRepository;

    @Autowired
    TransactionTemplate transactionTemplate;

    private JsonNode auditLogs(String teacherToken, String query) throws Exception {
        String res = mvc.perform(get("/api/audit-logs" + query).header("Authorization", bearer(teacherToken)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(res).get("content");
    }

    @Test
    void updatingQuestionCreatesExactlyOneLogWithBeforeAndAfter() throws Exception {
        String teacher = registerAndLogin();
        long listId = uploadSampleVocab(teacher, createClass(teacher, "Lớp"));
        JsonNode question = createQuiz(teacher, listId, 4).get("questions").get("content").get(0);
        long questionId = question.get("id").asLong();
        long realQuizId = auditLogs(teacher, "?entityType=QUIZ").get(0).get("entityId").asLong();

        mvc.perform(put("/api/quizzes/{id}/questions/{qid}", realQuizId, questionId).header("Authorization", bearer(teacher))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of("prompt", "Đề mới", "options", List.of("a", "b", "c", "d"), "correctIndex", 3))))
                .andExpect(status().isOk());

        JsonNode logs = auditLogs(teacher, "?entityType=QUESTION&entityId=" + questionId);
        assertThat(logs).hasSize(1);
        JsonNode log = logs.get(0);
        assertThat(log.get("action").asString()).isEqualTo("QUESTION_UPDATED");
        assertThat(log.get("actorType").asString()).isEqualTo("TEACHER");
        assertThat(log.get("before").asString()).isNotEqualTo(log.get("after").asString());
        assertThat(log.get("after").asString()).contains("Đề mới").contains("\"correctIndex\":3");
    }

    @Test
    void teacherBCannotSeeLogsOfTeacherA() throws Exception {
        String teacherA = registerAndLogin();
        long classId = createClass(teacherA, "Lớp sẽ xóa");
        mvc.perform(delete("/api/classes/{id}", classId).header("Authorization", bearer(teacherA)))
                .andExpect(status().isNoContent());

        assertThat(auditLogs(teacherA, "")).extracting(n -> n.get("action").asString()).contains("CLASS_DELETED");
        assertThat(auditLogs(registerAndLogin(), "")).isEmpty();
    }

    @Test
    void failedOperationLeavesNoAuditRow() {
        long before = auditLogRepository.count();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(AuthPrincipal.teacher(1L), null, List.of()));
        try {
            // Giả lập: ghi nhật ký xong thì thao tác chính bị lỗi => transaction rollback
            assertThatThrownBy(() -> transactionTemplate.executeWithoutResult(status -> {
                auditService.record(AuditAction.CLASS_DELETED, "CLASS", 1L, 1L, Map.of("name", "x"), null);
                throw new IllegalStateException("thao tác chính bị lỗi");
            })).isInstanceOf(IllegalStateException.class);
        } finally {
            SecurityContextHolder.clearContext();
        }

        assertThat(auditLogRepository.count()).isEqualTo(before);
    }

    @Test
    void recordOutsideTransactionIsRejected() {
        // Propagation.MANDATORY: gọi record() mà không có transaction là lỗi lập trình, báo ngay
        assertThatThrownBy(() -> auditService.record(AuditAction.CLASS_DELETED, "CLASS", 1L, 1L, null, null))
                .isInstanceOf(org.springframework.transaction.IllegalTransactionStateException.class);
    }

    @Test
    void fullFlowLogsAllSixActionsWithoutSecrets() throws Exception {
        String teacher = registerAndLogin();
        long classId = createClass(teacher, "Lớp");
        long listId = uploadSampleVocab(teacher, classId);
        JsonNode quiz = createQuiz(teacher, listId, 4);
        long quizId = quiz.get("id").asLong();
        JsonNode questions = quiz.get("questions").get("content");

        // QUESTION_UPDATED, QUESTION_DELETED
        long q1 = questions.get(0).get("id").asLong();
        mvc.perform(put("/api/quizzes/{id}/questions/{qid}", quizId, q1).header("Authorization", bearer(teacher))
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("prompt", "P", "options", List.of("a", "b", "c", "d"), "correctIndex", 0))));
        mvc.perform(delete("/api/quizzes/{id}/questions/{qid}", quizId, questions.get(3).get("id").asLong())
                .header("Authorization", bearer(teacher)));

        // QUIZ_ASSIGNED, ATTEMPT_SUBMITTED (học sinh thao tác)
        assignQuiz(teacher, quizId, classId);
        String student = joinAsStudent(joinCodeOf(teacher, classId), "An");
        String started = mvc.perform(post("/api/quizzes/{id}/attempts", quizId).header("Authorization", bearer(student)))
                .andReturn().getResponse().getContentAsString();
        long attemptId = json.readTree(started).get("attemptId").asLong();
        mvc.perform(post("/api/attempts/{id}/submit", attemptId).header("Authorization", bearer(student))
                        .contentType(MediaType.APPLICATION_JSON).content(toJson(Map.of("answers", List.of()))))
                .andExpect(status().isOk());

        // CLASS_DELETED (xóa lớp khác để giữ dữ liệu trên)
        long otherClass = createClass(teacher, "Lớp phụ");
        mvc.perform(delete("/api/classes/{id}", otherClass).header("Authorization", bearer(teacher)));

        String raw = mvc.perform(get("/api/audit-logs?size=50").header("Authorization", bearer(teacher)))
                .andReturn().getResponse().getContentAsString();
        List<String> actions = new ArrayList<>();
        json.readTree(raw).get("content").forEach(n -> actions.add(n.get("action").asString()));

        assertThat(actions).contains("CLASS_DELETED", "QUIZ_CREATED", "QUESTION_UPDATED",
                "QUESTION_DELETED", "QUIZ_ASSIGNED", "ATTEMPT_SUBMITTED");
        assertThat(actions.getFirst()).isEqualTo("CLASS_DELETED"); // mới nhất trước
        assertThat(raw).doesNotContainIgnoringCase("password").doesNotContain("eyJ"); // không lộ mật khẩu, token
    }
}
