package com.toeic.lms.demo.vocab.dto;

import com.toeic.lms.demo.vocab.entity.VocabItem;

public record VocabItemResponse(Long id, String word, String partOfSpeech, String meaning, String example) {

    public static VocabItemResponse from(VocabItem item) {
        return new VocabItemResponse(item.getId(), item.getWord(), item.getPartOfSpeech(),
                item.getMeaning(), item.getExampleSentence());
    }
}
