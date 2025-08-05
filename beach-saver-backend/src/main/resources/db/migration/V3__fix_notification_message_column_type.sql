-- =========================
-- Beach-Saver DB 스키마 수정 (Flyway V3)
-- =========================
-- 목적: Notification 테이블의 message 컬럼 타입을 TEXT에서 LONGTEXT로 변경
-- 이유: @Lob 어노테이션을 사용한 message 필드가 LONGTEXT를 요구함
-- =========================

-- Notification 테이블의 message 컬럼 타입 변경
ALTER TABLE notification MODIFY COLUMN message LONGTEXT;

-- 변경사항 확인을 위한 코멘트
-- ALTER TABLE notification MODIFY COLUMN message LONGTEXT COMMENT 'Notification message content - changed from TEXT to LONGTEXT for @Lob compatibility';