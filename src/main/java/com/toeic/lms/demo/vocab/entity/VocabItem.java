package com.toeic.lms.demo.vocab.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Một từ trong danh sách từ vựng (bảng vocab_item, tạo ở migration V1). */
@Entity
@Table(name = "vocab_item")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class VocabItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "vocab_list_id", nullable = false, updatable = false)
    private Long vocabListId;

    @Column(nullable = false, length = 100)
    private String word;

    /** noun, verb, adj, adv, prep, conj, other (luôn lưu chữ thường). */
    @Column(name = "part_of_speech", nullable = false, length = 20)
    private String partOfSpeech;

    @Column(nullable = false, length = 255)
    private String meaning;

    /** Câu ví dụ, không bắt buộc. */
    @Column(name = "example_sentence", length = 500)
    private String exampleSentence;

    public VocabItem(Long vocabListId, String word, String partOfSpeech, String meaning, String exampleSentence) {
        this.vocabListId = vocabListId;
        this.word = word;
        this.partOfSpeech = partOfSpeech;
        this.meaning = meaning;
        this.exampleSentence = exampleSentence;
    }
}
