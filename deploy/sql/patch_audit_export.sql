-- 等保二级：审计日志导出权限（幂等补丁）
USE light_spring;

SET @sys = 0;
SET @menu_audit_login = 53;
SET @menu_audit_oper = 56;
SET @btn_audit_login_export = 91;
SET @btn_audit_oper_export = 92;
SET @role_id = 1;

INSERT INTO sys_resources (
  id, parent_id, name, type, perm_code, path, component_path, redirect, route_name, icon,
  hidden, keep_alive, affix, sort, status, created_by, updated_by
)
SELECT @btn_audit_login_export, @menu_audit_login, '登录日志导出', 'button', 'system:audit:login_export',
       '', '', '', '', '', 1, 0, 0, 2, 1, @sys, @sys
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_resources WHERE perm_code = 'system:audit:login_export');

INSERT INTO sys_resources (
  id, parent_id, name, type, perm_code, path, component_path, redirect, route_name, icon,
  hidden, keep_alive, affix, sort, status, created_by, updated_by
)
SELECT @btn_audit_oper_export, @menu_audit_oper, '操作日志导出', 'button', 'system:audit:oper_export',
       '', '', '', '', '', 1, 0, 0, 2, 1, @sys, @sys
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_resources WHERE perm_code = 'system:audit:oper_export');

INSERT INTO rel_role_resources (role_id, resource_id, resource_type, created_by)
SELECT @role_id, r.id, r.type, @sys
FROM sys_resources r
WHERE r.perm_code IN ('system:audit:login_export', 'system:audit:oper_export')
  AND NOT EXISTS (
    SELECT 1 FROM rel_role_resources rr
    WHERE rr.role_id = @role_id AND rr.resource_id = r.id
  );
