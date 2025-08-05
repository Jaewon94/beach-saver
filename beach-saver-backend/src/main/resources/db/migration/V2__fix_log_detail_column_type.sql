-- =========================
-- Beach-Saver DB 스키마 수정 (Flyway V2)
-- =========================
-- 목적: Log 테이블의 detail 컬럼 타입을 TEXT에서 LONGTEXT로 변경
-- 이유: @Lob 어노테이션을 사용한 detail 필드가 LONGTEXT를 요구함
-- =========================

-- Log 테이블의 detail 컬럼 타입 변경
ALTER TABLE log MODIFY COLUMN detail LONGTEXT;

-- 변경사항 확인을 위한 코멘트
-- ALTER TABLE log MODIFY COLUMN detail LONGTEXT COMMENT 'Log detail content - changed from TEXT to LONGTEXT for @Lob compatibility';