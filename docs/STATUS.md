# STATUS (cập nhật 15/12/2026, Ngày 2)

## Đã có
- Migration: V1 (teacher, classroom, student, vocab_list, vocab_item), V2 (quiz, question, question_option, quiz_assignment), V3 (join_code thành VARCHAR(6)).
- Entity: Teacher, Classroom.
- Endpoint: POST /api/auth/register, POST /api/auth/login, POST /api/classes, GET /api/classes.
- Định dạng lỗi chung, 401/403 dạng JSON, Role TEACHER/STUDENT, CurrentUser.
- mvn test: 21 test xanh (H2 chế độ MySQL). Đã chạy thử trên MySQL 8: Flyway áp V1–V3, app khởi động.

## Còn thiếu
- GET/PUT/DELETE /api/classes/{id} và test giáo viên khác nhận 404 (Ngày 3).
- Dockerfile, docker-compose.yml (Ngày 3).

## Lệch so với thiết kế chốt (cần nhớ khi làm các ngày sau)
- teacher có cột full_name NOT NULL, nên /api/auth/register nhận thêm fullName.
- vocab_list dùng cột title (thiết kế ghi name); vocab_item dùng example_sentence (thiết kế ghi example), meaning tối đa 255 ký tự (thiết kế ghi 500).
- vocab_item có unique (vocab_list_id, word, part_of_speech).
- Đáp án lưu ở bảng question_option (is_correct, position), không phải cột options JSON + correct_index. Kiểu câu: WORD_TO_MEANING, CLOZE.
- quiz chưa có cột status (cần migration mới ở Ngày 8 nếu dùng).
