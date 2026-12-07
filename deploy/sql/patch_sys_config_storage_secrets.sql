-- 存储 Local.Root / S3 密钥迁入 sys_config（幂等）
USE light_spring;

SET NAMES utf8mb4;

INSERT INTO sys_config (config_key, config_value, value_type, group_name, remark, status, created_by, updated_by)
SELECT 'storage.local.root', './data/storage', 'string', 'storage', '本地存储根目录', 1, 0, 0
WHERE NOT EXISTS (SELECT 1 FROM sys_config WHERE config_key = 'storage.local.root');

INSERT INTO sys_config (config_key, config_value, value_type, group_name, remark, status, created_by, updated_by)
SELECT 'storage.s3.access_key', '', 'string', 'storage', 'S3 AccessKey', 1, 0, 0
WHERE NOT EXISTS (SELECT 1 FROM sys_config WHERE config_key = 'storage.s3.access_key');

INSERT INTO sys_config (config_key, config_value, value_type, group_name, remark, status, created_by, updated_by)
SELECT 'storage.s3.secret_key', '', 'string', 'storage', 'S3 SecretKey', 1, 0, 0
WHERE NOT EXISTS (SELECT 1 FROM sys_config WHERE config_key = 'storage.s3.secret_key');
