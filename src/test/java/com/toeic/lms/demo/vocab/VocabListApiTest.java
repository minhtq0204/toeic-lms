package com.toeic.lms.demo.vocab;

import com.toeic.lms.demo.support.ApiTestBase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Ngày 4: upload sample-vocab.csv, lưu 20 từ, xem với size=10 được 2 trang. */
class VocabListApiTest extends ApiTestBase {

    private String teacher;
    private long classId;

    @BeforeEach
    void setUp() throws Exception {
        teacher = registerAndLogin();
        classId = createClass(teacher, "Lớp TOEIC");
    }

    private MockMultipartFile csvFile(String content) {
        return new MockMultipartFile("file", "vocab.csv", "text/csv", content.getBytes(StandardCharsets.UTF_8));
    }

    private long uploadSample() throws Exception {
        byte[] sample = Files.readAllBytes(Path.of("docs/sample-vocab.csv"));
        String res = mvc.perform(multipart("/api/classes/{id}/vocab-lists", classId)
                        .file(new MockMultipartFile("file", "sample-vocab.csv", "text/csv", sample))
                        .param("name", "Unit 1")
                        .header("Authorization", bearer(teacher)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.itemCount").value(20))
                .andReturn().getResponse().getContentAsString();
        return json.readTree(res).get("id").asLong();
    }

    @Test
    void uploadSampleThenReadTwoPages() throws Exception {
        long listId = uploadSample();

        mvc.perform(get("/api/vocab-lists/{id}/items?page=0&size=10", listId).header("Authorization", bearer(teacher)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(10)))
                .andExpect(jsonPath("$.totalElements").value(20))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.content[0].word").value("inflation"));

        mvc.perform(get("/api/vocab-lists/{id}/items?page=1&size=10", listId).header("Authorization", bearer(teacher)))
                .andExpect(jsonPath("$.content", hasSize(10)))
                .andExpect(jsonPath("$.content[9].word").value("regarding"));
    }

    @Test
    void fileWithErrorsReturns400WithLineNumbersAndSavesNothing() throws Exception {
        String badCsv = """
                word,partOfSpeech,meaning,example
                invoice,noun,hóa đơn,
                ,noun,thiếu từ,
                revenue,thing,doanh thu,
                """;

        mvc.perform(multipart("/api/classes/{id}/vocab-lists", classId)
                        .file(csvFile(badCsv)).param("name", "Lỗi")
                        .header("Authorization", bearer(teacher)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.details", hasSize(2)))
                .andExpect(jsonPath("$.details[0].line").value(3))
                .andExpect(jsonPath("$.details[0].field").value("word"))
                .andExpect(jsonPath("$.details[1].line").value(4))
                .andExpect(jsonPath("$.details[1].field").value("partOfSpeech"));
    }

    @Test
    void moreThan1000RowsReturns422() throws Exception {
        StringBuilder csv = new StringBuilder("word,partOfSpeech,meaning\n");
        for (int i = 1; i <= 1001; i++) {
            csv.append("w").append(i).append(",noun,n").append(i).append('\n');
        }
        mvc.perform(multipart("/api/classes/{id}/vocab-lists", classId)
                        .file(csvFile(csv.toString())).param("name", "Lớn")
                        .header("Authorization", bearer(teacher)))
                .andExpect(status().isUnprocessableContent())
                .andExpect(jsonPath("$.code").value("TOO_MANY_ROWS"));
    }

    @Test
    void otherTeacherCannotImportOrRead() throws Exception {
        long listId = uploadSample();
        String otherTeacher = registerAndLogin();

        mvc.perform(multipart("/api/classes/{id}/vocab-lists", classId)
                        .file(csvFile("word,partOfSpeech,meaning\ninvoice,noun,hóa đơn\n")).param("name", "X")
                        .header("Authorization", bearer(otherTeacher)))
                .andExpect(status().isNotFound());

        mvc.perform(get("/api/vocab-lists/{id}/items", listId).header("Authorization", bearer(otherTeacher)))
                .andExpect(status().isNotFound());
    }
}
