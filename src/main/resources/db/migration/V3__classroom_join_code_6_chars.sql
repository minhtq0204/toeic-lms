-- V3: mã tham gia lớp đúng 6 ký tự (A-Z, 2-9, bỏ 0 O 1 I) theo thiết kế chốt.
-- Dùng VARCHAR để Hibernate validate khớp kiểu String.
ALTER TABLE classroom MODIFY join_code VARCHAR(6) NOT NULL;
