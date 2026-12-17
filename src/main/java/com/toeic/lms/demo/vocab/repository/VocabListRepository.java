package com.toeic.lms.demo.vocab.repository;

import com.toeic.lms.demo.vocab.entity.VocabList;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface VocabListRepository extends JpaRepository<VocabList, Long> {

    /**
     * Tìm danh sách từ vựng, nhưng chỉ khi lớp chứa nó thuộc giáo viên teacherId.
     * Chuỗi kiểm tra quyền: vocab_list -> classroom -> teacher.
     * Không thỏa thì trả Optional rỗng => service ném 404.
     */
    @Query("""
            select vl from VocabList vl, Classroom c
            where vl.id = :listId
              and c.id = vl.classroomId
              and c.teacherId = :teacherId
            """)
    Optional<VocabList> findOwnedByTeacher(@Param("listId") Long listId, @Param("teacherId") Long teacherId);
}
