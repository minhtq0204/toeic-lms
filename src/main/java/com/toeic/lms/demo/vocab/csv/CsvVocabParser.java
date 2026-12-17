package com.toeic.lms.demo.vocab.csv;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Đọc file CSV từ vựng và kiểm tra từng dòng.
 *
 * Class này KHÔNG đụng tới database: đầu vào là InputStream, đầu ra là {@link CsvParseResult}.
 * Nhờ vậy test được rất nhanh, không cần Spring hay DB.
 *
 * Định dạng file:
 * <pre>
 * word,partOfSpeech,meaning,example
 * inflation,noun,lạm phát,"Inflation rose by 3%, the highest in years."
 * </pre>
 * - Tiêu đề không phân biệt hoa thường. Cột example không bắt buộc.
 * - Giá trị có dấu phẩy phải đặt trong dấu nháy kép.
 * - Dòng trống bị bỏ qua. File có BOM (Excel hay thêm) vẫn đọc được.
 */
@Component
public class CsvVocabParser {

    // Tên cột (viết thường để so sánh không phân biệt hoa thường)
    static final String COL_WORD = "word";
    static final String COL_PART_OF_SPEECH = "partofspeech";
    static final String COL_MEANING = "meaning";
    static final String COL_EXAMPLE = "example";

    // Giới hạn độ dài, khớp với độ dài cột trong bảng vocab_item
    static final int MAX_WORD_LENGTH = 100;
    static final int MAX_MEANING_LENGTH = 255;
    static final int MAX_EXAMPLE_LENGTH = 500;

    static final Set<String> ALLOWED_PARTS_OF_SPEECH =
            Set.of("noun", "verb", "adj", "adv", "prep", "conj", "other");

    private static final char BOM = '\uFEFF';

    public CsvParseResult parse(InputStream input) throws IOException {
        // Bước 1: đọc toàn bộ file thành chuỗi UTF-8 và bỏ BOM nếu có.
        // File tối đa 1 MB nên đọc hết vào bộ nhớ là ổn.
        String content = new String(input.readAllBytes(), StandardCharsets.UTF_8);
        if (!content.isEmpty() && content.charAt(0) == BOM) {
            content = content.substring(1);
        }

        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader()                 // dòng đầu là tiêu đề
                .setSkipHeaderRecord(true)   // không trả dòng tiêu đề như một dòng dữ liệu
                .setIgnoreEmptyLines(true)   // bỏ dòng trống
                .setIgnoreHeaderCase(true)   // "Word" hay "word" đều được
                .setTrim(true)               // bỏ khoảng trắng đầu cuối mỗi ô
                .get();

        try (CSVParser parser = format.parse(new StringReader(content))) {
            // Bước 2: kiểm tra tiêu đề. Thiếu cột bắt buộc thì dừng luôn, báo lỗi ở dòng 1.
            List<CsvError> headerErrors = checkHeader(parser.getHeaderNames());
            if (!headerErrors.isEmpty()) {
                return new CsvParseResult(List.of(), headerErrors, 0);
            }

            // Bước 3: kiểm tra từng dòng dữ liệu
            return parseRows(parser, content);
        }
    }

    // ------------------------------------------------------------------

    private List<CsvError> checkHeader(List<String> headerNames) {
        Set<String> headers = new HashSet<>();
        for (String name : headerNames) {
            headers.add(name.trim().toLowerCase(Locale.ROOT));
        }

        List<CsvError> errors = new ArrayList<>();
        for (String required : List.of(COL_WORD, COL_PART_OF_SPEECH, COL_MEANING)) {
            if (!headers.contains(required)) {
                errors.add(new CsvError(1, required, "thiếu cột tiêu đề"));
            }
        }
        return errors;
    }

