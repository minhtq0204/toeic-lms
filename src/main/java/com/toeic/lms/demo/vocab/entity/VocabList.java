package com.toeic.lms.demo.vocab.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

/** Một danh sách từ vựng thuộc một lớp (bảng vocab_list, tạo ở migration V1). */
@Entity
@Table(name = "vocab_list")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // JPA cần constructor rỗng, để protected cho code khác không dùng nhầm
public class VocabList {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "classroom_id", nullable = false, updatable = false)
    private Long classroomId;

    /** Tên danh sách. Thiết kế gọi là "name", còn cột trong DB tên là "title". */
    @Column(name = "title", nullable = false, length = 150)
    private String title;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public VocabList(Long classroomId, String title) {
        this.classroomId = classroomId;
        this.title = title;
    }

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }
}
