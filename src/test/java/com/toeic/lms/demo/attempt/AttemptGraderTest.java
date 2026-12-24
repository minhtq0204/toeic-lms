package com.toeic.lms.demo.attempt;

import com.toeic.lms.demo.attempt.service.AttemptGrader;
import com.toeic.lms.demo.quiz.entity.Question;
import com.toeic.lms.demo.quiz.entity.QuestionType;
import com.toeic.lms.demo.quiz.service.QuestionWithOptions;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/** Ngày 11: chấm điểm đúng hết, sai hết, một phần, bỏ trống. */
class AttemptGraderTest {

    /** 3 câu: câu 1 đáp án đúng là 0, câu 2 là 1, câu 3 là 2. */
    private final List<QuestionWithOptions> questions = List.of(
            question(1L, 0), question(2L, 1), question(3L, 2));

    private static QuestionWithOptions question(Long id, int correctIndex) {
        Question q = new Question(1L, id, QuestionType.WORD_TO_MEANING, "Câu " + id, id.intValue());
        ReflectionTestUtils.setField(q, "id", id); // id bình thường do DB sinh
        return new QuestionWithOptions(q, List.of("a", "b", "c", "d"), correctIndex);
    }

    @Test
    void allCorrect() {
        var result = AttemptGrader.grade(questions, Map.of(1L, 0, 2L, 1, 3L, 2));
        assertThat(result.score()).isEqualTo(3);
    }

    @Test
    void allWrong() {
        var result = AttemptGrader.grade(questions, Map.of(1L, 3, 2L, 3, 3L, 3));
        assertThat(result.score()).isZero();
    }

    @Test
    void partlyCorrect() {
        var result = AttemptGrader.grade(questions, Map.of(1L, 0, 2L, 0, 3L, 2));
        assertThat(result.score()).isEqualTo(2);
        assertThat(result.answers()).extracting(AttemptGrader.GradedAnswer::correct).containsExactly(true, false, true);
    }

    @Test
    void unansweredCountsAsWrongAndIsStillRecorded() {
        var result = AttemptGrader.grade(questions, Map.of(1L, 0));

        assertThat(result.score()).isEqualTo(1);
        assertThat(result.answers()).hasSize(3); // mọi câu đều có một dòng kết quả
        assertThat(result.answers().get(1).chosenIndex()).isNull();
        assertThat(result.answers().get(1).correct()).isFalse();
    }
}
