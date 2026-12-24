package com.toeic.lms.demo.audit.repository;

import com.toeic.lms.demo.audit.entity.AuditLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    /**
     * Nhật ký của một giáo viên. entityType và entityId là bộ lọc không bắt buộc:
     * truyền null thì điều kiện "(:x is null or ...)" luôn đúng, tức là không lọc theo cột đó.
     */
    @Query("""
            select a from AuditLog a
            where a.ownerTeacherId = :teacherId
              and (:entityType is null or a.entityType = :entityType)
              and (:entityId is null or a.entityId = :entityId)
            """)
    Page<AuditLog> search(@Param("teacherId") Long teacherId,
                          @Param("entityType") String entityType,
                          @Param("entityId") Long entityId,
                          Pageable pageable);
}
