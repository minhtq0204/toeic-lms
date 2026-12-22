package com.toeic.lms.demo.quiz.service;

import com.toeic.lms.demo.common.error.BusinessRuleException;
import com.toeic.lms.demo.quiz.entity.QuestionType;
import com.toeic.lms.demo.quiz.generator.GeneratedQuestion;
import com.toeic.lms.demo.quiz.generator.QuestionGenerator;
import com.toeic.lms.demo.quiz.generator.VocabWord;

import java.util.*;

/**
 * Sinh danh sách câu hỏi cho một quiz từ danh sách từ vựng. Class này KHÔNG đụng DB:
 * nhận vào danh sách từ, trả ra danh sách câu hỏi. Việc đọc và lưu DB nằm ở {@link QuizService}.
 *
 * Quy tắc:
 * - Danh sách có dưới 4 từ => lỗi 422 NOT_ENOUGH_ITEMS (một câu cần 1 đáp án đúng + 3 nhiễu).
 * - questionCount lớn hơn số từ => chỉ sinh tối đa bằng số từ.
 * - Mỗi từ xuất hiện nhiều nhất một lần trong quiz.
 * - Nhiều dạng câu (types) thì lần lượt xen kẽ các dạng. Một từ không sinh được dạng này
 *   (ví dụ không có câu ví dụ để làm câu chỗ trống) thì thử dạng còn lại.
 * - Không sinh được câu nào (ví dụ mọi từ cùng một nghĩa) => lỗi 422 CANNOT_GENERATE_QUESTIONS.
 *
 * Bean được tạo trong {@link QuizConfig} để truyền Random vào.
 */
public class QuizGenerationService {

    public static final int MIN_WORDS = 4;

    private final Map<QuestionType, QuestionGenerator> generators = new EnumMap<>(QuestionType.class);
    private final Random random;

    public QuizGenerationService(List<QuestionGenerator> generatorList, Random random) {
        for (QuestionGenerator generator : generatorList) {
            generators.put(generator.type(), generator);
        }
        this.random = random;
    }

    /**
     * @param words         các từ trong danh sách từ vựng
     * @param questionCount số câu muốn sinh
     * @param types         các dạng câu muốn dùng, ví dụ [WORD_TO_MEANING, CLOZE]
     */
    public GenerationResult generate(List<VocabWord> words, int questionCount, List<QuestionType> types) {
        // 1. Kiểm tra đầu vào
        if (words.size() < MIN_WORDS) {
            throw new BusinessRuleException("NOT_ENOUGH_ITEMS",
                    "Danh sách cần ít nhất " + MIN_WORDS + " từ để sinh câu hỏi, hiện có " + words.size());
        }
        List<QuestionType> distinctTypes = types.stream().distinct().toList();
        int targetCount = Math.min(questionCount, words.size());

        // 2. Xáo thứ tự các từ để mỗi quiz hỏi các từ khác nhau.
        //    Sắp theo id trước khi xáo để cùng seed luôn cho cùng kết quả, dù DB trả về thứ tự nào.
        List<VocabWord> sortedWords = new ArrayList<>(words);
        sortedWords.sort(Comparator.comparing(VocabWord::id));
        List<VocabWord> wordsInRandomOrder = new ArrayList<>(sortedWords);
        Collections.shuffle(wordsInRandomOrder, random);

        // 3. Duyệt từng từ, mỗi từ thử sinh MỘT câu
        List<GeneratedQuestion> questions = new ArrayList<>();
        int skippedWords = 0;

        for (VocabWord word : wordsInRandomOrder) {
            if (questions.size() == targetCount) {
                break;
            }
            // Dạng ưu tiên cho câu này: xoay vòng theo số câu đã có (câu 1 dạng A, câu 2 dạng B...)
            QuestionType preferredType = distinctTypes.get(questions.size() % distinctTypes.size());

            Optional<GeneratedQuestion> question = generateWithFallback(word, sortedWords, preferredType, distinctTypes);
            if (question.isPresent()) {
                questions.add(question.get());
            } else {
                skippedWords++;
            }
        }

        // 4. Không có câu nào thì báo lỗi rõ ràng, không trả về quiz rỗng
        if (questions.isEmpty()) {
            throw new BusinessRuleException("CANNOT_GENERATE_QUESTIONS",
                    "Không sinh được câu hỏi nào: cần ít nhất 4 từ có nghĩa khác nhau"
                            + " (và có câu ví dụ chứa từ, nếu dùng dạng điền chỗ trống)");
        }
        return new GenerationResult(questions, skippedWords);
    }

    /** Thử dạng ưu tiên trước, không được thì thử lần lượt các dạng còn lại. */
    private Optional<GeneratedQuestion> generateWithFallback(VocabWord word, List<VocabWord> allWords,
                                                             QuestionType preferredType, List<QuestionType> types) {
        List<QuestionType> tryOrder = new ArrayList<>();
        tryOrder.add(preferredType);
        for (QuestionType type : types) {
            if (type != preferredType) {
                tryOrder.add(type);
            }
        }

        for (QuestionType type : tryOrder) {
            QuestionGenerator generator = generators.get(type);
            Optional<GeneratedQuestion> question = generator.generateFor(word, allWords);
            if (question.isPresent()) {
                return question;
            }
        }
        return Optional.empty();
    }

    /**
     * @param questions    các câu hỏi đã sinh, theo thứ tự trong quiz
     * @param skippedWords số từ đã thử nhưng không sinh được câu nào
     */
    public record GenerationResult(List<GeneratedQuestion> questions, int skippedWords) {
    }
}
