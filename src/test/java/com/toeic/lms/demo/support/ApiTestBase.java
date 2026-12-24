package com.toeic.lms.demo.support;

import tools.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Map;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Khởi động app với H2 (chế độ MySQL) và Flyway, dùng MockMvc gọi API thật. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public abstract class ApiTestBase {

    @Autowired
    protected MockMvc mvc;

    @Autowired
    protected ObjectMapper json;

    protected String toJson(Object o) throws Exception {
        return json.writeValueAsString(o);
    }

    /** Đăng ký một giáo viên mới với email ngẫu nhiên và trả về access token. */
    protected String registerAndLogin() throws Exception {
        String email = "t-" + UUID.randomUUID() + "@example.com";
        var body = Map.of("email", email, "password", "password123", "fullName", "Teacher Test");
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(toJson(body)))
                .andExpect(status().isCreated());
        String res = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(toJson(body)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(res).get("accessToken").asString();
    }

    /** Tạo một lớp bằng token giáo viên và trả về id lớp. */
    protected long createClass(String teacherToken, String name) throws Exception {
        String res = mvc.perform(post("/api/classes").header("Authorization", bearer(teacherToken))
                        .contentType(MediaType.APPLICATION_JSON).content(toJson(Map.of("name", name))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(res).get("id").asLong();
    }

    /** Upload docs/sample-vocab.csv (20 từ) vào lớp và trả về id danh sách từ vựng. */
    protected long uploadSampleVocab(String teacherToken, long classId) throws Exception {
        byte[] sample = java.nio.file.Files.readAllBytes(java.nio.file.Path.of("docs/sample-vocab.csv"));
        String res = mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .multipart("/api/classes/{id}/vocab-lists", classId)
                        .file(new org.springframework.mock.web.MockMultipartFile("file", "sample-vocab.csv", "text/csv", sample))
                        .param("name", "Sample")
                        .header("Authorization", bearer(teacherToken)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(res).get("id").asLong();
    }

    /** Mã tham gia của một lớp. */
    protected String joinCodeOf(String teacherToken, long classId) throws Exception {
        String res = mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .get("/api/classes/{id}", classId).header("Authorization", bearer(teacherToken)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(res).get("joinCode").asString();
    }

    /** Sinh quiz dạng từ sang nghĩa và trả về JSON quiz (kèm câu hỏi, có correctIndex). */
    protected tools.jackson.databind.JsonNode createQuiz(String teacherToken, long listId, int questionCount) throws Exception {
        String res = mvc.perform(post("/api/vocab-lists/{id}/quizzes", listId)
                        .header("Authorization", bearer(teacherToken))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of("title", "Quiz test", "questionCount", questionCount,
                                "types", java.util.List.of("WORD_TO_MEANING")))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(res);
    }

    /** Giao quiz cho lớp, không có hạn nộp. */
    protected void assignQuiz(String teacherToken, long quizId, long classId) throws Exception {
        mvc.perform(post("/api/quizzes/{id}/assign", quizId).header("Authorization", bearer(teacherToken))
                        .contentType(MediaType.APPLICATION_JSON).content(toJson(Map.of("classroomId", classId))))
                .andExpect(status().isCreated());
    }

    /** Học sinh vào lớp và trả về token học sinh. */
    protected String joinAsStudent(String joinCode, String displayName) throws Exception {
        String res = mvc.perform(post("/api/auth/student-join").contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of("joinCode", joinCode, "displayName", displayName))))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(res).get("accessToken").asString();
    }

    protected static String bearer(String token) {
        return "Bearer " + token;
    }
}
