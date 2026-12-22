package com.toeic.lms.demo.quiz.generator;

import com.toeic.lms.demo.quiz.entity.QuestionType;

import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Dạng câu "điền vào chỗ trống", giống phần 5 của TOEIC.
 *
 * Ví dụ với từ "invoice", câu ví dụ "Please send the invoice to the accounting department.":
 *   Câu hỏi: Please send the _____ to the accounting department.
 *   Đáp án:  invoice (đúng), revenue, merchandise, applicant (nhiễu, ưu tiên cùng loại noun)
 *
 * Từ không có câu ví dụ, hoặc câu ví dụ không chứa từ đó, sẽ bị bỏ qua.
 */
public class BlankQuestionGenerator implements QuestionGenerator {

    static final String BLANK = "_____";
    private static final int DISTRACTOR_COUNT = 3;

    private final Random random;

    public BlankQuestionGenerator(Random random) {
        this.random = random;
    }

    @Override
    public QuestionType type() {
        return QuestionType.CLOZE;
    }

    @Override
    public Optional<GeneratedQuestion> generateFor(VocabWord target, List<VocabWord> allWords) {
        // 1. Cần có câu ví dụ
        String example = target.example();
        if (example == null || example.isBlank()) {
            return Optional.empty();
        }

        // 2. Thay từ trong câu bằng chỗ trống
        Optional<String> sentenceWithBlank = replaceWordWithBlank(example, target.word());
        if (sentenceWithBlank.isEmpty()) {
            return Optional.empty(); // câu ví dụ không chứa đúng từ này
        }

        // 3. Chọn 3 từ khác làm đáp án nhiễu (ưu tiên cùng loại từ)
        List<String> distractors = DistractorPicker.pick(target, allWords, VocabWord::word, DISTRACTOR_COUNT, random);
        if (distractors.size() < DISTRACTOR_COUNT) {
            return Optional.empty();
        }

        // 4. Trộn đáp án
        OptionShuffler.ShuffledOptions shuffled = OptionShuffler.shuffle(target.word(), distractors, random);
        return Optional.of(new GeneratedQuestion(type(), sentenceWithBlank.get(), shuffled.options(),
                shuffled.correctIndex(), target.id()));
    }

    /**
     * Thay MỌI lần xuất hiện của word (nguyên từ, không phân biệt hoa thường) bằng "_____".
     *
     * Regex: \b + Pattern.quote(word) + \b
     *  - \b là ranh giới từ: "rate" sẽ không khớp bên trong "accurate".
     *  - Pattern.quote để các ký tự đặc biệt trong từ (dấu chấm, gạch nối...) được hiểu là chữ thường.
     *
     * @return câu đã thay, hoặc rỗng nếu không tìm thấy từ trong câu
     */
    static Optional<String> replaceWordWithBlank(String sentence, String word) {
        Pattern pattern = Pattern.compile("\\b" + Pattern.quote(word) + "\\b",
                Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
        Matcher matcher = pattern.matcher(sentence);
        if (!matcher.find()) {
            return Optional.empty();
        }
        return Optional.of(matcher.replaceAll(BLANK));
    }
}
