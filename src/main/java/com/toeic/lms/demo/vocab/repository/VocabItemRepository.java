package com.toeic.lms.demo.vocab.repository;

import com.toeic.lms.demo.vocab.entity.VocabItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VocabItemRepository extends JpaRepository<VocabItem, Long> {

    Page<VocabItem> findByVocabListId(Long vocabListId, Pageable pageable);

    long countByVocabListId(Long vocabListId);
}
