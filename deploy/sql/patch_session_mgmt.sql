-- 增量：会话管理菜单与权限（已有库执行）
USE light_spring;

SET @dir_security = (SELECT id FROM sys_resources WHERE type = 'directory' AND path = '/security' LIMIT 1);
SET @role_id = (SELECT id FROM sys_role WHERE code = 'super_admin' LIMIT 1);
SET @sys = '';

SET @menu_session = '01a20d49-091d-7001-8000-000000000060';
SET @btn_session_page = '01a20d49-091d-7001-8000-000000000061';
SET @btn_session_stats = '01a20d49-091d-7001-8000-000000000062';
SET @btn_session_tokens = '01a20d49-091d-7001-8000-000000000063';
SET @btn_session_kick = '01a20d49-091d-7001-8000-000000000064';

-- 登录日志/操作日志 sort 后移，会话管理放 sort=2
UPDATE sys_resources
SET sort = sort + 1
WHERE parent_id = @dir_security AND type = 'menu' AND sort >= 2
  AND id NOT IN (@menu_session);

INSERT INTO sys_resources
(id, parent_id, name, type, perm_code, path, component_path, redirect, route_name, icon, hidden, keep_alive, affix, sort, status, created_by, updated_by)
VALUES
(@menu_session, @dir_security, '会话管理', 'menu', NULL, 'session', 'security/session/index', '', 'SecuritySession', 'connection', 0, 1, 0, 2, 1, @sys, @sys),
(@btn_session_page, @menu_session, '会话分页', 'button', 'system:session:page', '', '', '', '', '', 1, 0, 0, 1, 1, @sys, @sys),
(@btn_session_stats, @menu_session, '会话统计', 'button', 'system:session:stats', '', '', '', '', '', 1, 0, 0, 2, 1, @sys, @sys),
(@btn_session_tokens, @menu_session, '会话令牌', 'button', 'system:session:tokens', '', '', '', '', '', 1, 0, 0, 3, 1, @sys, @sys),
(@btn_session_kick, @menu_session, '会话强退', 'button', 'system:session:kick', '', '', '', '', '', 1, 0, 0, 4, 1, @sys, @sys)
ON DUPLICATE KEY UPDATE
  name = VALUES(name),
  perm_code = VALUES(perm_code),
  path = VALUES(path),
  component_path = VALUES(component_path),
  route_name = VALUES(route_name),
  icon = VALUES(icon),
  sort = VALUES(sort),
  status = VALUES(status),
  updated_at = CURRENT_TIMESTAMP(3);

INSERT INTO rel_role_resources (id, role_id, resource_id, resource_type, created_by)
SELECT UUID(), @role_id, r.id, r.type, @sys
FROM sys_resources r
WHERE r.id IN (@menu_session, @btn_session_page, @btn_session_stats, @btn_session_tokens, @btn_session_kick)
  AND @role_id IS NOT NULL
  AND NOT EXISTS (
    SELECT 1 FROM rel_role_resources rr
    WHERE rr.role_id = @role_id AND rr.resource_id = r.id
  );
