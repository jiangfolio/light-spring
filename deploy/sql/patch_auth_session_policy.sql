-- 等保二级：空闲超时 + 单账号并发会话上限（幂等补丁）
USE light_spring;

SET @sys = 0;
SET @cfg_idle_ttl = 89;
SET @cfg_max_sess = 90;

INSERT INTO sys_config (id, config_key, config_value, value_type, group_name, remark, status, created_by, updated_by)
SELECT @cfg_idle_ttl, 'auth.idle_timeout_seconds', '1800', 'int', 'auth', '会话空闲超时（秒），0 表示关闭', 1, @sys, @sys
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_config WHERE config_key = 'auth.idle_timeout_seconds');

INSERT INTO sys_config (id, config_key, config_value, value_type, group_name, remark, status, created_by, updated_by)
SELECT @cfg_max_sess, 'auth.max_concurrent_sessions', '5', 'int', 'auth', '单账号最大并发会话数，0 表示不限制', 1, @sys, @sys
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_config WHERE config_key = 'auth.max_concurrent_sessions');
