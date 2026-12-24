package com.toeic.lms.demo.vocab.service;

import com.toeic.lms.demo.classroom.entity.Classroom;
import com.toeic.lms.demo.classroom.service.ClassroomService;
import com.toeic.lms.demo.common.dto.PageResponse;
import com.toeic.lms.demo.common.error.BusinessRuleException;
import com.toeic.lms.demo.common.error.ErrorResponse.FieldErrorDetail;
import com.toeic.lms.demo.common.error.NotFoundException;
import com.toeic.lms.demo.common.error.ValidationException;
import com.toeic.lms.demo.vocab.csv.CsvError;
import com.toeic.lms.demo.vocab.csv.CsvParseResult;
import com.toeic.lms.demo.vocab.csv.CsvVocabParser;
import com.toeic.lms.demo.vocab.csv.VocabCsvRow;
import com.toeic.lms.demo.vocab.dto.ImportVocabResponse;
import com.toeic.lms.demo.vocab.dto.VocabItemResponse;
import com.toeic.lms.demo.vocab.entity.VocabItem;
import com.toeic.lms.demo.vocab.entity.VocabList;
import com.toeic.lms.demo.vocab.repository.VocabItemRepository;
import com.toeic.lms.demo.vocab.repository.VocabListRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Nghiệp vụ danh sách từ vựng: import từ file CSV và xem các từ trong danh sách.
 */
@Service
@RequiredArgsConstructor
public class VocabListService {

    /** Một file được tối đa 1.000 dòng dữ liệu. */
    static final int MAX_ROWS_PER_FILE = 1_000;
    static final int MAX_TITLE_LENGTH = 150;
    static final int MAX_PAGE_SIZE = 100;

    private final ClassroomService classroomService;
    private final CsvVocabParser csvVocabParser;
    private final VocabListRepository vocabListRepository;
    private final VocabItemRepository vocabItemRepository;

    // ------------------------------------------------------------------
    // Import CSV
    // ------------------------------------------------------------------

    /**
     * Tạo danh sách từ vựng mới cho lớp từ file CSV.
     *
     * Quy tắc "tất cả hoặc không có gì": chỉ cần một dòng lỗi là không lưu dòng nào,
     * và trả về toàn bộ danh sách lỗi để giáo viên sửa file một lần.
     * Cả danh sách và các từ được lưu trong cùng một transaction: lỗi giữa chừng thì rollback hết.
     */
    @Transactional
    public ImportVocabResponse importFromCsv(Long teacherId, Long classId, String title, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ValidationException("Dữ liệu không hợp lệ",
                    List.of(new FieldErrorDetail("file", "chưa chọn file hoặc file rỗng")));
        }
        try (InputStream input = file.getInputStream()) {
            return importFromCsv(teacherId, classId, title, input);
        } catch (IOException e) {
            throw new ValidationException("Không đọc được file CSV",
                    List.of(new FieldErrorDetail("file", "không đọc được file")));
        }
    }

    /**
     * Bản nhận InputStream: API upload dùng bản MultipartFile ở trên, còn dữ liệu demo (DemoDataSeeder)
     * gọi thẳng bản này với file CSV trong resources.
     */
    @Transactional
    public ImportVocabResponse importFromCsv(Long teacherId, Long classId, String title, InputStream csv) {
        // 1. Lớp phải thuộc giáo viên đang đăng nhập (không thì 404)
        Classroom classroom = classroomService.findOwnedClass(teacherId, classId);

        // 2. Kiểm tra tên danh sách
        String cleanTitle = validateTitle(title);

        // 3. Đọc và kiểm tra file CSV (chưa đụng tới DB)
        CsvParseResult result = parseCsv(csv);

        // 4. Quá nhiều dòng => 422. Có dòng lỗi => 400 kèm danh sách lỗi.
        if (result.dataRowCount() > MAX_ROWS_PER_FILE) {
            throw new BusinessRuleException("TOO_MANY_ROWS",
                    "File có " + result.dataRowCount() + " dòng, tối đa " + MAX_ROWS_PER_FILE + " dòng");
        }
        if (result.hasErrors()) {
            throw new ValidationException("File CSV có lỗi, chưa lưu dòng nào", toErrorDetails(result.errors()));
        }
        if (result.rows().isEmpty()) {
            throw new ValidationException("Dữ liệu không hợp lệ",
                    List.of(new FieldErrorDetail("file", "file không có dòng dữ liệu nào")));
        }

        // 5. Lưu danh sách trước để có id, rồi lưu các từ gắn với id đó
        VocabList vocabList = vocabListRepository.save(new VocabList(classroom.getId(), cleanTitle));

        List<VocabItem> items = new ArrayList<>();
        for (VocabCsvRow row : result.rows()) {
            items.add(new VocabItem(vocabList.getId(), row.word(), row.partOfSpeech(),
                    row.meaning(), row.example()));
        }
        vocabItemRepository.saveAll(items);

        return new ImportVocabResponse(vocabList.getId(), items.size());
    }

    // ------------------------------------------------------------------
    // Xem các từ trong danh sách
    // ------------------------------------------------------------------

    @Transactional(readOnly = true)
    public PageResponse<VocabItemResponse> listItems(Long teacherId, Long listId, int page, int size) {
        // 1. Danh sách phải thuộc lớp của giáo viên này (vocab_list -> classroom -> teacher)
        VocabList vocabList = vocabListRepository.findOwnedByTeacher(listId, teacherId)
                .orElseThrow(() -> new NotFoundException("Không tìm thấy danh sách từ vựng"));

        // 2. Lấy một trang, sắp theo id tăng dần (đúng thứ tự trong file CSV)
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), MAX_PAGE_SIZE),
                Sort.by(Sort.Direction.ASC, "id"));
        Page<VocabItem> items = vocabItemRepository.findByVocabListId(vocabList.getId(), pageable);

        return PageResponse.of(items, VocabItemResponse::from);
    }

    // ------------------------------------------------------------------
    // Hàm phụ
    // ------------------------------------------------------------------

    private String validateTitle(String title) {
        String clean = title == null ? "" : title.trim();
        if (clean.isEmpty() || clean.length() > MAX_TITLE_LENGTH) {
            throw new ValidationException("Dữ liệu không hợp lệ",
                    List.of(new FieldErrorDetail("name", "phải từ 1 đến " + MAX_TITLE_LENGTH + " ký tự")));
        }
        return clean;
    }

    private CsvParseResult parseCsv(InputStream input) {
        try {
            return csvVocabParser.parse(input);
        } catch (IOException | RuntimeException e) {
            // RuntimeException: Commons CSV ném lỗi khi file hỏng cấu trúc (ví dụ dấu nháy không đóng)
            throw new ValidationException("Không đọc được file CSV",
                    List.of(new FieldErrorDetail("file", "file không đúng định dạng CSV UTF-8")));
        }
    }

    private List<FieldErrorDetail> toErrorDetails(List<CsvError> errors) {
        List<FieldErrorDetail> details = new ArrayList<>();
        for (CsvError error : errors) {
            details.add(new FieldErrorDetail(error.line(), error.field(), error.message()));
        }
        return details;
    }
}
