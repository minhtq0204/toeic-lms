-- V4: trạng thái của quiz. Hiện mọi quiz đều là DRAFT; workflow DRAFT -> PUBLISHED -> CLOSED làm sau (29/12).
ALTER TABLE quiz ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'DRAFT';
