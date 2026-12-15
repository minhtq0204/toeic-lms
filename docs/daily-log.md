# Daily log

## 15/12 (Ngày 2)
- Xong: Ngày 1 (đăng ký/đăng nhập JWT thật thay cho user admin in-memory) và Ngày 2 (định dạng lỗi chung, Role, CurrentUser, tạo và liệt kê lớp có mã 6 ký tự). 21 test xanh, chạy được trên MySQL 8.
- Vướng: application.properties cũ lưu sai encoding (ISO-8859) nên mvn package lỗi trên Linux; đã chuyển sang UTF-8 và đưa mật khẩu DB, JWT secret ra biến môi trường.
- Mai: GET/PUT/DELETE /api/classes/{id} có kiểm tra sở hữu, Dockerfile và docker-compose.
