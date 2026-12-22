package com.toeic.lms.demo.quiz.generator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Trộn đáp án đúng với các đáp án nhiễu và ghi lại vị trí đáp án đúng. */
final class OptionShuffler {

    private OptionShuffler() {
    }

    record ShuffledOptions(List<String> options, int correctIndex) {
    }

    static ShuffledOptions shuffle(String correctAnswer, List<String> distractors, Random random) {
        List<String> options = new ArrayList<>();
        options.add(correctAnswer);
        options.addAll(distractors);

        Collections.shuffle(options, random);

        // Sau khi trộn, tìm lại đáp án đúng đang nằm ở vị trí nào
        int correctIndex = options.indexOf(correctAnswer);
        return new ShuffledOptions(List.copyOf(options), correctIndex);
    }
}
