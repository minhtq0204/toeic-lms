package com.toeic.lms.demo.devdata;

import com.toeic.lms.demo.attempt.repository.AttemptRepository;
import com.toeic.lms.demo.audit.repository.AuditLogRepository;
import com.toeic.lms.demo.auth.repository.TeacherRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/** Bật profile demo: dữ liệu mẫu phải tạo được mà không lỗi, và chạy lại thì không tạo trùng. */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:demo-seed;MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1")
@ActiveProfiles({"test", "demo"})
class DemoDataSeederTest {

    @Autowired TeacherRepository teacherRepository;
    @Autowired AttemptRepository attemptRepository;
    @Autowired AuditLogRepository auditLogRepository;
    @Autowired DemoDataSeeder seeder;

    @Test
    void seedsDataOnceAndIsIdempotent() throws Exception {
        assertThat(teacherRepository.findByEmailIgnoreCase(DemoDataSeeder.TEACHER_1_EMAIL)).isPresent();
        assertThat(attemptRepository.findAll()).singleElement()
                .satisfies(a -> assertThat(a.getScore()).isEqualTo(7));
        long auditCount = auditLogRepository.count();
        assertThat(auditCount).isGreaterThanOrEqualTo(4); // 2 quiz tạo, 1 giao bài, 1 nộp bài

        seeder.run(null); // chạy lại: bỏ qua
        assertThat(teacherRepository.count()).isEqualTo(2);
        assertThat(auditLogRepository.count()).isEqualTo(auditCount);
    }
}
