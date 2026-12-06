-- 增量：biz_user 门户用户模块（已有库执行）
USE light_spring;

CREATE TABLE IF NOT EXISTS biz_user (
    id                    VARCHAR(36)  NOT NULL COMMENT '主键ID',
    username              VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '登录用户名',
    password_hash         VARCHAR(100) NOT NULL DEFAULT '' COMMENT '密码哈希',
    nickname              VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '昵称',
    status                TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1启用 0停用',
    fail_count            INT          NOT NULL DEFAULT 0 COMMENT '连续登录失败次数',
    locked_until          DATETIME(3)  NULL DEFAULT NULL COMMENT '锁定截止时间',
    password_changed_at   DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '最近改密时间',
    must_change_password  TINYINT      NOT NULL DEFAULT 0 COMMENT '是否强制改密：1是 0否',
    created_by            VARCHAR(36)  NOT NULL DEFAULT '' COMMENT '创建人ID',
    updated_by            VARCHAR(36)  NOT NULL DEFAULT '' COMMENT '更新人ID',
    created_at            DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    updated_at            DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_biz_user_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='业务门户用户表';

CREATE TABLE IF NOT EXISTS biz_password_history (
    id            VARCHAR(36)  NOT NULL COMMENT '主键ID',
    user_id       VARCHAR(36)  NOT NULL COMMENT '门户用户ID',
    password_hash VARCHAR(100) NOT NULL COMMENT '历史密码哈希',
    created_at    DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    PRIMARY KEY (id),
    KEY idx_biz_pwd_hist_user (user_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='业务门户用户密码历史表';

SET @dir_system = (SELECT id FROM sys_resources WHERE type = 'directory' AND path = '/system' LIMIT 1);
SET @role_id = (SELECT id FROM sys_role WHERE code = 'super_admin' LIMIT 1);
SET @sys = '';

SET @menu_biz_user = '01a20d49-091d-7001-8000-000000000050';
SET @btn_biz_user_c  = '01a20d49-091d-7001-8000-000000000051';
SET @btn_biz_user_u  = '01a20d49-091d-7001-8000-000000000052';
SET @btn_biz_user_d  = '01a20d49-091d-7001-8000-000000000053';
SET @btn_biz_user_dt = '01a20d49-091d-7001-8000-000000000054';
SET @btn_biz_user_p  = '01a20d49-091d-7001-8000-000000000055';

-- 用户管理之后的菜单 sort +1，腾出 sort=3 给门户用户
UPDATE sys_resources
SET sort = sort + 1
WHERE parent_id = @dir_system AND type = 'menu' AND sort >= 3
  AND id NOT IN (@menu_biz_user);

INSERT INTO sys_resources
(id, parent_id, name, type, perm_code, path, component_path, redirect, route_name, icon, hidden, keep_alive, affix, sort, status, created_by, updated_by)
VALUES
(@menu_biz_user, @dir_system, '门户用户', 'menu', NULL, 'biz/user', 'biz/user/index', '', 'BizUser', 'peoples', 0, 1, 0, 3, 1, @sys, @sys),
(@btn_biz_user_c,  @menu_biz_user, '门户用户创建', 'button', 'biz:user:create', '', '', '', '', '', 1, 0, 0, 1, 1, @sys, @sys),
(@btn_biz_user_u,  @menu_biz_user, '门户用户更新', 'button', 'biz:user:update', '', '', '', '', '', 1, 0, 0, 2, 1, @sys, @sys),
(@btn_biz_user_d,  @menu_biz_user, '门户用户删除', 'button', 'biz:user:delete', '', '', '', '', '', 1, 0, 0, 3, 1, @sys, @sys),
(@btn_biz_user_dt, @menu_biz_user, '门户用户详情', 'button', 'biz:user:detail', '', '', '', '', '', 1, 0, 0, 4, 1, @sys, @sys),
(@btn_biz_user_p,  @menu_biz_user, '门户用户分页', 'button', 'biz:user:page', '', '', '', '', '', 1, 0, 0, 5, 1, @sys, @sys)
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

-- 超级管理员补绑新资源
INSERT INTO rel_role_resources (id, role_id, resource_id, resource_type, created_by)
SELECT UUID(), @role_id, r.id, r.type, @sys
FROM sys_resources r
WHERE r.id IN (@menu_biz_user, @btn_biz_user_c, @btn_biz_user_u, @btn_biz_user_d, @btn_biz_user_dt, @btn_biz_user_p)
  AND @role_id IS NOT NULL
  AND NOT EXISTS (
    SELECT 1 FROM rel_role_resources rr
    WHERE rr.role_id = @role_id AND rr.resource_id = r.id
  );
