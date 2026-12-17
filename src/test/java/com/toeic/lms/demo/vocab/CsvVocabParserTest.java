package com.toeic.lms.demo.vocab;

import com.toeic.lms.demo.vocab.csv.CsvError;
import com.toeic.lms.demo.vocab.csv.CsvParseResult;
import com.toeic.lms.demo.vocab.csv.CsvVocabParser;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

/** Test thuần Java, không cần Spring hay DB. */
class CsvVocabParserTest {

    private final CsvVocabParser parser = new CsvVocabParser();

    private CsvParseResult parse(String csv) throws IOException {
        return parser.parse(new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void sampleFileHas20ValidRows() throws IOException {
        try (var input = new FileInputStream("docs/sample-vocab.csv")) {
            CsvParseResult result = parser.parse(input);
            assertThat(result.errors()).isEmpty();
            assertThat(result.rows()).hasSize(20);
        }
    }

    @Test
    void validFile() throws IOException {
        CsvParseResult result = parse("""
                word,partOfSpeech,meaning,example
                invoice,noun,hóa đơn,Please send the invoice.
                postpone,VERB,hoãn lại,
                """);

        assertThat(result.errors()).isEmpty();
        assertThat(result.rows()).hasSize(2);
        assertThat(result.rows().get(1).partOfSpeech()).isEqualTo("verb"); // chuẩn hóa chữ thường
        assertThat(result.rows().get(1).example()).isNull();               // ô trống => null
    }

    @Test
    void commaInsideQuotesIsKept() throws IOException {
        CsvParseResult result = parse("""
                word,partOfSpeech,meaning,example
                inflation,noun,lạm phát,"Prices rose, and wages fell."
                """);

        assertThat(result.rows().get(0).example()).isEqualTo("Prices rose, and wages fell.");
    }

    @Test
    void fileWithBomIsRead() throws IOException {
        CsvParseResult result = parse("\uFEFFword,partOfSpeech,meaning,example\ninvoice,noun,hóa đơn,\n");

        assertThat(result.errors()).isEmpty();
        assertThat(result.rows().get(0).word()).isEqualTo("invoice");
    }

    @Test
    void headerIsCaseInsensitiveAndExampleColumnIsOptional() throws IOException {
        CsvParseResult result = parse("WORD,PartOfSpeech,Meaning\ninvoice,noun,hóa đơn\n");

        assertThat(result.errors()).isEmpty();
        assertThat(result.rows()).hasSize(1);
    }

    @Test
    void emptyLinesAreSkippedAndLineNumbersStayCorrect() throws IOException {
        CsvParseResult result = parse("""
                word,partOfSpeech,meaning,example
                invoice,noun,hóa đơn,

                ,noun,thiếu từ,
                """);

        // dòng trống (dòng 3) bị bỏ qua, dòng lỗi là dòng 4 trong file
        assertThat(result.dataRowCount()).isEqualTo(2);
        assertThat(result.errors()).containsExactly(new CsvError(4, "word", "không được để trống"));
    }

    @Test
    void windowsLineEndingsGiveCorrectLineNumbers() throws IOException {
        // File lưu từ Excel trên Windows dùng \r\n
        CsvParseResult result = parse("word,partOfSpeech,meaning\r\ninvoice,noun,hóa đơn\r\n\r\nrevenue,noun,\r\n");

        assertThat(result.errors()).containsExactly(new CsvError(4, "meaning", "không được để trống"));
    }

    @Test
    void missingHeaderColumnIsReportedOnLine1() throws IOException {
        CsvParseResult result = parse("word,meaning\ninvoice,hóa đơn\n");

        assertThat(result.errors()).containsExactly(new CsvError(1, "partofspeech", "thiếu cột tiêu đề"));
        assertThat(result.rows()).isEmpty();
    }

    @Test
    void allErrorsAreCollectedWithLineNumbers() throws IOException {
        CsvParseResult result = parse("""
                word,partOfSpeech,meaning,example
                invoice,noun,hóa đơn,
                ,noun,thiếu từ,
                revenue,thing,doanh thu,
                tentative,adj,,
                Invoice,noun,trùng từ dòng 2,
                """);

        assertThat(result.errors()).extracting(CsvError::line, CsvError::field)
                .containsExactly(
                        org.assertj.core.groups.Tuple.tuple(3, "word"),
                        org.assertj.core.groups.Tuple.tuple(4, "partOfSpeech"),
                        org.assertj.core.groups.Tuple.tuple(5, "meaning"),
                        org.assertj.core.groups.Tuple.tuple(6, "word"));
        assertThat(result.rows()).hasSize(1); // chỉ dòng 2 hợp lệ
    }

    @Test
    void tooLongWordIsRejected() throws IOException {
        CsvParseResult result = parse("word,partOfSpeech,meaning\n" + "a".repeat(101) + ",noun,nghĩa\n");

        assertThat(result.errors()).extracting(CsvError::field).containsExactly("word");
    }

    @Test
    void countsAllDataRows() throws IOException {
        StringBuilder csv = new StringBuilder("word,partOfSpeech,meaning\n");
        for (int i = 1; i <= 1001; i++) {
            csv.append("word").append(i).append(",noun,nghĩa ").append(i).append('\n');
        }
        assertThat(parse(csv.toString()).dataRowCount()).isEqualTo(1001);
    }
}
