INSERT INTO sys_config (config_key, config_value, value_type, group_name, remark, status, created_by, updated_by)
SELECT 'audit.enabled', 'true', 'bool', 'audit', '是否记录操作审计', 1, 0, 0
WHERE NOT EXISTS (SELECT 1 FROM sys_config WHERE config_key = 'audit.enabled');

INSERT INTO sys_config (config_key, config_value, value_type, group_name, remark, status, created_by, updated_by)
SELECT 'audit.login.enabled', 'true', 'bool', 'audit', '是否记录登录与退出审计', 1, 0, 0
WHERE NOT EXISTS (SELECT 1 FROM sys_config WHERE config_key = 'audit.login.enabled');

INSERT INTO sys_config (config_key, config_value, value_type, group_name, remark, status, created_by, updated_by)
SELECT 'audit.params.enabled', 'true', 'bool', 'audit', '是否记录脱敏后的请求参数', 1, 0, 0
WHERE NOT EXISTS (SELECT 1 FROM sys_config WHERE config_key = 'audit.params.enabled');

INSERT INTO sys_config (config_key, config_value, value_type, group_name, remark, status, created_by, updated_by)
SELECT 'audit.param.max_length', '2000', 'int', 'audit', '审计请求参数最大长度', 1, 0, 0
WHERE NOT EXISTS (SELECT 1 FROM sys_config WHERE config_key = 'audit.param.max_length');
