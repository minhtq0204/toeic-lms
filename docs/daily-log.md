# Daily log

## 15/12 (Ngày 2)
- Xong: Ngày 1 (đăng ký/đăng nhập JWT thật thay cho user admin in-memory) và Ngày 2 (định dạng lỗi chung, Role, CurrentUser, tạo và liệt kê lớp có mã 6 ký tự). 21 test xanh, chạy được trên MySQL 8.
- Vướng: application.properties cũ lưu sai encoding (ISO-8859) nên mvn package lỗi trên Linux; đã chuyển sang UTF-8 và đưa mật khẩu DB, JWT secret ra biến môi trường.
- Mai: GET/PUT/DELETE /api/classes/{id} có kiểm tra sở hữu, Dockerfile và docker-compose.

## 17/12 (Ngày 3 và 4)
- Xong: GET/PUT/DELETE lớp có kiểm tra sở hữu (giáo viên khác nhận 404), Dockerfile và docker-compose, import CSV từ vựng và xem danh sách từ có phân trang, sample-vocab.csv 20 từ. 41 test xanh.
- Vướng: số dòng báo lỗi CSV bị lệch khi có dòng trống, vì Commons CSV tính vị trí từ trước dòng trống; đã sửa trong LineCounter và có test.
- Mai (Ngày 5): test bảo mật tham số hóa cho mọi endpoint, rà lại các ca biên CSV.

## 22/12 (Ngày 5 đến 9)
- Xong: test phân quyền tham số hóa (401, 403) cho mọi endpoint giáo viên; bộ sinh câu từ sang nghĩa và câu chỗ trống; QuizGenerationService; API quiz cho giáo viên (tạo, xem có phân trang, sửa, xóa và đánh lại số thứ tự). 92 test xanh, chạy được trên MySQL qua Docker.
- Vướng: unique (quiz_id, position) làm câu UPDATE "position - 1" bị trùng giữa chừng trên MySQL, nên đánh lại số thứ tự bằng 2 bước (chuyển sang số âm rồi đổi dấu). Unique (question_id, content) với collation không phân biệt dấu, nên so sánh đáp án cũng bỏ dấu.
- Mai (Ngày 10): học sinh vào lớp bằng mã, giao quiz, bắt đầu làm bài.

## 25/12 (Ngày 10 đến 12)
- Xong: học sinh vào lớp bằng mã, giao quiz, xem bài được giao, bắt đầu làm (không lộ correctIndex), nộp bài và chấm điểm, xem kết quả, audit log 6 loại thao tác và GET /api/audit-logs. Thêm dữ liệu mẫu (profile demo) và docs/TESTING.md. 128 test xanh, chạy trọn luồng trên MySQL qua Docker.
- Vướng: @Valid chạy trước @PreAuthorize, nên token sai vai trò gửi body thiếu trường sẽ nhận 400 thay vì 403. Không ảnh hưởng bảo mật vì vẫn không vào được service.
- Mai (Ngày 13): FullFlowIT với Testcontainers, rồi chỉ sửa lỗi.
