package com.toeic.lms.demo.quiz;

import com.toeic.lms.demo.quiz.generator.VocabWord;

import java.util.ArrayList;
import java.util.List;

/** Dữ liệu từ vựng dùng chung cho các test bộ sinh câu hỏi. */
final class TestWords {

    private TestWords() {
    }

    static VocabWord word(long id, String word, String pos, String meaning) {
        return new VocabWord(id, word, pos, meaning, null);
    }

    static VocabWord word(long id, String word, String pos, String meaning, String example) {
        return new VocabWord(id, word, pos, meaning, example);
    }

    /** 10 từ có nghĩa khác nhau: 4 noun, 3 verb, 3 adj. */
    static List<VocabWord> tenWords() {
        return List.of(
                word(1, "invoice", "noun", "hóa đơn", "Please send the invoice today."),
                word(2, "revenue", "noun", "doanh thu", "Revenue grew last year."),
                word(3, "merchandise", "noun", "hàng hóa", "The merchandise arrived late."),
                word(4, "applicant", "noun", "người nộp đơn", "Each applicant needs a résumé."),
                word(5, "negotiate", "verb", "đàm phán", "We negotiate prices every year."),
                word(6, "postpone", "verb", "hoãn lại", "They postponed the meeting."),
                word(7, "comply", "verb", "tuân thủ", "Staff must comply with the rules."),
                word(8, "mandatory", "adj", "bắt buộc", "Training is mandatory."),
                word(9, "eligible", "adj", "đủ điều kiện", "You are eligible for a refund."),
                word(10, "tentative", "adj", "tạm thời", null));
    }

    /** n từ cùng loại noun, nghĩa khác nhau. */
    static List<VocabWord> nouns(int n) {
        List<VocabWord> words = new ArrayList<>();
        for (int i = 1; i <= n; i++) {
            words.add(word(i, "word" + i, "noun", "nghĩa " + i, "This is word" + i + " here."));
        }
        return words;
    }
}
