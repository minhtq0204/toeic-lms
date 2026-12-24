package com.toeic.lms.demo.attempt;

import com.toeic.lms.demo.support.ApiTestBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import tools.jackson.databind.JsonNode;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Ngày 11: nộp bài, chấm điểm, xem kết quả. */
class AttemptSubmitTest extends ApiTestBase {

    private String teacher;
    private String student;
    private JsonNode quizForTeacher; // có correctIndex, dùng để biết đáp án đúng
    private long attemptId;
    private String joinCode;
    private long quizId;

    @BeforeEach
    void setUp() throws Exception {
        teacher = registerAndLogin();
        long classId = createClass(teacher, "Lớp A");
        joinCode = joinCodeOf(teacher, classId);
        long listId = uploadSampleVocab(teacher, classId);
        quizForTeacher = createQuiz(teacher, listId, 5);
        quizId = quizForTeacher.get("id").asLong();
        assignQuiz(teacher, quizId, classId);

        student = joinAsStudent(joinCode, "An");
        attemptId = startAttempt(student);
    }

    private long startAttempt(String studentToken) throws Exception {
        String res = mvc.perform(post("/api/quizzes/{id}/attempts", quizId).header("Authorization", bearer(studentToken)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(res).get("attemptId").asLong();
    }

    /** Trả lời đúng numberCorrect câu đầu, các câu còn lại chọn sai. */
    private List<Map<String, Object>> answers(int numberCorrect) {
        List<Map<String, Object>> answers = new ArrayList<>();
        JsonNode questions = quizForTeacher.get("questions").get("content");
        for (int i = 0; i < questions.size(); i++) {
            int correct = questions.get(i).get("correctIndex").asInt();
            int chosen = i < numberCorrect ? correct : (correct + 1) % 4;
            answers.add(Map.of("questionId", questions.get(i).get("id").asLong(), "chosenIndex", chosen));
        }
        return answers;
    }

    private org.springframework.test.web.servlet.ResultActions submit(String token, long id, Object answers) throws Exception {
        return mvc.perform(post("/api/attempts/{id}/submit", id).header("Authorization", bearer(token))
                .contentType(MediaType.APPLICATION_JSON).content(toJson(Map.of("answers", answers))));
    }

    @Test
    void scoreMatchesNumberOfCorrectAnswers() throws Exception {
        submit(student, attemptId, answers(3))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUBMITTED"))
                .andExpect(jsonPath("$.score").value(3))
                .andExpect(jsonPath("$.totalQuestions").value(5))
                .andExpect(jsonPath("$.questions[0].isCorrect").value(true))
                .andExpect(jsonPath("$.questions[4].isCorrect").value(false))
                .andExpect(jsonPath("$.questions[0].correctIndex").exists());
    }

    @Test
    void unansweredQuestionsCountAsWrong() throws Exception {
        submit(student, attemptId, answers(5).subList(0, 2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.score").value(2))
                .andExpect(jsonPath("$.questions[4].chosenIndex").doesNotExist());
    }

    @Test
    void submittingTwiceGives409() throws Exception {
        submit(student, attemptId, answers(5)).andExpect(status().isOk());
        submit(student, attemptId, answers(5)).andExpect(status().isConflict());
    }

    @Test
    void anotherStudentCannotSubmitYourAttempt() throws Exception {
        String otherStudent = joinAsStudent(joinCode, "Bình");
        submit(otherStudent, attemptId, answers(5)).andExpect(status().isNotFound());
    }

    @Test
    void questionOfAnotherQuizGives400() throws Exception {
        submit(student, attemptId, List.of(Map.of("questionId", 999_999, "chosenIndex", 0)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0].field").value("answers[0].questionId"));
    }

    @Test
    void chosenIndexOutOfRangeGives400() throws Exception {
        long questionId = quizForTeacher.get("questions").get("content").get(0).get("id").asLong();
        submit(student, attemptId, List.of(Map.of("questionId", questionId, "chosenIndex", 4)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAttemptHidesAnswersBeforeSubmitAndShowsThemAfter() throws Exception {
        String before = mvc.perform(get("/api/attempts/{id}", attemptId).header("Authorization", bearer(student)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        org.assertj.core.api.Assertions.assertThat(before).doesNotContain("correctIndex");

        submit(student, attemptId, answers(4)).andExpect(status().isOk());

        // Học sinh và giáo viên của lớp đều xem được kết quả
        mvc.perform(get("/api/attempts/{id}", attemptId).header("Authorization", bearer(student)))
                .andExpect(jsonPath("$.score").value(4))
                .andExpect(jsonPath("$.questions[0].correctIndex").exists());
        mvc.perform(get("/api/attempts/{id}", attemptId).header("Authorization", bearer(teacher)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.score").value(4));

        // Giáo viên khác thì không
        mvc.perform(get("/api/attempts/{id}", attemptId).header("Authorization", bearer(registerAndLogin())))
                .andExpect(status().isNotFound());
    }
}
