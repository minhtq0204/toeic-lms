package com.toeic.lms.demo.quiz;

import com.toeic.lms.demo.quiz.entity.QuestionType;
import com.toeic.lms.demo.quiz.generator.BlankQuestionGenerator;
import com.toeic.lms.demo.quiz.generator.GeneratedQuestion;
import com.toeic.lms.demo.quiz.generator.VocabWord;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static com.toeic.lms.demo.quiz.TestWords.word;
import static org.assertj.core.api.Assertions.assertThat;

class BlankQuestionGeneratorTest {

    private final BlankQuestionGenerator generator = new BlankQuestionGenerator(new Random(42));

    /** Danh sách gồm target và 3 noun khác để làm đáp án nhiễu. */
    private List<VocabWord> withDistractors(VocabWord target) {
        List<VocabWord> words = new ArrayList<>();
        words.add(target);
        words.add(word(2, "revenue", "noun", "doanh thu"));
        words.add(word(3, "merchandise", "noun", "hàng hóa"));
        words.add(word(4, "applicant", "noun", "người nộp đơn"));
        return words;
    }

    @Test
    void wordAtStartOfSentenceWithCapitalLetter() {
        VocabWord target = word(1, "invoice", "noun", "hóa đơn", "Invoice numbers must be unique.");

        GeneratedQuestion q = generator.generateFor(target, withDistractors(target)).orElseThrow();

        assertThat(q.type()).isEqualTo(QuestionType.CLOZE);
        assertThat(q.prompt()).isEqualTo("_____ numbers must be unique.");
        assertThat(q.options().get(q.correctIndex())).isEqualTo("invoice");
        assertThat(q.options()).containsExactlyInAnyOrder("invoice", "revenue", "merchandise", "applicant");
    }

    @Test
    void wordAppearingTwiceIsReplacedBothTimes() {
        VocabWord target = word(1, "invoice", "noun", "hóa đơn", "The invoice was wrong, so we sent a new invoice.");

        GeneratedQuestion q = generator.generateFor(target, withDistractors(target)).orElseThrow();

        assertThat(q.prompt()).isEqualTo("The _____ was wrong, so we sent a new _____.");
    }

    @Test
    void exampleWithoutTheWordIsSkipped() {
        VocabWord target = word(1, "postpone", "verb", "hoãn lại", "They delayed the meeting.");

        assertThat(generator.generateFor(target, withDistractors(target))).isEmpty();
    }

    @Test
    void wordWithoutExampleIsSkipped() {
        VocabWord target = word(1, "invoice", "noun", "hóa đơn", null);

        assertThat(generator.generateFor(target, withDistractors(target))).isEmpty();
    }

    @Test
    void doesNotMatchInsideAnotherWord() {
        // "rate" nằm trong "accurate" nhưng không phải nguyên từ => không thay
        VocabWord target = word(1, "rate", "noun", "tỉ lệ", "The report is accurate.");

        assertThat(generator.generateFor(target, withDistractors(target))).isEmpty();
    }
}
