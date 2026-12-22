package com.toeic.lms.demo.quiz;

import com.toeic.lms.demo.quiz.entity.QuestionType;
import com.toeic.lms.demo.quiz.generator.GeneratedQuestion;
import com.toeic.lms.demo.quiz.generator.MeaningQuestionGenerator;
import com.toeic.lms.demo.quiz.generator.VocabWord;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static com.toeic.lms.demo.quiz.TestWords.word;
import static org.assertj.core.api.Assertions.assertThat;

class MeaningQuestionGeneratorTest {

    private final MeaningQuestionGenerator generator = new MeaningQuestionGenerator(new Random(42));

    @Test
    void createsQuestionWithFourOptionsAndCorrectIndexPointsToMeaning() {
        VocabWord invoice = TestWords.tenWords().get(0);

        GeneratedQuestion q = generator.generateFor(invoice, TestWords.tenWords()).orElseThrow();

        assertThat(q.type()).isEqualTo(QuestionType.WORD_TO_MEANING);
        assertThat(q.prompt()).isEqualTo("Nghĩa của từ \"invoice\" là gì?");
        assertThat(q.options()).hasSize(4).doesNotHaveDuplicates();
        assertThat(q.options().get(q.correctIndex())).isEqualTo("hóa đơn");
        assertThat(q.vocabItemId()).isEqualTo(1L);
    }

    @Test
    void prefersDistractorsWithSamePartOfSpeech() {
        // invoice là noun, có đủ 3 noun khác => cả 3 đáp án nhiễu đều là nghĩa của noun
        GeneratedQuestion q = generator.generateFor(TestWords.tenWords().get(0), TestWords.tenWords()).orElseThrow();

        assertThat(q.options()).containsExactlyInAnyOrder("hóa đơn", "doanh thu", "hàng hóa", "người nộp đơn");
    }

    @Test
    void fillsWithOtherPartOfSpeechWhenNotEnough() {
        // chỉ có 1 noun khác => phải lấy thêm 2 nghĩa từ loại khác
        List<VocabWord> words = List.of(
                word(1, "invoice", "noun", "hóa đơn"),
                word(2, "revenue", "noun", "doanh thu"),
                word(3, "negotiate", "verb", "đàm phán"),
                word(4, "mandatory", "adj", "bắt buộc"));

        GeneratedQuestion q = generator.generateFor(words.get(0), words).orElseThrow();

        assertThat(q.options()).containsExactlyInAnyOrder("hóa đơn", "doanh thu", "đàm phán", "bắt buộc");
    }

    @Test
    void skipsDistractorWithSameMeaningIgnoringCaseSpacesAndAccents() {
        List<VocabWord> words = List.of(
                word(1, "invoice", "noun", "hóa đơn"),
                word(2, "bill", "noun", "  Hóa   Đơn "), // trùng nghĩa với invoice
                word(3, "receipt", "noun", "hoa don"),     // trùng nếu bỏ dấu (MySQL cũng coi là trùng)
                word(4, "revenue", "noun", "doanh thu"),
                word(5, "merchandise", "noun", "hàng hóa"),
                word(6, "applicant", "noun", "người nộp đơn"));

        GeneratedQuestion q = generator.generateFor(words.get(0), words).orElseThrow();

        assertThat(q.options()).containsExactlyInAnyOrder("hóa đơn", "doanh thu", "hàng hóa", "người nộp đơn");
    }

    @Test
    void returnsEmptyWhenNotEnoughDistinctMeanings() {
        List<VocabWord> words = List.of(
                word(1, "a", "noun", "giống nhau"),
                word(2, "b", "noun", "giống nhau"),
                word(3, "c", "noun", "khác"),
                word(4, "d", "noun", "giống nhau"));

        assertThat(generator.generateFor(words.get(0), words)).isEmpty();
    }

    @Test
    void sameSeedGivesSameResult() {
        var first = new MeaningQuestionGenerator(new Random(7)).generateFor(TestWords.tenWords().get(4), TestWords.tenWords());
        var second = new MeaningQuestionGenerator(new Random(7)).generateFor(TestWords.tenWords().get(4), TestWords.tenWords());

        assertThat(first).isEqualTo(second);
    }

    @Test
    void correctIndexAlwaysPointsToCorrectAnswer() {
        // chạy nhiều seed để chắc chắn sau khi xáo, correctIndex vẫn đúng
        for (int seed = 0; seed < 200; seed++) {
            var gen = new MeaningQuestionGenerator(new Random(seed));
            for (VocabWord target : TestWords.tenWords()) {
                GeneratedQuestion q = gen.generateFor(target, TestWords.tenWords()).orElseThrow();
                assertThat(q.options().get(q.correctIndex())).isEqualTo(target.meaning());
            }
        }
    }
}
