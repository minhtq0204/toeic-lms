package com.toeic.lms.demo.quiz;

import com.toeic.lms.demo.common.error.BusinessRuleException;
import com.toeic.lms.demo.quiz.entity.QuestionType;
import com.toeic.lms.demo.quiz.generator.BlankQuestionGenerator;
import com.toeic.lms.demo.quiz.generator.GeneratedQuestion;
import com.toeic.lms.demo.quiz.generator.MeaningQuestionGenerator;
import com.toeic.lms.demo.quiz.generator.VocabWord;
import com.toeic.lms.demo.quiz.service.QuizGenerationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static com.toeic.lms.demo.quiz.TestWords.word;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class QuizGenerationServiceTest {

    private static final List<QuestionType> MEANING_ONLY = List.of(QuestionType.WORD_TO_MEANING);

    private QuizGenerationService serviceWithSeed(long seed) {
        Random random = new Random(seed);
        return new QuizGenerationService(
                List.of(new MeaningQuestionGenerator(random), new BlankQuestionGenerator(random)), random);
    }

    private final QuizGenerationService service = serviceWithSeed(42);

    /**
     * Cột 1: số từ trong danh sách (cùng loại noun, nghĩa khác nhau)
     * Cột 2: số câu yêu cầu
     * Cột 3: số câu mong đợi
     */
    @ParameterizedTest(name = "{0} từ, yêu cầu {1} câu => {2} câu")
    @CsvSource({
            "4, 4, 4",
            "4, 10, 4",    // yêu cầu nhiều hơn số từ => cắt về số từ
            "10, 5, 5",
            "10, 20, 10",  // 10 từ, yêu cầu 20 câu => 10 câu
    })
    void questionCountIsCappedByNumberOfWords(int wordCount, int requested, int expected) {
        var result = service.generate(TestWords.nouns(wordCount), requested, MEANING_ONLY);

        assertThat(result.questions()).hasSize(expected);
    }

    @ParameterizedTest(name = "{0} từ => NOT_ENOUGH_ITEMS")
    @CsvSource({"0", "1", "3"})
    void lessThanFourWordsIsRejected(int wordCount) {
        assertThatThrownBy(() -> service.generate(TestWords.nouns(wordCount), 5, MEANING_ONLY))
                .isInstanceOf(BusinessRuleException.class)
                .extracting("code").isEqualTo("NOT_ENOUGH_ITEMS");
    }

    @Test
    void eachWordAppearsAtMostOnce() {
        var result = service.generate(TestWords.tenWords(), 10, MEANING_ONLY);

        List<Long> wordIds = result.questions().stream().map(GeneratedQuestion::vocabItemId).toList();
        assertThat(wordIds).doesNotHaveDuplicates().hasSize(10);
    }

    @Test
    void allWordsSamePartOfSpeechStillWorks() {
        var result = service.generate(TestWords.nouns(6), 6, MEANING_ONLY);

        assertThat(result.questions()).hasSize(6)
                .allSatisfy(q -> assertThat(q.options()).hasSize(4).doesNotHaveDuplicates());
    }

    @Test
    void allMeaningsIdenticalGivesClearError() {
        List<VocabWord> words = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            words.add(word(i, "word" + i, "noun", "cùng một nghĩa"));
        }

        assertThatThrownBy(() -> service.generate(words, 5, MEANING_ONLY))
                .isInstanceOf(BusinessRuleException.class)
                .extracting("code").isEqualTo("CANNOT_GENERATE_QUESTIONS");
    }

    @Test
    void mixedTypesAlternateAndFallBackWhenNoExample() {
        // tenWords: từ "tentative" không có câu ví dụ, "postpone" có ví dụ "postponed" (không khớp nguyên từ)
        // => 2 từ này không làm được câu chỗ trống, phải chuyển sang câu từ-sang-nghĩa
        var result = service.generate(TestWords.tenWords(), 10,
                List.of(QuestionType.WORD_TO_MEANING, QuestionType.CLOZE));

        assertThat(result.questions()).hasSize(10);
        assertThat(result.skippedWords()).isZero();
        assertThat(result.questions()).extracting(GeneratedQuestion::type)
                .contains(QuestionType.WORD_TO_MEANING, QuestionType.CLOZE);
        assertThat(result.questions())
                .filteredOn(q -> q.vocabItemId() == 10L || q.vocabItemId() == 6L)
                .allSatisfy(q -> assertThat(q.type()).isEqualTo(QuestionType.WORD_TO_MEANING));
    }

    @Test
    void clozeOnlyCountsSkippedWords() {
        // chỉ dạng chỗ trống: "tentative" và "postpone" bị bỏ qua
        var result = service.generate(TestWords.tenWords(), 10, List.of(QuestionType.CLOZE));

        assertThat(result.questions()).hasSize(8);
        assertThat(result.skippedWords()).isEqualTo(2);
    }

    @Test
    void sameSeedGivesSameQuiz() {
        var first = serviceWithSeed(99).generate(TestWords.tenWords(), 5, MEANING_ONLY);
        var second = serviceWithSeed(99).generate(TestWords.tenWords(), 5, MEANING_ONLY);

        assertThat(first).isEqualTo(second);
    }
}
