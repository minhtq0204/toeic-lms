package com.toeic.lms.demo.vocab.controller;

import com.toeic.lms.demo.common.dto.PageResponse;
import com.toeic.lms.demo.common.security.CurrentUser;
import com.toeic.lms.demo.vocab.dto.ImportVocabResponse;
import com.toeic.lms.demo.vocab.dto.VocabItemResponse;
import com.toeic.lms.demo.vocab.service.VocabListService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/** API danh sách từ vựng. Chỉ giáo viên được gọi. */
@RestController
@RequestMapping("/api")
@PreAuthorize("hasRole('TEACHER')")
@Tag(name = "Vocabulary")
@RequiredArgsConstructor
public class VocabListController {

    private final VocabListService vocabListService;
    private final CurrentUser currentUser;

    @PostMapping(value = "/classes/{classId}/vocab-lists", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Tạo danh sách từ vựng từ file CSV (word,partOfSpeech,meaning,example)")
    public ImportVocabResponse importCsv(@PathVariable Long classId,
                                         @RequestParam("name") String name,
                                         @RequestParam("file") MultipartFile file) {
        return vocabListService.importFromCsv(currentUser.teacherId(), classId, name, file);
    }

    @GetMapping("/vocab-lists/{listId}/items")
    @Operation(summary = "Xem các từ trong danh sách, có phân trang (size tối đa 100)")
    public PageResponse<VocabItemResponse> listItems(@PathVariable Long listId,
                                                     @RequestParam(defaultValue = "0") int page,
                                                     @RequestParam(defaultValue = "20") int size) {
        return vocabListService.listItems(currentUser.teacherId(), listId, page, size);
    }
}
