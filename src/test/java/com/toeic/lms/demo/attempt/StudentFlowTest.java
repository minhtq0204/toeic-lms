package com.toeic.lms.demo.attempt;

import com.toeic.lms.demo.quiz.entity.QuizAssignment;
import com.toeic.lms.demo.quiz.repository.QuizAssignmentRepository;
import com.toeic.lms.demo.support.ApiTestBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Ngày 10: học sinh vào lớp bằng mã, giáo viên giao quiz, học sinh thấy bài và bắt đầu làm. */
class StudentFlowTest extends ApiTestBase {

    @Autowired
    QuizAssignmentRepository assignmentRepository;

    private String teacher;
    private long classId;
    private String joinCode;
    private long quizId;

    @BeforeEach
    void setUp() throws Exception {
        teacher = registerAndLogin();
        classId = createClass(teacher, "Lớp A");
        joinCode = joinCodeOf(teacher, classId);
        long listId = uploadSampleVocab(teacher, classId);
        quizId = createQuiz(teacher, listId, 5).get("id").asLong();
    }

    @Test
    void studentJoinReturnsStudentToken() throws Exception {
        mvc.perform(post("/api/auth/student-join").contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of("joinCode", joinCode.toLowerCase(), "displayName", "An"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.expiresIn").value(4 * 3600))
                .andExpect(jsonPath("$.classId").value(classId));
    }

    @Test
    void wrongJoinCodeGives404AndDuplicateNameGives409() throws Exception {
        mvc.perform(post("/api/auth/student-join").contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of("joinCode", "ZZZZZZ", "displayName", "An"))))
                .andExpect(status().isNotFound());

        joinAsStudent(joinCode, "An");
        mvc.perform(post("/api/auth/student-join").contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of("joinCode", joinCode, "displayName", "an"))))
                .andExpect(status().isConflict());
    }

    @Test
    void assignTwiceToSameClassGives409() throws Exception {
        assignQuiz(teacher, quizId, classId);

        mvc.perform(post("/api/quizzes/{id}/assign", quizId).header("Authorization", bearer(teacher))
                        .contentType(MediaType.APPLICATION_JSON).content(toJson(Map.of("classroomId", classId))))
                .andExpect(status().isConflict());
    }

    @Test
    void cannotAssignToClassOfAnotherTeacher() throws Exception {
        String otherTeacher = registerAndLogin();
        long otherClass = createClass(otherTeacher, "Lớp B");

        mvc.perform(post("/api/quizzes/{id}/assign", quizId).header("Authorization", bearer(teacher))
                        .contentType(MediaType.APPLICATION_JSON).content(toJson(Map.of("classroomId", otherClass))))
                .andExpect(status().isNotFound());
    }

    @Test
    void studentSeesAssignmentAndStartsWithoutCorrectIndex() throws Exception {
        assignQuiz(teacher, quizId, classId);
        String student = joinAsStudent(joinCode, "An");

        mvc.perform(get("/api/me/assignments").header("Authorization", bearer(student)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].quizId").value(quizId));

        String body = mvc.perform(post("/api/quizzes/{id}/attempts", quizId).header("Authorization", bearer(student)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.questions", hasSize(5)))
                .andReturn().getResponse().getContentAsString();

        // Quan trọng nhất: JSON trả về cho học sinh không chứa đáp án đúng
        assertThat(body).doesNotContain("correctIndex");
    }

    @Test
    void startingTwiceGives409() throws Exception {
        assignQuiz(teacher, quizId, classId);
        String student = joinAsStudent(joinCode, "An");

        mvc.perform(post("/api/quizzes/{id}/attempts", quizId).header("Authorization", bearer(student)))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/quizzes/{id}/attempts", quizId).header("Authorization", bearer(student)))
                .andExpect(status().isConflict());
    }

    @Test
    void studentOfOtherClassCannotStartQuizNotAssignedToThem() throws Exception {
        assignQuiz(teacher, quizId, classId);
        long otherClass = createClass(teacher, "Lớp khác");
        String outsider = joinAsStudent(joinCodeOf(teacher, otherClass), "Bình");

        mvc.perform(post("/api/quizzes/{id}/attempts", quizId).header("Authorization", bearer(outsider)))
                .andExpect(status().isNotFound());
    }

    @Test
    void overdueAssignmentGives422() throws Exception {
        // Tạo bài giao đã quá hạn trực tiếp trong DB (API không cho đặt hạn trong quá khứ)
        Instant now = Instant.now();
        assignmentRepository.save(new QuizAssignment(quizId, classId,
                now.minus(2, ChronoUnit.DAYS), now.minus(1, ChronoUnit.DAYS)));
        String student = joinAsStudent(joinCode, "An");

        mvc.perform(post("/api/quizzes/{id}/attempts", quizId).header("Authorization", bearer(student)))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("DUE_DATE_PASSED"));
    }
}
