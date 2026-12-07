-- 三级等保：审计表 SM3 哈希链列（幂等）
USE light_spring;

SET NAMES utf8mb4;

SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='sys_login_log' AND COLUMN_NAME='prev_hash');
SET @sql := IF(@col=0, 'ALTER TABLE sys_login_log ADD COLUMN prev_hash VARCHAR(64) NOT NULL DEFAULT '''' COMMENT ''上一行 SM3'' AFTER message, ADD COLUMN row_hash VARCHAR(64) NOT NULL DEFAULT '''' COMMENT ''本行 SM3'' AFTER prev_hash', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME='sys_oper_log' AND COLUMN_NAME='prev_hash');
SET @sql := IF(@col=0, 'ALTER TABLE sys_oper_log ADD COLUMN prev_hash VARCHAR(64) NOT NULL DEFAULT '''' COMMENT ''上一行 SM3'' AFTER message, ADD COLUMN row_hash VARCHAR(64) NOT NULL DEFAULT '''' COMMENT ''本行 SM3'' AFTER prev_hash', 'SELECT 1');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;
