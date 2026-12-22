package com.toeic.lms.demo.quiz.generator;

import java.util.*;
import java.util.function.Function;

/**
 * Chọn đáp án nhiễu (đáp án sai) cho một câu hỏi. Dùng chung cho mọi dạng câu hỏi.
 *
 * Quy tắc:
 * 1. Ưu tiên từ CÙNG loại từ với từ được hỏi (noun đi với noun...), vì đáp án nhiễu cùng loại khó đoán hơn.
 * 2. Không đủ thì lấy thêm từ loại khác.
 * 3. Bỏ đáp án trùng với đáp án đúng, và không lấy hai đáp án nhiễu giống nhau
 *    (so sánh qua {@link AnswerNormalizer}: không phân biệt hoa thường, dấu, khoảng trắng thừa).
 */
final class DistractorPicker {

    private DistractorPicker() {
    }

    /**
     * @param target      từ được hỏi
     * @param allWords    toàn bộ từ trong danh sách
     * @param answerOf    hàm lấy "nội dung đáp án" của một từ (nghĩa, hoặc chính từ đó)
     * @param count       số đáp án nhiễu cần (thường là 3)
     * @param random      Random truyền từ ngoài vào, để test cố định được kết quả
     * @return danh sách đáp án nhiễu; có thể ít hơn count nếu danh sách không đủ từ
     */
    static List<String> pick(VocabWord target, List<VocabWord> allWords, Function<VocabWord, String> answerOf,
                             int count, Random random) {
        // Bước 1: chia các từ khác thành 2 nhóm: cùng loại từ và khác loại từ
        List<VocabWord> samePartOfSpeech = new ArrayList<>();
        List<VocabWord> otherPartOfSpeech = new ArrayList<>();
        for (VocabWord word : allWords) {
            if (word.id().equals(target.id())) {
                continue; // bỏ chính từ đang hỏi
            }
            if (word.partOfSpeech().equals(target.partOfSpeech())) {
                samePartOfSpeech.add(word);
            } else {
                otherPartOfSpeech.add(word);
            }
        }

        // Bước 2: xáo trộn từng nhóm để mỗi lần sinh ra đáp án nhiễu khác nhau
        Collections.shuffle(samePartOfSpeech, random);
        Collections.shuffle(otherPartOfSpeech, random);

        // Bước 3: lấy lần lượt, nhóm cùng loại trước, bỏ các đáp án bị trùng
        Set<String> usedAnswers = new HashSet<>();
        usedAnswers.add(normalize(answerOf.apply(target))); // đáp án đúng coi như đã dùng

        List<String> distractors = new ArrayList<>();
        List<VocabWord> candidatesInOrder = new ArrayList<>(samePartOfSpeech);
        candidatesInOrder.addAll(otherPartOfSpeech);

        for (VocabWord candidate : candidatesInOrder) {
            if (distractors.size() == count) {
                break;
            }
            String answer = answerOf.apply(candidate);
            boolean isNewAnswer = usedAnswers.add(normalize(answer));
            if (isNewAnswer) {
                distractors.add(answer);
            }
        }
        return distractors;
    }

    private static String normalize(String text) {
        return AnswerNormalizer.normalize(text);
    }
}
