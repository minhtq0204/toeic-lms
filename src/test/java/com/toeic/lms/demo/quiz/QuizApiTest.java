package com.toeic.lms.demo.quiz;

import com.toeic.lms.demo.support.ApiTestBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import tools.jackson.databind.JsonNode;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Ngày 9: giáo viên sinh quiz, xem, sửa và xóa câu hỏi. */
class QuizApiTest extends ApiTestBase {

    private String teacherA;
    private long listId;

    @BeforeEach
    void setUp() throws Exception {
        teacherA = registerAndLogin();
        long classId = createClass(teacherA, "Lớp A");
        listId = uploadSampleVocab(teacherA, classId);
    }

    /** Sinh quiz 10 câu và trả về JSON của quiz. */
    private JsonNode createQuiz(int questionCount) throws Exception {
        String res = mvc.perform(post("/api/vocab-lists/{id}/quizzes", listId)
                        .header("Authorization", bearer(teacherA))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of("title", "Quiz 1", "questionCount", questionCount,
                                "types", List.of("WORD_TO_MEANING", "CLOZE")))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(res);
    }

    @Test
    void createQuizReturnsQuestionsWithCorrectIndex() throws Exception {
        JsonNode quiz = createQuiz(10);

        assertThat(quiz.get("status").asString()).isEqualTo("DRAFT");
        JsonNode questions = quiz.get("questions").get("content");
        assertThat(questions).hasSize(10);
        for (int i = 0; i < questions.size(); i++) {
            JsonNode q = questions.get(i);
            assertThat(q.get("position").asInt()).isEqualTo(i + 1);
            assertThat(q.get("options")).hasSize(4);
            assertThat(q.get("correctIndex").asInt()).isBetween(0, 3);
        }
    }

    @Test
    void getQuizIsPagedByPosition() throws Exception {
        long quizId = createQuiz(10).get("id").asLong();

        mvc.perform(get("/api/quizzes/{id}?page=1&size=4", quizId).header("Authorization", bearer(teacherA)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.questions.content", hasSize(4)))
                .andExpect(jsonPath("$.questions.content[0].position").value(5))
                .andExpect(jsonPath("$.questions.totalElements").value(10))
                .andExpect(jsonPath("$.questions.content[0].correctIndex").exists());
    }

    @Test
    void notEnoughWordsReturns422() throws Exception {
        long classId = createClass(teacherA, "Lớp nhỏ");
        String res = mvc.perform(multipart("/api/classes/{id}/vocab-lists", classId)
                        .file(new org.springframework.mock.web.MockMultipartFile("file", "small.csv", "text/csv",
                                "word,partOfSpeech,meaning\na,noun,một\nb,noun,hai\nc,noun,ba\n".getBytes()))
                        .param("name", "3 từ").header("Authorization", bearer(teacherA)))
                .andReturn().getResponse().getContentAsString();
        long smallListId = json.readTree(res).get("id").asLong();

        mvc.perform(post("/api/vocab-lists/{id}/quizzes", smallListId).header("Authorization", bearer(teacherA))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of("title", "Q", "questionCount", 3, "types", List.of("WORD_TO_MEANING")))))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("NOT_ENOUGH_ITEMS"));
    }

    @Test
    void updateQuestionChangesPromptOptionsAndCorrectIndex() throws Exception {
        JsonNode quiz = createQuiz(5);
        long quizId = quiz.get("id").asLong();
        JsonNode first = quiz.get("questions").get("content").get(0);
        long questionId = first.get("id").asLong();

        // Đảo ngược thứ tự 4 đáp án cũ (kiểm tra không vướng unique khi đổi chỗ đáp án)
        List<String> reversed = new java.util.ArrayList<>();
        first.get("options").forEach(o -> reversed.addFirst(o.asString()));

        mvc.perform(put("/api/quizzes/{id}/questions/{qid}", quizId, questionId).header("Authorization", bearer(teacherA))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of("prompt", "Đề mới", "options", reversed, "correctIndex", 2))))
                .andExpect(status().isOk());

        mvc.perform(get("/api/quizzes/{id}", quizId).header("Authorization", bearer(teacherA)))
                .andExpect(jsonPath("$.questions.content[0].prompt").value("Đề mới"))
                .andExpect(jsonPath("$.questions.content[0].options[0]").value(reversed.get(0)))
                .andExpect(jsonPath("$.questions.content[0].correctIndex").value(2));
    }

    @Test
    void updateWithThreeOptionsOrDuplicatesReturns400() throws Exception {
        JsonNode quiz = createQuiz(5);
        long quizId = quiz.get("id").asLong();
        long questionId = quiz.get("questions").get("content").get(0).get("id").asLong();
        String url = "/api/quizzes/" + quizId + "/questions/" + questionId;

        mvc.perform(put(url).header("Authorization", bearer(teacherA)).contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of("prompt", "P", "options", List.of("a", "b", "c"), "correctIndex", 0))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0].field").value("options"));

        mvc.perform(put(url).header("Authorization", bearer(teacherA)).contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of("prompt", "P", "options", List.of("a", "b", "c", "A"), "correctIndex", 0))))
                .andExpect(status().isBadRequest());

        mvc.perform(put(url).header("Authorization", bearer(teacherA)).contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of("prompt", "P", "options", List.of("a", "b", "c", "d"), "correctIndex", 4))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteQuestionKeepsPositionsContinuous() throws Exception {
        JsonNode quiz = createQuiz(5);
        long quizId = quiz.get("id").asLong();
        long secondQuestionId = quiz.get("questions").get("content").get(1).get("id").asLong();

        mvc.perform(delete("/api/quizzes/{id}/questions/{qid}", quizId, secondQuestionId)
                        .header("Authorization", bearer(teacherA)))
                .andExpect(status().isNoContent());

        String res = mvc.perform(get("/api/quizzes/{id}", quizId).header("Authorization", bearer(teacherA)))
                .andReturn().getResponse().getContentAsString();
        JsonNode questions = json.readTree(res).get("questions").get("content");
        assertThat(questions).hasSize(4);
        for (int i = 0; i < questions.size(); i++) {
            assertThat(questions.get(i).get("position").asInt()).isEqualTo(i + 1);
            assertThat(questions.get(i).get("id").asLong()).isNotEqualTo(secondQuestionId);
        }
    }

    @Test
    void otherTeacherGets404Everywhere() throws Exception {
        JsonNode quiz = createQuiz(5);
        long quizId = quiz.get("id").asLong();
        long questionId = quiz.get("questions").get("content").get(0).get("id").asLong();
        String teacherB = registerAndLogin();

        mvc.perform(post("/api/vocab-lists/{id}/quizzes", listId).header("Authorization", bearer(teacherB))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of("title", "Q", "questionCount", 3, "types", List.of("WORD_TO_MEANING")))))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/quizzes/{id}", quizId).header("Authorization", bearer(teacherB)))
                .andExpect(status().isNotFound());
        mvc.perform(put("/api/quizzes/{id}/questions/{qid}", quizId, questionId).header("Authorization", bearer(teacherB))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of("prompt", "P", "options", List.of("a", "b", "c", "d"), "correctIndex", 0))))
                .andExpect(status().isNotFound());
        mvc.perform(delete("/api/quizzes/{id}/questions/{qid}", quizId, questionId).header("Authorization", bearer(teacherB)))
                .andExpect(status().isNotFound());
    }
}
