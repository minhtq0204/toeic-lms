package com.toeic.lms.demo.quiz.generator;

import com.toeic.lms.demo.quiz.entity.QuestionType;

import java.util.List;
import java.util.Optional;
import java.util.Random;

/**
 * Dạng câu "từ sang nghĩa".
 *
 * Ví dụ với từ "inflation":
 *   Câu hỏi: Nghĩa của từ "inflation" là gì?
 *   Đáp án:  lạm phát (đúng), hóa đơn, doanh thu, hàng hóa (nhiễu, ưu tiên cùng loại noun)
 */
public class MeaningQuestionGenerator implements QuestionGenerator {

    private static final int DISTRACTOR_COUNT = 3;

    private final Random random;

    /** Random truyền từ ngoài vào: trong test dùng new Random(seed) để kết quả luôn giống nhau. */
    public MeaningQuestionGenerator(Random random) {
        this.random = random;
    }

    @Override
    public QuestionType type() {
        return QuestionType.WORD_TO_MEANING;
    }

    @Override
    public Optional<GeneratedQuestion> generateFor(VocabWord target, List<VocabWord> allWords) {
        // 1. Chọn 3 nghĩa sai, khác nghĩa đúng và khác nhau
        List<String> distractors = DistractorPicker.pick(target, allWords, VocabWord::meaning, DISTRACTOR_COUNT, random);
        if (distractors.size() < DISTRACTOR_COUNT) {
            // Không đủ 3 nghĩa khác nhau (ví dụ mọi từ đều cùng nghĩa) => không sinh câu cho từ này
            return Optional.empty();
        }

        // 2. Trộn 4 đáp án và ghi lại vị trí đáp án đúng
        OptionShuffler.ShuffledOptions shuffled = OptionShuffler.shuffle(target.meaning(), distractors, random);

        // 3. Tạo câu hỏi
        String prompt = "Nghĩa của từ \"" + target.word() + "\" là gì?";
        return Optional.of(new GeneratedQuestion(type(), prompt, shuffled.options(),
                shuffled.correctIndex(), target.id()));
    }
}
