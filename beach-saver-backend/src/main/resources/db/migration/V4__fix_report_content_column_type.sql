-- =========================
-- Beach-Saver DB 스키마 수정 (Flyway V4)
-- =========================
-- 목적: Report 테이블의 content 컬럼 타입을 TEXT에서 LONGTEXT로 변경
-- 이유: @Lob 어노테이션을 사용한 content 필드가 LONGTEXT를 요구함
-- =========================

-- Report 테이블의 content 컬럼 타입 변경
ALTER TABLE report MODIFY COLUMN content LONGTEXT;

-- 변경사항 확인을 위한 코멘트
-- ALTER TABLE report MODIFY COLUMN content LONGTEXT COMMENT 'Report content - changed from TEXT to LONGTEXT for @Lob compatibility';