    private CsvParseResult parseRows(CSVParser parser, String content) {
        List<VocabCsvRow> rows = new ArrayList<>();
        List<CsvError> errors = new ArrayList<>();
        Set<String> seenWords = new HashSet<>(); // để phát hiện từ bị lặp trong cùng file
        int dataRowCount = 0;
        LineCounter lineCounter = new LineCounter(content);
        boolean hasExampleColumn = parser.getHeaderMap().keySet().stream()
                .anyMatch(h -> h.trim().equalsIgnoreCase(COL_EXAMPLE));

        for (CSVRecord record : parser) {
            dataRowCount++;
            int line = lineCounter.lineAt(record.getCharacterPosition());

            String word = valueOf(record, COL_WORD);
            String partOfSpeech = valueOf(record, COL_PART_OF_SPEECH).toLowerCase(Locale.ROOT);
            String meaning = valueOf(record, COL_MEANING);
            String example = hasExampleColumn ? valueOf(record, COL_EXAMPLE) : "";

            // Gom tất cả lỗi của dòng này, để người dùng sửa một lần là xong
            List<CsvError> rowErrors = new ArrayList<>();

            if (word.isEmpty()) {
                rowErrors.add(new CsvError(line, "word", "không được để trống"));
            } else if (word.length() > MAX_WORD_LENGTH) {
                rowErrors.add(new CsvError(line, "word", "tối đa " + MAX_WORD_LENGTH + " ký tự"));
            } else {
                boolean isNew = seenWords.add(word.toLowerCase(Locale.ROOT));
                if (!isNew) {
                    rowErrors.add(new CsvError(line, "word", "từ \"" + word + "\" bị lặp trong file"));
                }
            }

            if (!ALLOWED_PARTS_OF_SPEECH.contains(partOfSpeech)) {
                rowErrors.add(new CsvError(line, "partOfSpeech",
                        "phải là một trong: noun, verb, adj, adv, prep, conj, other"));
            }

            if (meaning.isEmpty()) {
                rowErrors.add(new CsvError(line, "meaning", "không được để trống"));
            } else if (meaning.length() > MAX_MEANING_LENGTH) {
                rowErrors.add(new CsvError(line, "meaning", "tối đa " + MAX_MEANING_LENGTH + " ký tự"));
            }

            if (example.length() > MAX_EXAMPLE_LENGTH) {
                rowErrors.add(new CsvError(line, "example", "tối đa " + MAX_EXAMPLE_LENGTH + " ký tự"));
            }

            if (rowErrors.isEmpty()) {
                String exampleOrNull = example.isEmpty() ? null : example;
                rows.add(new VocabCsvRow(line, word, partOfSpeech, meaning, exampleOrNull));
            } else {
                errors.addAll(rowErrors);
            }
        }
        return new CsvParseResult(rows, errors, dataRowCount);
    }

    /** Lấy giá trị một cột, cột thiếu ở dòng này (dòng ngắn) thì coi như chuỗi rỗng. */
    private String valueOf(CSVRecord record, String column) {
        if (!record.isSet(column)) {
            return "";
        }
        String value = record.get(column);
        return value == null ? "" : value.trim();
    }

    /**
     * Tính số dòng thật trong file (dòng tiêu đề là 1) từ vị trí ký tự bắt đầu một bản ghi.
     *
     * Cách làm: đếm số ký tự xuống dòng '\n' đứng trước vị trí đó. Vì các bản ghi được đọc theo thứ tự
     * từ đầu đến cuối file, ta chỉ cần đếm tiếp từ chỗ lần trước dừng lại, không phải đếm lại từ đầu.
     * Cách này vẫn đúng khi có dòng trống xen giữa, hoặc khi một ô có xuống dòng bên trong dấu nháy.
     */
    private static class LineCounter {
        private final String content;
        private int scannedUpTo = 0;
        private int currentLine = 1;

        LineCounter(String content) {
            this.content = content;
        }

        int lineAt(long characterPosition) {
            while (scannedUpTo < characterPosition && scannedUpTo < content.length()) {
                if (content.charAt(scannedUpTo) == '\n') {
                    currentLine++;
                }
                scannedUpTo++;
            }
            // Commons CSV tính vị trí từ trước các dòng trống đã bỏ qua,
            // nên bước qua các ký tự xuống dòng còn lại để tới đúng dòng có dữ liệu.
            while (scannedUpTo < content.length()
                    && (content.charAt(scannedUpTo) == '\n' || content.charAt(scannedUpTo) == '\r')) {
                if (content.charAt(scannedUpTo) == '\n') {
                    currentLine++;
                }
                scannedUpTo++;
            }
            return currentLine;
        }
    }
}
