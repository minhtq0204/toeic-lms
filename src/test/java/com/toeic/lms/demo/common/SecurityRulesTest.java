package com.toeic.lms.demo.common;

import com.toeic.lms.demo.common.security.JwtService;
import com.toeic.lms.demo.support.ApiTestBase;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Ngày 5: kiểm tra phân quyền trên mọi endpoint của giáo viên.
 * Thêm endpoint mới thì thêm một dòng vào danh sách dưới đây.
 */
class SecurityRulesTest extends ApiTestBase {

    @Autowired
    JwtService jwtService;

    @ParameterizedTest(name = "{0} {1} không có token => 401")
    @CsvSource({
            "POST,   /api/classes",
            "GET,    /api/classes",
            "GET,    /api/classes/1",
            "PUT,    /api/classes/1",
            "DELETE, /api/classes/1",
            "POST,   /api/classes/1/vocab-lists",
            "GET,    /api/vocab-lists/1/items",
            "POST,   /api/vocab-lists/1/quizzes",
            "GET,    /api/quizzes/1",
            "PUT,    /api/quizzes/1/questions/1",
            "DELETE, /api/quizzes/1/questions/1",
            "POST,   /api/quizzes/1/assign",
            "GET,    /api/me/assignments",
            "POST,   /api/quizzes/1/attempts",
            "POST,   /api/attempts/1/submit",
            "GET,    /api/attempts/1",
            "GET,    /api/audit-logs",
    })
    void withoutTokenReturns401(String method, String url) throws Exception {
        mvc.perform(request(HttpMethod.valueOf(method), url).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @ParameterizedTest(name = "{0} {1} bằng token học sinh => 403")
    @CsvSource({
            "POST,   /api/classes",
            "GET,    /api/classes",
            "GET,    /api/classes/1",
            "PUT,    /api/classes/1",
            "DELETE, /api/classes/1",
            "GET,    /api/vocab-lists/1/items",
            "GET,    /api/quizzes/1",
            "DELETE, /api/quizzes/1/questions/1",
            "POST,   /api/quizzes/1/assign",
            "GET,    /api/audit-logs",
    })
    void studentTokenOnTeacherEndpointReturns403(String method, String url) throws Exception {
        String studentToken = jwtService.issueStudentToken(1L, 1L).token();

        // Body hợp lệ để chắc chắn bị chặn vì vai trò, không phải vì dữ liệu sai
        mvc.perform(request(HttpMethod.valueOf(method), url)
                        .header("Authorization", bearer(studentToken))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"x\",\"classroomId\":1}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @ParameterizedTest(name = "{0} {1} bằng token giáo viên => 403")
    @CsvSource({
            "GET,    /api/me/assignments",
            "POST,   /api/quizzes/1/attempts",
            "POST,   /api/attempts/1/submit",
    })
    void teacherTokenOnStudentEndpointReturns403(String method, String url) throws Exception {
        String teacherToken = jwtService.issueTeacherToken(1L).token();

        mvc.perform(request(HttpMethod.valueOf(method), url)
                        .header("Authorization", bearer(teacherToken))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"answers\":[]}"))
                .andExpect(status().isForbidden());
    }
}
