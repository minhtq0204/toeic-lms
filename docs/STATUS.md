# STATUS (cập nhật 25/12/2026, Ngày 12)

## Đã có
- Migration: V1 (teacher, classroom, student, vocab_list, vocab_item), V2 (quiz, question, question_option, quiz_assignment), V3 (join_code thành VARCHAR(6)), V4 (quiz.status mặc định DRAFT), V5 (attempt, attempt_answer), V6 (audit_log).
- Entity: Teacher, Classroom, VocabList, VocabItem, Quiz, Question, QuestionOption, Student, QuizAssignment, Attempt, AttemptAnswer, AuditLog.
- Endpoint: POST /api/auth/register, POST /api/auth/login, POST/GET /api/classes, GET/PUT/DELETE /api/classes/{id},
  POST /api/classes/{id}/vocab-lists (upload CSV), GET /api/vocab-lists/{id}/items,
  POST /api/vocab-lists/{id}/quizzes, GET /api/quizzes/{id}, PUT/DELETE /api/quizzes/{id}/questions/{qid},
  POST /api/auth/student-join, POST /api/quizzes/{id}/assign, GET /api/me/assignments, POST /api/quizzes/{id}/attempts,
  POST /api/attempts/{id}/submit, GET /api/attempts/{id}, GET /api/audit-logs.
- Dữ liệu mẫu: profile "demo" (DemoDataSeeder), hướng dẫn ở docs/TESTING.md.
- Bộ sinh câu hỏi: MeaningQuestionGenerator (từ sang nghĩa), BlankQuestionGenerator (điền chỗ trống), QuizGenerationService.
- Docker: Dockerfile 2 giai đoạn, docker-compose (MySQL 8 có healthcheck, app chờ MySQL healthy). App ở cổng 8080, MySQL ở cổng 3307 trên máy.
- Định dạng lỗi chung, 401/403 dạng JSON, Role TEACHER/STUDENT, CurrentUser.
- mvn test: 128 test xanh (H2 chế độ MySQL). Đã chạy docker compose từ DB trống với profile demo: Flyway áp V1–V6, luồng giáo viên giao bài, học sinh vào lớp, làm, nộp, xem điểm, audit log đều chạy trên MySQL.

## Còn thiếu
- Ngày 13: FullFlowIT với Testcontainers (MySQL thật).
- Ngày 14: README, ERD Mermaid, Postman collection.
- Chưa có test trả 413 cho file trên 1 MB bằng MockMvc (MockMvc không áp giới hạn upload); đã kiểm tra tay trên Docker.

## Lệch so với thiết kế chốt (cần nhớ khi làm các ngày sau)
- teacher có cột full_name NOT NULL, nên /api/auth/register nhận thêm fullName.
- vocab_list dùng cột title (thiết kế ghi name); vocab_item dùng example_sentence (thiết kế ghi example), meaning tối đa 255 ký tự (thiết kế ghi 500), nên CSV giới hạn meaning 255.
- vocab_item có unique (vocab_list_id, word, part_of_speech). CSV chặn từ lặp (không phân biệt hoa thường) nên không chạm ràng buộc này.
- Không cần migration mới cho Ngày 4: V1 đã có vocab_list, vocab_item, khóa ngoại ON DELETE CASCADE và index theo vocab_list_id.
- Đáp án lưu ở bảng question_option (is_correct, position), không phải cột options JSON + correct_index. Kiểu câu: WORD_TO_MEANING, CLOZE.
- quiz chưa có cột status (cần migration mới ở Ngày 8 nếu dùng).
- Dạng câu: API nhận types là WORD_TO_MEANING và CLOZE (trùng giá trị cột question.type), tài liệu gọi là MEANING và BLANK.
- So sánh đáp án trùng bỏ qua cả dấu tiếng Việt ("bàn" = "ban"), vì collation utf8mb4_unicode_ci của MySQL coi chúng là trùng trong ràng buộc unique (question_id, content).
- Học sinh chưa có đăng nhập lại: tên trùng trong lớp trả 409, nên hết token 4 giờ phải vào bằng tên mới.
- Nộp bài không kiểm tra lại hạn nộp (chỉ kiểm tra lúc bắt đầu làm).
