package com.toeic.lms.demo.classroom;

import com.toeic.lms.demo.support.ApiTestBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Ngày 3: giáo viên A tạo lớp. Giáo viên B gọi GET, PUT, DELETE lớp đó đều nhận 404,
 * còn A thao tác bình thường.
 */
class ClassroomOwnershipTest extends ApiTestBase {

    private String teacherA;
    private String teacherB;
    private long classIdOfA;

    @BeforeEach
    void setUp() throws Exception {
        teacherA = registerAndLogin();
        teacherB = registerAndLogin();
        classIdOfA = createClass(teacherA, "Lớp của A");
    }

    @Test
    void ownerCanGetUpdateAndDelete() throws Exception {
        // A xem được lớp của mình
        mvc.perform(get("/api/classes/{id}", classIdOfA).header("Authorization", bearer(teacherA)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Lớp của A"));

        // A đổi tên được, joinCode giữ nguyên
        mvc.perform(put("/api/classes/{id}", classIdOfA).header("Authorization", bearer(teacherA))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of("name", "Tên mới"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Tên mới"));

        // A xóa được, sau đó xem lại thì 404
        mvc.perform(delete("/api/classes/{id}", classIdOfA).header("Authorization", bearer(teacherA)))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/classes/{id}", classIdOfA).header("Authorization", bearer(teacherA)))
                .andExpect(status().isNotFound());
    }

    @Test
    void otherTeacherGets404OnGet() throws Exception {
        mvc.perform(get("/api/classes/{id}", classIdOfA).header("Authorization", bearer(teacherB)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void otherTeacherGets404OnUpdate() throws Exception {
        mvc.perform(put("/api/classes/{id}", classIdOfA).header("Authorization", bearer(teacherB))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(Map.of("name", "B muốn đổi tên"))))
                .andExpect(status().isNotFound());

        // Tên lớp của A không bị đổi
        mvc.perform(get("/api/classes/{id}", classIdOfA).header("Authorization", bearer(teacherA)))
                .andExpect(jsonPath("$.name").value("Lớp của A"));
    }

    @Test
    void otherTeacherGets404OnDelete() throws Exception {
        mvc.perform(delete("/api/classes/{id}", classIdOfA).header("Authorization", bearer(teacherB)))
                .andExpect(status().isNotFound());

        // Lớp của A vẫn còn
        mvc.perform(get("/api/classes/{id}", classIdOfA).header("Authorization", bearer(teacherA)))
                .andExpect(status().isOk());
    }

    @Test
    void classThatDoesNotExistGives404() throws Exception {
        mvc.perform(get("/api/classes/{id}", 999_999).header("Authorization", bearer(teacherA)))
                .andExpect(status().isNotFound());
    }
}
