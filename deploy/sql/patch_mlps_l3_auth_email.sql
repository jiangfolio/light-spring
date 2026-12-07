-- 三级等保：用户邮箱字段 + OTP 相关动态配置（幂等）
USE light_spring;

SET NAMES utf8mb4;

-- sys_user.email
SET @col_exists := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'sys_user' AND COLUMN_NAME = 'email'
);
SET @sql := IF(@col_exists = 0,
  'ALTER TABLE sys_user ADD COLUMN email VARCHAR(128) NULL DEFAULT NULL COMMENT ''绑定邮箱'' AFTER nickname, ADD UNIQUE KEY uk_sys_user_email (email)',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- biz_user.email
SET @col_exists := (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'biz_user' AND COLUMN_NAME = 'email'
);
SET @sql := IF(@col_exists = 0,
  'ALTER TABLE biz_user ADD COLUMN email VARCHAR(128) NULL DEFAULT NULL COMMENT ''绑定邮箱'' AFTER nickname, ADD UNIQUE KEY uk_biz_user_email (email)',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- OTP / 会话绑定 / 审计只读开关
INSERT INTO sys_config (config_key, config_value, value_type, group_name, remark, status, created_by, updated_by)
SELECT 'otp.email_ttl_seconds', '300', 'int', 'otp', '邮件验证码有效期（秒）', 1, 0, 0
WHERE NOT EXISTS (SELECT 1 FROM sys_config WHERE config_key = 'otp.email_ttl_seconds');

INSERT INTO sys_config (config_key, config_value, value_type, group_name, remark, status, created_by, updated_by)
SELECT 'otp.email_length', '6', 'int', 'otp', '邮件验证码位数', 1, 0, 0
WHERE NOT EXISTS (SELECT 1 FROM sys_config WHERE config_key = 'otp.email_length');

INSERT INTO sys_config (config_key, config_value, value_type, group_name, remark, status, created_by, updated_by)
SELECT 'otp.send_interval_seconds', '60', 'int', 'otp', '同一目标发码最小间隔（秒）', 1, 0, 0
WHERE NOT EXISTS (SELECT 1 FROM sys_config WHERE config_key = 'otp.send_interval_seconds');

INSERT INTO sys_config (config_key, config_value, value_type, group_name, remark, status, created_by, updated_by)
SELECT 'auth.session_bind_ip', 'true', 'bool', 'auth', '会话是否绑定登录 IP', 1, 0, 0
WHERE NOT EXISTS (SELECT 1 FROM sys_config WHERE config_key = 'auth.session_bind_ip');

INSERT INTO sys_config (config_key, config_value, value_type, group_name, remark, status, created_by, updated_by)
SELECT 'auth.session_bind_ua', 'false', 'bool', 'auth', '会话是否绑定 User-Agent', 1, 0, 0
WHERE NOT EXISTS (SELECT 1 FROM sys_config WHERE config_key = 'auth.session_bind_ua');

INSERT INTO sys_config (config_key, config_value, value_type, group_name, remark, status, created_by, updated_by)
SELECT 'audit.read_enabled', 'true', 'bool', 'audit', '是否记录敏感只读操作审计', 1, 0, 0
WHERE NOT EXISTS (SELECT 1 FROM sys_config WHERE config_key = 'audit.read_enabled');
