# Hướng dẫn kiểm thử bằng tay (có dữ liệu mẫu)

## 1. Chạy bằng Docker (khuyên dùng)

```bash
git checkout develop
cp .env.example .env          # .env.example đã bật SPRING_PROFILES_ACTIVE=demo
# Sửa JWT_SECRET, DB_PASSWORD, MYSQL_ROOT_PASSWORD trong .env nếu muốn
docker compose up --build
```

Mở Swagger: http://localhost:8080/swagger-ui.html

Khi khởi động, log của service `app` in khung **[demo] ĐÃ TẠO DỮ LIỆU MẪU**, trong đó có mã lớp:

```
Giáo viên 1 : giaovien1@demo.local / Demo@1234   (lớp id=1, mã lớp XXXXXX)
Giáo viên 2 : giaovien2@demo.local / Demo@1234   (lớp id=2)
```

Xem lại log: `docker compose logs app | grep -A8 "demo"`

Muốn xóa sạch dữ liệu và tạo lại từ đầu: `docker compose down -v && docker compose up --build`

## 2. Dữ liệu mẫu có gì

| Dữ liệu | Chi tiết |
|---|---|
| Giáo viên 1 | `giaovien1@demo.local` / `Demo@1234` |
| Giáo viên 2 | `giaovien2@demo.local` / `Demo@1234` (dùng để thử "dữ liệu người khác trả 404") |
| Lớp | "TOEIC 650+ (demo)" của giáo viên 1, mã lớp in ở log |
| Danh sách từ | 20 từ TOEIC từ `docs/sample-vocab.csv` |
| Quiz 1 | "Unit 1 - đã giao": 10 câu, 2 dạng, đã giao cho lớp, hạn 7 ngày |
| Quiz 2 | "Unit 1 - bản nháp": 5 câu, chưa giao |
| Học sinh An | đã làm và nộp quiz 1, đúng 7/10 |
| Audit log | đã có QUIZ_CREATED, QUIZ_ASSIGNED, ATTEMPT_SUBMITTED |

File để thử upload: `docs/sample-vocab.csv` (hợp lệ) và `docs/sample-vocab-errors.csv` (4 dòng lỗi ở dòng 3, 4, 5, 6).

## 3. Kịch bản kiểm thử trên Swagger

Lấy token rồi bấm **Authorize** (góc phải trên), dán token (không cần chữ "Bearer").

**Giáo viên**
1. `POST /api/auth/login` với giáo viên 1, copy `accessToken`, Authorize.
2. `GET /api/classes`: thấy lớp demo và `joinCode`.
3. `GET /api/quizzes/1`: xem 10 câu, mỗi câu có `correctIndex`.
4. `PUT /api/quizzes/2/questions/{qid}`: sửa một câu của quiz nháp. Thử 3 đáp án hoặc 2 đáp án trùng: nhận 400.
5. `DELETE /api/quizzes/2/questions/{qid}`: xem lại quiz 2, số thứ tự vẫn liên tục.
6. `POST /api/classes/1/vocab-lists`: upload `sample-vocab-errors.csv`, nhận 400 với danh sách lỗi theo dòng.
7. `GET /api/attempts/1`: xem bài của An (điểm 7, đúng/sai từng câu).
8. `GET /api/audit-logs`: thấy các thao tác vừa làm, mới nhất trước.

**Học sinh**
1. `POST /api/auth/student-join` với `{"joinCode": "<mã lớp>", "displayName": "Bình"}`, Authorize bằng token mới.
2. `GET /api/me/assignments`: thấy quiz 1.
3. `POST /api/quizzes/1/attempts`: nhận câu hỏi, **không có** `correctIndex`. Ghi lại `attemptId`.
4. `POST /api/attempts/{attemptId}/submit` với `{"answers": [{"questionId": ..., "chosenIndex": 0}, ...]}`: nhận điểm và đáp án đúng.
5. Nộp lần nữa: 409. Bắt đầu lại quiz 1: 409.

**Phân quyền**
- Đăng nhập giáo viên 2, gọi `GET /api/classes/1`, `GET /api/quizzes/1`, `GET /api/attempts/1`: đều 404.
- Dùng token học sinh gọi `GET /api/classes`: 403. Không có token: 401.

Lưu ý: học sinh chưa có "đăng nhập lại". Token học sinh hết hạn sau 4 giờ, khi đó vào lớp bằng một tên mới.

## 4. Chạy không dùng Docker (MySQL cài sẵn trên máy)

1. Tạo database `toeic_app` trong MySQL.
2. `cp .env.example .env`, điền `DB_USERNAME`, `DB_PASSWORD` của MySQL trên máy, giữ `SPRING_PROFILES_ACTIVE=demo`.
3. Chạy `DemoApplication` trong IntelliJ, hoặc `./mvnw spring-boot:run`. App đọc `.env` ở thư mục gốc.
4. Swagger: http://localhost:8081/swagger-ui.html (chạy local dùng cổng 8081).

## 5. Test tự động

```bash
./mvnw test
```

Test dùng H2 (chế độ MySQL), không cần MySQL hay Docker.
