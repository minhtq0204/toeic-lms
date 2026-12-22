package com.toeic.lms.demo.quiz.entity;

/** Trạng thái quiz. Hiện chỉ dùng DRAFT, các trạng thái khác dành cho workflow sau này. */
public enum QuizStatus {
    DRAFT,
    PUBLISHED,
    CLOSED
}
