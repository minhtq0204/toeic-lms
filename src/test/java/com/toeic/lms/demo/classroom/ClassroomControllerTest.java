package com.toeic.lms.demo.classroom;

import com.toeic.lms.demo.common.security.JwtService;
import com.toeic.lms.demo.support.ApiTestBase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class ClassroomControllerTest extends ApiTestBase {

    @Autowired
    JwtService jwtService;

    @Test
    void createClassReturnsJoinCode() throws Exception {
        String token = registerAndLogin();
        mvc.perform(post("/api/classes").header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON).content(toJson(Map.of("name", "TOEIC 650+"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("TOEIC 650+"))
                .andExpect(jsonPath("$.joinCode").value(org.hamcrest.Matchers.matchesPattern("[A-HJ-NP-Z2-9]{6}")));
    }

    @Test
    void blankOrTooLongNameReturns400() throws Exception {
        String token = registerAndLogin();
        mvc.perform(post("/api/classes").header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON).content(toJson(Map.of("name", "  "))))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details[0].field").value("name"));
        mvc.perform(post("/api/classes").header("Authorization", bearer(token))
                        .contentType(MediaType.APPLICATION_JSON).content(toJson(Map.of("name", "x".repeat(101)))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void listOnlyShowsOwnClassesWithPaging() throws Exception {
        String a = registerAndLogin();
        String b = registerAndLogin();
        for (int i = 1; i <= 3; i++) {
            mvc.perform(post("/api/classes").header("Authorization", bearer(a))
                    .contentType(MediaType.APPLICATION_JSON).content(toJson(Map.of("name", "A" + i))));
        }
        mvc.perform(post("/api/classes").header("Authorization", bearer(b))
                .contentType(MediaType.APPLICATION_JSON).content(toJson(Map.of("name", "B1"))));

        mvc.perform(get("/api/classes?page=0&size=2").header("Authorization", bearer(a)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.content[0].name").value("A3"));

        mvc.perform(get("/api/classes").header("Authorization", bearer(b)))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].name").value("B1"));
    }

    @Test
    void studentTokenGets403() throws Exception {
        String studentToken = jwtService.issueStudentToken(1L, 1L).token();
        mvc.perform(get("/api/classes").header("Authorization", bearer(studentToken)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }
}
