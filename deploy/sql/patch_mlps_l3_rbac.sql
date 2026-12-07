-- 三级等保：三员角色种子 + 审计完整性/解锁按钮权限（幂等）
USE light_spring;

SET NAMES utf8mb4;

-- 按钮：用户解锁
INSERT INTO sys_resources (parent_id, name, type, perm_code, path, component_path, icon, hidden, sort, status, created_by, updated_by)
SELECT p.id, '解锁用户', 'button', 'system:user:unlock', '', '', '', 1, 90, 1, 0, 0
FROM sys_resources p
WHERE p.perm_code = 'system:user:page' AND p.type IN ('menu', 'button')
  AND NOT EXISTS (SELECT 1 FROM sys_resources WHERE perm_code = 'system:user:unlock')
LIMIT 1;

-- 若上面未插入（找不到父级），挂到用户相关菜单
INSERT INTO sys_resources (parent_id, name, type, perm_code, path, component_path, icon, hidden, sort, status, created_by, updated_by)
SELECT COALESCE((SELECT id FROM sys_resources WHERE path LIKE '%user%' AND type='menu' ORDER BY id LIMIT 1), 0),
       '解锁用户', 'button', 'system:user:unlock', '', '', '', 1, 90, 1, 0, 0
WHERE NOT EXISTS (SELECT 1 FROM sys_resources WHERE perm_code = 'system:user:unlock');

-- 按钮：审计完整性
INSERT INTO sys_resources (parent_id, name, type, perm_code, path, component_path, icon, hidden, sort, status, created_by, updated_by)
SELECT COALESCE((SELECT id FROM sys_resources WHERE perm_code = 'system:audit:login_page' LIMIT 1),
                (SELECT id FROM sys_resources WHERE type='menu' AND (path LIKE '%audit%' OR name LIKE '%审计%' OR name LIKE '%日志%') ORDER BY id LIMIT 1),
                0),
       '审计完整性', 'button', 'system:audit:integrity', '', '', '', 1, 90, 1, 0, 0
WHERE NOT EXISTS (SELECT 1 FROM sys_resources WHERE perm_code = 'system:audit:integrity');

-- 三员角色
INSERT INTO sys_role (name, code, data_scope, remark, status, created_by, updated_by)
SELECT '系统管理员', 'sys_admin', 5, '业务与组织用户管理（三员）', 1, 0, 0
WHERE NOT EXISTS (SELECT 1 FROM sys_role WHERE code = 'sys_admin');

INSERT INTO sys_role (name, code, data_scope, remark, status, created_by, updated_by)
SELECT '安全管理员', 'sec_admin', 5, '安全配置与会话管控（三员）', 1, 0, 0
WHERE NOT EXISTS (SELECT 1 FROM sys_role WHERE code = 'sec_admin');

INSERT INTO sys_role (name, code, data_scope, remark, status, created_by, updated_by)
SELECT '审计管理员', 'audit_admin', 5, '审计查询导出与完整性（三员）', 1, 0, 0
WHERE NOT EXISTS (SELECT 1 FROM sys_role WHERE code = 'audit_admin');

SET @sys_admin := (SELECT id FROM sys_role WHERE code = 'sys_admin' LIMIT 1);
SET @sec_admin := (SELECT id FROM sys_role WHERE code = 'sec_admin' LIMIT 1);
SET @audit_admin := (SELECT id FROM sys_role WHERE code = 'audit_admin' LIMIT 1);
SET @super := (SELECT id FROM sys_role WHERE code = 'super_admin' LIMIT 1);

-- 超管补绑新按钮
INSERT INTO rel_role_resources (role_id, resource_id, resource_type, created_by)
SELECT @super, r.id, r.type, 0 FROM sys_resources r
WHERE r.perm_code IN ('system:user:unlock', 'system:audit:integrity')
  AND @super IS NOT NULL
  AND NOT EXISTS (
    SELECT 1 FROM rel_role_resources rr WHERE rr.role_id = @super AND rr.resource_id = r.id
  );

-- audit_admin：审计相关
INSERT INTO rel_role_resources (role_id, resource_id, resource_type, created_by)
SELECT @audit_admin, r.id, r.type, 0 FROM sys_resources r
WHERE @audit_admin IS NOT NULL
  AND (r.perm_code LIKE 'system:audit:%' OR r.name LIKE '%审计%' OR r.name LIKE '%日志%')
  AND NOT EXISTS (
    SELECT 1 FROM rel_role_resources rr WHERE rr.role_id = @audit_admin AND rr.resource_id = r.id
  );

-- sec_admin：安全配置、会话、解锁
INSERT INTO rel_role_resources (role_id, resource_id, resource_type, created_by)
SELECT @sec_admin, r.id, r.type, 0 FROM sys_resources r
WHERE @sec_admin IS NOT NULL
  AND (
    r.perm_code LIKE 'system:security_config:%'
    OR r.perm_code LIKE 'system:session:%'
    OR r.perm_code = 'system:user:unlock'
    OR r.perm_code LIKE 'system:config:%'
  )
  AND NOT EXISTS (
    SELECT 1 FROM rel_role_resources rr WHERE rr.role_id = @sec_admin AND rr.resource_id = r.id
  );

-- sys_admin：组织/用户/角色/资源/字典/通知/biz 用户等
INSERT INTO rel_role_resources (role_id, resource_id, resource_type, created_by)
SELECT @sys_admin, r.id, r.type, 0 FROM sys_resources r
WHERE @sys_admin IS NOT NULL
  AND (
    r.perm_code LIKE 'system:org:%'
    OR r.perm_code LIKE 'system:user:%'
    OR r.perm_code LIKE 'system:role:%'
    OR r.perm_code LIKE 'system:resource:%'
    OR r.perm_code LIKE 'system:dict:%'
    OR r.perm_code LIKE 'system:notice:%'
    OR r.perm_code LIKE 'biz:user:%'
    OR r.perm_code LIKE 'system:shortcut:%'
  )
  AND r.perm_code <> 'system:user:unlock'
  AND NOT EXISTS (
    SELECT 1 FROM rel_role_resources rr WHERE rr.role_id = @sys_admin AND rr.resource_id = r.id
  );
