# STATUS (cập nhật 17/12/2026, Ngày 4)

## Đã có
- Migration: V1 (teacher, classroom, student, vocab_list, vocab_item), V2 (quiz, question, question_option, quiz_assignment), V3 (join_code thành VARCHAR(6)).
- Entity: Teacher, Classroom, VocabList, VocabItem.
- Endpoint: POST /api/auth/register, POST /api/auth/login, POST/GET /api/classes, GET/PUT/DELETE /api/classes/{id},
  POST /api/classes/{id}/vocab-lists (upload CSV), GET /api/vocab-lists/{id}/items.
- Docker: Dockerfile 2 giai đoạn, docker-compose (MySQL 8 có healthcheck, app chờ MySQL healthy). App ở cổng 8080, MySQL ở cổng 3307 trên máy.
- Định dạng lỗi chung, 401/403 dạng JSON, Role TEACHER/STUDENT, CurrentUser.
- mvn test: 41 test xanh (H2 chế độ MySQL). Đã chạy docker compose từ DB trống: Flyway áp V1–V3, upload sample-vocab.csv lưu 20 từ, xóa lớp thì từ vựng bị xóa theo.

## Còn thiếu
- Ngày 5: test bảo mật tham số hóa (401 trên mọi endpoint, 403 cho token học sinh). Phần lớn kiểm tra CSV đã làm sớm ở Ngày 4.

## Lệch so với thiết kế chốt (cần nhớ khi làm các ngày sau)
- teacher có cột full_name NOT NULL, nên /api/auth/register nhận thêm fullName.
- vocab_list dùng cột title (thiết kế ghi name); vocab_item dùng example_sentence (thiết kế ghi example), meaning tối đa 255 ký tự (thiết kế ghi 500), nên CSV giới hạn meaning 255.
- vocab_item có unique (vocab_list_id, word, part_of_speech). CSV chặn từ lặp (không phân biệt hoa thường) nên không chạm ràng buộc này.
- Không cần migration mới cho Ngày 4: V1 đã có vocab_list, vocab_item, khóa ngoại ON DELETE CASCADE và index theo vocab_list_id.
- Đáp án lưu ở bảng question_option (is_correct, position), không phải cột options JSON + correct_index. Kiểu câu: WORD_TO_MEANING, CLOZE.
- quiz chưa có cột status (cần migration mới ở Ngày 8 nếu dùng).
