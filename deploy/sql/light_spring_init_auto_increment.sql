-- light_spring 初始化脚本（BIGINT UNSIGNED AUTO_INCREMENT 主键）
-- 空引用约定：根节点/缺省外键为 0
CREATE DATABASE IF NOT EXISTS light_spring DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE light_spring;

DROP TABLE IF EXISTS sys_job_log;
DROP TABLE IF EXISTS sys_job;
DROP TABLE IF EXISTS sys_audit_outbox;
DROP TABLE IF EXISTS sys_oper_log;
DROP TABLE IF EXISTS sys_login_log;
DROP TABLE IF EXISTS sys_password_history;
DROP TABLE IF EXISTS biz_password_history;
DROP TABLE IF EXISTS sys_user_shortcut;
DROP TABLE IF EXISTS sys_file_upload;
DROP TABLE IF EXISTS biz_file_upload;
DROP TABLE IF EXISTS sys_file;
DROP TABLE IF EXISTS biz_file;
DROP TABLE IF EXISTS sys_notice;
DROP TABLE IF EXISTS sys_dict;
DROP TABLE IF EXISTS sys_config;
DROP TABLE IF EXISTS rel_role_orgs;
DROP TABLE IF EXISTS rel_role_resources;
DROP TABLE IF EXISTS rel_user_role;
DROP TABLE IF EXISTS sys_resources;
DROP TABLE IF EXISTS sys_role;
DROP TABLE IF EXISTS sys_user;
DROP TABLE IF EXISTS biz_user;
DROP TABLE IF EXISTS sys_org;

CREATE TABLE sys_org (
    id          BIGINT UNSIGNED       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    parent_id   BIGINT UNSIGNED       NOT NULL DEFAULT 0 COMMENT '父组织ID',
    name        VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '组织名称',
    code        VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '组织编码',
    sort        INT          NOT NULL DEFAULT 0 COMMENT '排序',
    status      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1启用 0停用',
    created_by  BIGINT UNSIGNED       NOT NULL DEFAULT 0 COMMENT '创建人ID',
    updated_by  BIGINT UNSIGNED       NOT NULL DEFAULT 0 COMMENT '更新人ID',
    created_at  DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    updated_at  DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
    deleted     TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '逻辑删除标记：0未删除 1已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_org_code (code),
    KEY idx_sys_org_parent (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统组织表';

CREATE TABLE sys_user (
    id                    BIGINT UNSIGNED       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    org_id                BIGINT UNSIGNED       NOT NULL DEFAULT 0 COMMENT '所属组织ID',
    username              VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '登录用户名',
    password_hash         VARCHAR(100) NOT NULL DEFAULT '' COMMENT '密码哈希',
    nickname              VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '昵称',
    avatar                VARCHAR(512) NOT NULL DEFAULT '' COMMENT '头像 object_key',
    email                 VARCHAR(128) NULL DEFAULT NULL COMMENT '绑定邮箱',
    status                TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1启用 0停用',
    fail_count            INT          NOT NULL DEFAULT 0 COMMENT '连续登录失败次数',
    locked_until          DATETIME(3)  NULL DEFAULT NULL COMMENT '锁定截止时间',
    password_changed_at   DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '最近改密时间',
    must_change_password  TINYINT      NOT NULL DEFAULT 0 COMMENT '是否强制改密：1是 0否',
    auth_version          BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '认证代际（改密/停用递增以吊销旧会话）',
    created_by            BIGINT UNSIGNED       NOT NULL DEFAULT 0 COMMENT '创建人ID',
    updated_by            BIGINT UNSIGNED       NOT NULL DEFAULT 0 COMMENT '更新人ID',
    created_at            DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    updated_at            DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
    deleted     TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '逻辑删除标记：0未删除 1已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_user_username (username),
    UNIQUE KEY uk_sys_user_email (email),
    KEY idx_sys_user_org (org_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

CREATE TABLE sys_role (
    id         BIGINT UNSIGNED       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    name       VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '角色名称',
    code       VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '角色编码',
    data_scope TINYINT      NOT NULL DEFAULT 5 COMMENT '数据范围：1本人 2本部门 3本部门及以下 4指定部门 5全局',
    remark     VARCHAR(255) NOT NULL DEFAULT '' COMMENT '备注',
    status     TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1启用 0停用',
    created_by BIGINT UNSIGNED       NOT NULL DEFAULT 0 COMMENT '创建人ID',
    updated_by BIGINT UNSIGNED       NOT NULL DEFAULT 0 COMMENT '更新人ID',
    created_at DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    updated_at DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
    deleted     TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '逻辑删除标记：0未删除 1已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_role_code (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统角色表';

CREATE TABLE sys_resources (
    id             BIGINT UNSIGNED       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    parent_id      BIGINT UNSIGNED       NOT NULL DEFAULT 0 COMMENT '父资源ID',
    name           VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '资源名称/侧栏标题',
    type           VARCHAR(16)  NOT NULL DEFAULT '' COMMENT '类型：directory/menu/button',
    perm_code      VARCHAR(128) NULL DEFAULT NULL COMMENT '权限码',
    path           VARCHAR(255) NOT NULL DEFAULT '' COMMENT 'Vue路由path',
    component_path VARCHAR(255) NOT NULL DEFAULT '' COMMENT 'Vue组件路径',
    redirect       VARCHAR(255) NOT NULL DEFAULT '' COMMENT '目录重定向',
    route_name     VARCHAR(64)  NOT NULL DEFAULT '' COMMENT 'Vue Router name',
    icon           VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '菜单图标',
    hidden         TINYINT      NOT NULL DEFAULT 0 COMMENT '是否隐藏',
    keep_alive     TINYINT      NOT NULL DEFAULT 0 COMMENT '是否缓存',
    affix          TINYINT      NOT NULL DEFAULT 0 COMMENT '是否固钉',
    sort           INT          NOT NULL DEFAULT 0 COMMENT '排序',
    status         TINYINT      NOT NULL DEFAULT 1 COMMENT '状态',
    created_by     BIGINT UNSIGNED       NOT NULL DEFAULT 0 COMMENT '创建人ID',
    updated_by     BIGINT UNSIGNED       NOT NULL DEFAULT 0 COMMENT '更新人ID',
    created_at     DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    updated_at     DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
    deleted     TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '逻辑删除标记：0未删除 1已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_resources_perm_code (perm_code),
    KEY idx_sys_resources_parent (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统资源表';

CREATE TABLE rel_user_role (
    id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    user_id    BIGINT UNSIGNED NOT NULL COMMENT '用户ID',
    role_id    BIGINT UNSIGNED NOT NULL COMMENT '角色ID',
    created_by BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '创建人ID',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_rel_user_role (user_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

CREATE TABLE rel_role_resources (
    id            BIGINT UNSIGNED       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    role_id       BIGINT UNSIGNED       NOT NULL COMMENT '角色ID',
    resource_id   BIGINT UNSIGNED       NOT NULL COMMENT '资源ID',
    resource_type VARCHAR(16)  NOT NULL DEFAULT '' COMMENT '资源类型：directory/menu/button，后续可扩展业务类型',
    created_by    BIGINT UNSIGNED       NOT NULL DEFAULT 0 COMMENT '创建人ID',
    created_at    DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_rel_role_resources (role_id, resource_id),
    KEY idx_rel_role_res_type (role_id, resource_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色资源关联表';

CREATE TABLE rel_role_orgs (
    id         BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    role_id    BIGINT UNSIGNED NOT NULL COMMENT '角色ID',
    org_id     BIGINT UNSIGNED NOT NULL COMMENT '组织ID',
    created_by BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '创建人ID',
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_rel_role_orgs (role_id, org_id),
    KEY idx_rel_role_orgs_org (org_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色指定部门关联表';

CREATE TABLE sys_config (
    id           BIGINT UNSIGNED       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    config_key   VARCHAR(128) NOT NULL COMMENT '配置键',
    config_value VARCHAR(512) NOT NULL DEFAULT '' COMMENT '配置值',
    value_type   VARCHAR(16)  NOT NULL DEFAULT 'string' COMMENT '值类型：string/int/bool/json',
    group_name   VARCHAR(32)  NOT NULL DEFAULT '' COMMENT '分组：auth/captcha',
    remark       VARCHAR(255) NOT NULL DEFAULT '' COMMENT '备注',
    status       TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1启用 0停用',
    created_by   BIGINT UNSIGNED       NOT NULL DEFAULT 0 COMMENT '创建人ID',
    updated_by   BIGINT UNSIGNED       NOT NULL DEFAULT 0 COMMENT '更新人ID',
    created_at   DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    updated_at   DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
    deleted     TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '逻辑删除标记：0未删除 1已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_config_key (config_key),
    KEY idx_sys_config_group (group_name, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统动态配置表';

CREATE TABLE sys_dict (
    id         BIGINT UNSIGNED       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    parent_id  BIGINT UNSIGNED       NOT NULL DEFAULT 0 COMMENT '父ID：0为字典类型，否则为类型ID',
    dict_code  VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '字典编码；类型唯一，项冗余父编码',
    label      VARCHAR(128) NOT NULL DEFAULT '' COMMENT '类型名称或项标签',
    value      VARCHAR(128) NOT NULL DEFAULT '' COMMENT '类型固定空串；项取值',
    sort       INT          NOT NULL DEFAULT 0 COMMENT '排序',
    status     TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1启用 0停用',
    remark     VARCHAR(255) NOT NULL DEFAULT '' COMMENT '备注',
    created_by BIGINT UNSIGNED       NOT NULL DEFAULT 0 COMMENT '创建人ID',
    updated_by BIGINT UNSIGNED       NOT NULL DEFAULT 0 COMMENT '更新人ID',
    created_at DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    updated_at DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
    deleted     TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '逻辑删除标记：0未删除 1已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_dict_code_value (dict_code, value),
    KEY idx_sys_dict_parent (parent_id),
    KEY idx_sys_dict_code (dict_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统字典（类型与项同表）';

CREATE TABLE sys_notice (
    id         BIGINT UNSIGNED       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    title      VARCHAR(200) NOT NULL DEFAULT '' COMMENT '标题',
    content    TEXT         NOT NULL COMMENT '正文',
    type       TINYINT      NOT NULL DEFAULT 1 COMMENT '类型：1通知 2公告',
    status     TINYINT      NOT NULL DEFAULT 0 COMMENT '状态：0草稿 1已发布',
    side       VARCHAR(16)  NOT NULL DEFAULT 'admin' COMMENT '端侧：admin|portal',
    sort       INT          NOT NULL DEFAULT 0 COMMENT '排序',
    publish_at DATETIME(3)  NULL COMMENT '发布时间',
    remark     VARCHAR(255) NOT NULL DEFAULT '' COMMENT '备注',
    created_by BIGINT UNSIGNED       NOT NULL DEFAULT 0 COMMENT '创建人ID',
    updated_by BIGINT UNSIGNED       NOT NULL DEFAULT 0 COMMENT '更新人ID',
    created_at DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    updated_at DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
    deleted     TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '逻辑删除标记：0未删除 1已删除',
    PRIMARY KEY (id),
    KEY idx_sys_notice_side_status_publish (side, status, publish_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知公告';

CREATE TABLE sys_file (
    id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    object_key      VARCHAR(512)    NOT NULL DEFAULT '' COMMENT '对象存储键（非URL）',
    original_name   VARCHAR(255)    NOT NULL DEFAULT '' COMMENT '原始文件名',
    content_type    VARCHAR(128)    NOT NULL DEFAULT '' COMMENT 'Content-Type',
    size_bytes      BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '对象大小（字节）',
    merkle_sha256   CHAR(64)        NOT NULL DEFAULT '' COMMENT '分片 Merkle SHA-256',
    chunk_count     INT             NOT NULL DEFAULT 0 COMMENT '分片数',
    provider        VARCHAR(16)     NOT NULL DEFAULT '' COMMENT '存储驱动快照：local|s3',
    access_mode     VARCHAR(16)     NOT NULL DEFAULT 'private' COMMENT '访问模式快照：private|public',
    biz_type        VARCHAR(64)     NOT NULL DEFAULT '' COMMENT '业务类型',
    biz_id          BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '业务关联ID',
    created_by      BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '创建人（sys_user）',
    updated_by      BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '更新人',
    created_at      DATETIME(3)     NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    updated_at      DATETIME(3)     NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
    deleted     TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '逻辑删除标记：0未删除 1已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_file_object_key (object_key),
    KEY idx_sys_file_created_by (created_by),
    KEY idx_sys_file_biz (biz_type, biz_id),
    KEY idx_sys_file_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统文件元数据';

CREATE TABLE biz_file (
    id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    object_key      VARCHAR(512)    NOT NULL DEFAULT '' COMMENT '对象存储键（非URL）',
    original_name   VARCHAR(255)    NOT NULL DEFAULT '' COMMENT '原始文件名',
    content_type    VARCHAR(128)    NOT NULL DEFAULT '' COMMENT 'Content-Type',
    size_bytes      BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '对象大小（字节）',
    merkle_sha256   CHAR(64)        NOT NULL DEFAULT '' COMMENT '分片 Merkle SHA-256',
    chunk_count     INT             NOT NULL DEFAULT 0 COMMENT '分片数',
    provider        VARCHAR(16)     NOT NULL DEFAULT '' COMMENT '存储驱动快照：local|s3',
    access_mode     VARCHAR(16)     NOT NULL DEFAULT 'private' COMMENT '访问模式快照：private|public',
    biz_type        VARCHAR(64)     NOT NULL DEFAULT '' COMMENT '业务类型',
    biz_id          BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '业务关联ID',
    created_by      BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '创建人（biz_user）',
    updated_by      BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '更新人',
    created_at      DATETIME(3)     NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    updated_at      DATETIME(3)     NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
    deleted     TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '逻辑删除标记：0未删除 1已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_biz_file_object_key (object_key),
    KEY idx_biz_file_created_by (created_by),
    KEY idx_biz_file_biz (biz_type, biz_id),
    KEY idx_biz_file_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门户文件元数据';

CREATE TABLE sys_file_upload (
    id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    upload_id       VARCHAR(128)    NOT NULL DEFAULT '' COMMENT '存储层上传会话ID',
    object_key      VARCHAR(512)    NOT NULL DEFAULT '' COMMENT '对象存储键',
    original_name   VARCHAR(255)    NOT NULL DEFAULT '' COMMENT '原始文件名',
    content_type    VARCHAR(128)    NOT NULL DEFAULT '' COMMENT 'Content-Type',
    biz_type        VARCHAR(64)     NOT NULL DEFAULT '' COMMENT '业务类型',
    biz_id          BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '业务关联ID',
    status          TINYINT         NOT NULL DEFAULT 0 COMMENT '0上传中 1已完成 2已中止',
    expire_at       DATETIME(3)     NOT NULL COMMENT '会话过期时间',
    created_by      BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '创建人（sys_user）',
    created_at      DATETIME(3)     NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    updated_at      DATETIME(3)     NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
    deleted     TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '逻辑删除标记：0未删除 1已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_file_upload_id (upload_id),
    KEY idx_sys_file_upload_owner (created_by, status),
    KEY idx_sys_file_upload_expire (expire_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统文件上传会话';

CREATE TABLE biz_file_upload (
    id              BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    upload_id       VARCHAR(128)    NOT NULL DEFAULT '' COMMENT '存储层上传会话ID',
    object_key      VARCHAR(512)    NOT NULL DEFAULT '' COMMENT '对象存储键',
    original_name   VARCHAR(255)    NOT NULL DEFAULT '' COMMENT '原始文件名',
    content_type    VARCHAR(128)    NOT NULL DEFAULT '' COMMENT 'Content-Type',
    biz_type        VARCHAR(64)     NOT NULL DEFAULT '' COMMENT '业务类型',
    biz_id          BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '业务关联ID',
    status          TINYINT         NOT NULL DEFAULT 0 COMMENT '0上传中 1已完成 2已中止',
    expire_at       DATETIME(3)     NOT NULL COMMENT '会话过期时间',
    created_by      BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '创建人（biz_user）',
    created_at      DATETIME(3)     NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    updated_at      DATETIME(3)     NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
    deleted     TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '逻辑删除标记：0未删除 1已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_biz_file_upload_id (upload_id),
    KEY idx_biz_file_upload_owner (created_by, status),
    KEY idx_biz_file_upload_expire (expire_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门户文件上传会话';

CREATE TABLE sys_user_shortcut (
    id          BIGINT UNSIGNED       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    user_id     BIGINT UNSIGNED       NOT NULL DEFAULT 0 COMMENT '所属用户ID',
    resource_id BIGINT UNSIGNED       NOT NULL DEFAULT 0 COMMENT '菜单资源ID（名称/路径/图标跟资源走）',
    sort        INT          NOT NULL DEFAULT 0 COMMENT '排序',
    created_by  BIGINT UNSIGNED       NOT NULL DEFAULT 0 COMMENT '创建人ID',
    updated_by  BIGINT UNSIGNED       NOT NULL DEFAULT 0 COMMENT '更新人ID',
    created_at  DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    updated_at  DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
    deleted     TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '逻辑删除标记：0未删除 1已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_shortcut_resource (user_id, resource_id),
    KEY idx_user_shortcut_user_sort (user_id, sort)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户工作台快捷入口';

CREATE TABLE biz_user (
    id                    BIGINT UNSIGNED       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    username              VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '登录用户名',
    password_hash         VARCHAR(100) NOT NULL DEFAULT '' COMMENT '密码哈希',
    nickname              VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '昵称',
    avatar                VARCHAR(512) NOT NULL DEFAULT '' COMMENT '头像 object_key',
    email                 VARCHAR(128) NULL DEFAULT NULL COMMENT '绑定邮箱',
    status                TINYINT      NOT NULL DEFAULT 1 COMMENT '状态：1启用 0停用',
    fail_count            INT          NOT NULL DEFAULT 0 COMMENT '连续登录失败次数',
    locked_until          DATETIME(3)  NULL DEFAULT NULL COMMENT '锁定截止时间',
    password_changed_at   DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '最近改密时间',
    must_change_password  TINYINT      NOT NULL DEFAULT 0 COMMENT '是否强制改密：1是 0否',
    auth_version          BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '认证代际（改密/停用递增以吊销旧会话）',
    created_by            BIGINT UNSIGNED       NOT NULL DEFAULT 0 COMMENT '创建人ID',
    updated_by            BIGINT UNSIGNED       NOT NULL DEFAULT 0 COMMENT '更新人ID',
    created_at            DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    updated_at            DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
    deleted     TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '逻辑删除标记：0未删除 1已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_biz_user_username (username),
    UNIQUE KEY uk_biz_user_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='业务门户用户表';

CREATE TABLE biz_password_history (
    id            BIGINT UNSIGNED       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    user_id       BIGINT UNSIGNED       NOT NULL DEFAULT 0 COMMENT '门户用户ID',
    password_hash VARCHAR(100) NOT NULL COMMENT '历史密码哈希',
    created_at    DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    deleted     TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '逻辑删除标记：0未删除 1已删除',
    PRIMARY KEY (id),
    KEY idx_biz_pwd_hist_user (user_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='业务门户用户密码历史表';

CREATE TABLE sys_password_history (
    id            BIGINT UNSIGNED       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    user_id       BIGINT UNSIGNED       NOT NULL DEFAULT 0 COMMENT '用户ID',
    password_hash VARCHAR(100) NOT NULL COMMENT '历史密码哈希',
    created_at    DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    deleted     TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '逻辑删除标记：0未删除 1已删除',
    PRIMARY KEY (id),
    KEY idx_pwd_hist_user (user_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='密码历史表';

CREATE TABLE sys_login_log (
    id         BIGINT UNSIGNED       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    user_id    BIGINT UNSIGNED       NOT NULL DEFAULT 0 COMMENT '用户ID，失败时可能为0',
    username   VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '登录用户名',
    ip         VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '客户端IP',
    user_agent VARCHAR(255) NOT NULL DEFAULT '' COMMENT 'User-Agent',
    result     VARCHAR(16)  NOT NULL DEFAULT '' COMMENT '结果：success/fail/locked/logout',
    message    VARCHAR(255) NOT NULL DEFAULT '' COMMENT '说明',
    prev_hash  VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '上一行 SM3',
    row_hash   VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '本行 SM3',
    hash_version TINYINT     NOT NULL DEFAULT 0 COMMENT '哈希算法版本：0/1=|拼接 2=长度前缀',
    created_at DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    deleted     TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '逻辑删除标记：0未删除 1已删除',
    PRIMARY KEY (id),
    KEY idx_login_log_time (created_at),
    KEY idx_login_log_user (username, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录审计日志';

CREATE TABLE sys_oper_log (
    id          BIGINT UNSIGNED       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    user_id     BIGINT UNSIGNED       NOT NULL DEFAULT 0 COMMENT '操作人ID',
    username    VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '操作人用户名',
    module      VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '模块',
    action      VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '动作',
    method      VARCHAR(16)  NOT NULL DEFAULT '' COMMENT 'HTTP方法',
    path        VARCHAR(255) NOT NULL DEFAULT '' COMMENT '请求路径',
    req_body    VARCHAR(2000) NOT NULL DEFAULT '' COMMENT '请求摘要（已脱敏）',
    ip          VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '客户端IP',
    latency_ms  INT          NOT NULL DEFAULT 0 COMMENT '耗时毫秒',
    result      VARCHAR(16)  NOT NULL DEFAULT '' COMMENT '结果：success/fail',
    message     VARCHAR(512) NOT NULL DEFAULT '' COMMENT '说明（可读摘要）',
    prev_hash   VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '上一行 SM3',
    row_hash    VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '本行 SM3',
    hash_version TINYINT     NOT NULL DEFAULT 0 COMMENT '哈希算法版本：0/1=|拼接 2=长度前缀',
    created_at  DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    deleted     TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '逻辑删除标记：0未删除 1已删除',
    PRIMARY KEY (id),
    KEY idx_oper_log_time (created_at),
    KEY idx_oper_log_user (user_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作审计日志';

CREATE TABLE sys_audit_outbox (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    user_id       BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '操作人ID',
    username      VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '操作人用户名',
    module        VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '模块',
    action        VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '动作',
    method        VARCHAR(16)  NOT NULL DEFAULT '' COMMENT 'HTTP方法',
    path          VARCHAR(255) NOT NULL DEFAULT '' COMMENT '请求路径',
    req_body      VARCHAR(2000) NOT NULL DEFAULT '' COMMENT '请求摘要（已脱敏）',
    ip            VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '客户端IP',
    latency_ms    BIGINT       NOT NULL DEFAULT 0 COMMENT '耗时毫秒',
    result        VARCHAR(16)  NOT NULL DEFAULT '' COMMENT '结果：success/fail',
    message       VARCHAR(512) NOT NULL DEFAULT '' COMMENT '说明',
    finalized     TINYINT      NOT NULL DEFAULT 0 COMMENT '是否已回填结果',
    status        TINYINT      NOT NULL DEFAULT 0 COMMENT '0待处理 1处理中 2失败',
    attempts      INT          NOT NULL DEFAULT 0 COMMENT '已尝试次数',
    next_retry_at DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '下次重试时间',
    locked_until  DATETIME(3)  NULL COMMENT '处理租约到期',
    last_error    VARCHAR(512) NOT NULL DEFAULT '' COMMENT '最近错误',
    created_at    DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    updated_at    DATETIME(3)  NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
    deleted     TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '逻辑删除标记：0未删除 1已删除',
    PRIMARY KEY (id),
    KEY idx_outbox_scan (status, next_retry_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作审计异步外箱';

CREATE TABLE sys_job (
    id               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    code             VARCHAR(64)     NOT NULL DEFAULT '' COMMENT '任务编码（唯一）',
    name             VARCHAR(64)     NOT NULL DEFAULT '' COMMENT '任务名称',
    handler_code     VARCHAR(64)     NOT NULL DEFAULT '' COMMENT '执行器编码（须为已注册 Bean）',
    cron_expression  VARCHAR(64)     NOT NULL DEFAULT '' COMMENT 'Cron 表达式',
    job_status       VARCHAR(16)     NOT NULL DEFAULT 'stopped' COMMENT '状态：stopped|running',
    ext_json         VARCHAR(2000)   NOT NULL DEFAULT '' COMMENT '扩展参数 JSON',
    created_by       BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '创建人ID',
    updated_by       BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '更新人ID',
    created_at       DATETIME(3)     NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    updated_at       DATETIME(3)     NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3) COMMENT '更新时间',
    deleted     TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '逻辑删除标记：0未删除 1已删除',
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_job_code (code),
    KEY idx_sys_job_status (job_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='定时任务';

CREATE TABLE sys_job_log (
    id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    job_id        BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '任务ID',
    job_code      VARCHAR(64)     NOT NULL DEFAULT '' COMMENT '任务编码快照',
    trigger_type  VARCHAR(16)     NOT NULL DEFAULT '' COMMENT '触发类型：cron|manual',
    start_at      DATETIME(3)     NOT NULL COMMENT '开始时间',
    end_at        DATETIME(3)     NULL COMMENT '结束时间',
    run_status    VARCHAR(16)     NOT NULL DEFAULT '' COMMENT '结果：success|fail',
    error_msg     VARCHAR(500)    NOT NULL DEFAULT '' COMMENT '失败摘要',
    created_at    DATETIME(3)     NOT NULL DEFAULT CURRENT_TIMESTAMP(3) COMMENT '创建时间',
    deleted     TINYINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '逻辑删除标记：0未删除 1已删除',
    PRIMARY KEY (id),
    KEY idx_sys_job_log_job (job_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='定时任务执行日志';


SET @org_id = 1;
SET @user_id = 1;
SET @role_id = 1;
SET @sys = 0;
SET @dir_access = 224;
SET @dir_system = 10;
SET @dir_ops = 12;
SET @dir_security = 11;
SET @btn_security_config_p = 13;
SET @btn_security_config_u = 14;
SET @menu_org = 15;
SET @menu_user = 16;
SET @menu_biz_user = 17;
SET @menu_role = 18;
SET @menu_res = 19;
SET @btn_biz_user_c = 20;
SET @btn_biz_user_u = 21;
SET @btn_biz_user_d = 22;
SET @btn_biz_user_dt = 23;
SET @btn_biz_user_p = 24;
SET @btn_org_c = 25;
SET @btn_org_u = 26;
SET @btn_org_d = 27;
SET @btn_org_dt = 28;
SET @btn_org_p = 29;
SET @btn_org_t = 30;
SET @btn_user_c = 31;
SET @btn_user_u = 32;
SET @btn_user_d = 33;
SET @btn_user_dt = 34;
SET @btn_user_p = 35;
SET @btn_user_br = 36;
SET @btn_user_ur = 37;
SET @btn_user_rs = 38;
SET @btn_user_unlock = 236;
SET @btn_audit_integrity = 237;
SET @btn_role_c = 39;
SET @btn_role_u = 40;
SET @btn_role_d = 41;
SET @btn_role_dt = 42;
SET @btn_role_p = 43;
SET @btn_role_br = 44;
SET @btn_role_ur = 45;
SET @btn_res_c = 46;
SET @btn_res_u = 47;
SET @btn_res_d = 48;
SET @btn_res_dt = 49;
SET @btn_res_p = 50;
SET @btn_res_l = 51;
SET @btn_res_t = 52;
SET @menu_audit_login = 53;
SET @btn_audit_login = 54;
SET @btn_audit_oper = 55;
SET @menu_audit_oper = 56;
SET @btn_audit_login_export = 91;
SET @btn_audit_oper_export = 92;
SET @menu_session = 57;
SET @btn_session_page = 58;
SET @btn_session_stats = 59;
SET @btn_session_tokens = 60;
SET @btn_session_kick = 61;
SET @menu_config = 62;
SET @btn_config_p = 63;
SET @btn_config_dt = 64;
SET @btn_config_u = 65;
SET @menu_dict = 66;
SET @btn_dict_c = 67;
SET @btn_dict_u = 68;
SET @btn_dict_d = 69;
SET @btn_dict_dt = 70;
SET @btn_dict_p = 71;
SET @menu_notice = 72;
SET @btn_notice_c = 73;
SET @btn_notice_u = 74;
SET @btn_notice_d = 75;
SET @btn_notice_dt = 76;
SET @btn_notice_p = 77;
SET @notice_welcome = 78;
SET @notice_maintain = 79;
SET @cfg_token_ttl = 80;
SET @cfg_max_fail = 81;
SET @cfg_lock_min = 82;
SET @cfg_pwd_min = 83;
SET @cfg_pwd_expire = 84;
SET @cfg_pwd_hist = 85;
SET @cfg_cap_ttl = 86;
SET @cfg_cap_len = 87;
SET @cfg_pwd_complex = 88;
SET @cfg_idle_ttl = 89;
SET @cfg_max_sess = 90;
SET @cfg_otp_ttl = 91;
SET @cfg_otp_len = 92;
SET @cfg_otp_interval = 93;
SET @cfg_bind_ip = 94;
SET @cfg_bind_ua = 95;
SET @cfg_audit_read = 96;
SET @cfg_audit_enabled = 97;
SET @cfg_audit_login = 98;
SET @cfg_audit_params = 99;
SET @cfg_audit_max_len = 100;
SET @menu_file = 230;
SET @btn_file_upload = 231;
SET @btn_file_page = 232;
SET @btn_file_detail = 233;
SET @btn_file_delete = 234;
SET @btn_file_download_url = 235;
SET @cfg_rl_period = 201;
SET @cfg_rl_b_login = 202;
SET @cfg_rl_b_captcha = 203;
SET @cfg_rl_b_pubkey = 204;
SET @cfg_rl_c_login = 205;
SET @cfg_rl_c_captcha = 206;
SET @cfg_rl_c_pubkey = 207;
SET @cfg_st_provider = 208;
SET @cfg_st_access = 209;
SET @cfg_st_public_url = 210;
SET @cfg_st_chunk = 211;
SET @cfg_st_max_obj = 212;
SET @cfg_st_upload_exp = 213;
SET @cfg_st_full_hash = 214;
SET @cfg_st_s3_ep = 215;
SET @cfg_st_s3_region = 216;
SET @cfg_st_s3_bucket = 217;
SET @cfg_st_s3_path = 218;
SET @cfg_st_s3_presign = 219;
SET @cfg_st_local_root = 220;
SET @cfg_st_s3_ak = 221;
SET @cfg_st_s3_sk = 222;
SET @cfg_st_allowed_ext = 223;
SET @rel_ur = 89;
SET @menu_job = 240;
SET @btn_job_page = 241;
SET @btn_job_detail = 242;
SET @btn_job_create = 243;
SET @btn_job_update = 244;
SET @btn_job_delete = 245;
SET @btn_job_start = 246;
SET @btn_job_stop = 247;
SET @btn_job_run = 248;
SET @btn_job_options = 249;
SET @btn_job_log_page = 250;
SET @menu_monitor = 251;
SET @btn_monitor_server = 252;
SET @btn_monitor_network = 253;
SET @cfg_mail_mode = 254;
SET @cfg_mail_host = 255;
SET @cfg_mail_port = 256;
SET @cfg_mail_username = 257;
SET @cfg_mail_password = 258;
SET @cfg_mail_from = 259;
SET @cfg_mail_ssl = 260;
SET @job_upload_gc = 1;

INSERT INTO sys_org (id, parent_id, name, code, sort, status, created_by, updated_by) VALUES
(@org_id, 0, '默认组织', 'default', 0, 1, @sys, @sys);

INSERT INTO sys_user (id, org_id, username, password_hash, nickname, status, fail_count, locked_until, password_changed_at, must_change_password, created_by, updated_by) VALUES
(@user_id, @org_id, 'superadmin', '$2a$10$h82iSyCZiOwJV9EbIq5awOd3zdB6WGMR8MHfgtzQoBTIpxymvz6zK', '超级管理员', 1, 0, NULL, NOW(3), 0, @sys, @sys);

INSERT INTO sys_role (id, name, code, data_scope, remark, status, created_by, updated_by) VALUES
(@role_id, '超级管理员', 'super_admin', 5, '拥有全部权限', 1, @sys, @sys),
(2, '系统管理员', 'sys_admin', 5, '业务与组织用户管理（三员）', 1, @sys, @sys),
(3, '安全管理员', 'sec_admin', 5, '安全配置与会话管控（三员）', 1, @sys, @sys),
(4, '审计管理员', 'audit_admin', 5, '审计查询导出与完整性（三员）', 1, @sys, @sys);

INSERT INTO sys_resources
(id, parent_id, name, type, perm_code, path, component_path, redirect, route_name, icon, hidden, keep_alive, affix, sort, status, created_by, updated_by)
VALUES
(@dir_access, 0, '组织权限', 'directory', NULL, '/access', '', '/access/org', 'Access', 'permissions', 0, 0, 0, 1, 1, @sys, @sys),
(@dir_system, 0, '系统管理', 'directory', NULL, '/system', '', '/system/config', 'System', 'setting-two', 0, 0, 0, 2, 1, @sys, @sys),
(@dir_ops, 0, '运维管理', 'directory', NULL, '/ops', '', '/ops/file', 'Ops', 'server', 0, 0, 0, 3, 1, @sys, @sys),
(@dir_security, 0, '安全审计', 'directory', NULL, '/security', '', '/security/session', 'Security', 'protect', 0, 0, 0, 4, 1, @sys, @sys),
(@menu_org, @dir_access, '组织管理', 'menu', NULL, 'org', 'org/index', '', 'SystemOrg', 'building-one', 0, 1, 0, 1, 1, @sys, @sys),
(@menu_user, @dir_access, '用户管理', 'menu', NULL, 'user', 'user/index', '', 'SystemUser', 'user', 0, 1, 0, 2, 1, @sys, @sys),
(@menu_biz_user, @dir_access, '门户用户', 'menu', NULL, 'biz/user', 'biz/user/index', '', 'BizUser', 'peoples', 0, 1, 0, 3, 1, @sys, @sys),
(@menu_role, @dir_access, '角色管理', 'menu', NULL, 'role', 'role/index', '', 'SystemRole', 'peoples', 0, 1, 0, 4, 1, @sys, @sys),
(@menu_res, @dir_access, '资源管理', 'menu', NULL, 'resource', 'resource/index', '', 'SystemResource', 'building-one', 0, 1, 0, 5, 1, @sys, @sys),
(@menu_config, @dir_system, '系统配置', 'menu', NULL, 'config', 'config/index', '', 'SystemConfig', 'tool', 0, 1, 0, 1, 1, @sys, @sys),
(@menu_dict, @dir_system, '字典管理', 'menu', NULL, 'dict', 'dict/index', '', 'SystemDict', 'book-open', 0, 1, 0, 2, 1, @sys, @sys),
(@menu_notice, @dir_system, '通知公告', 'menu', NULL, 'notice', 'notice/index', '', 'SystemNotice', 'volume-notice', 0, 1, 0, 3, 1, @sys, @sys),
(@menu_file, @dir_ops, '文件管理', 'menu', NULL, 'file', 'file/index', '', 'SystemFile', 'folder-open', 0, 1, 0, 1, 1, @sys, @sys),
(@menu_job, @dir_ops, '定时任务', 'menu', NULL, 'job', 'job/index', '', 'SystemJob', 'time', 0, 1, 0, 2, 1, @sys, @sys),
(@menu_monitor, @dir_ops, '服务监控', 'menu', NULL, 'monitor', 'security/monitor/index', '', 'SecurityMonitor', 'dashboard', 0, 1, 0, 3, 1, @sys, @sys),
(@menu_session, @dir_security, '会话管理', 'menu', NULL, 'session', 'security/session/index', '', 'SecuritySession', 'connection', 0, 1, 0, 1, 1, @sys, @sys),
(@menu_audit_login, @dir_security, '登录日志', 'menu', NULL, 'login-log', 'audit/login/index', '', 'SecurityLoginLog', 'file-search', 0, 1, 0, 2, 1, @sys, @sys),
(@menu_audit_oper, @dir_security, '操作日志', 'menu', NULL, 'oper-log', 'audit/oper/index', '', 'SecurityOperLog', 'file-search', 0, 1, 0, 3, 1, @sys, @sys),
(@btn_security_config_p, @menu_config, '安全配置分页', 'button', 'system:security_config:page', '', '', '', '', '', 1, 0, 0, 4, 1, @sys, @sys),
(@btn_security_config_u, @menu_config, '安全配置更新', 'button', 'system:security_config:update', '', '', '', '', '', 1, 0, 0, 5, 1, @sys, @sys),
(@btn_session_page, @menu_session, '会话分页', 'button', 'system:session:page', '', '', '', '', '', 1, 0, 0, 1, 1, @sys, @sys),
(@btn_session_stats, @menu_session, '会话统计', 'button', 'system:session:stats', '', '', '', '', '', 1, 0, 0, 2, 1, @sys, @sys),
(@btn_session_tokens, @menu_session, '会话令牌', 'button', 'system:session:tokens', '', '', '', '', '', 1, 0, 0, 3, 1, @sys, @sys),
(@btn_session_kick, @menu_session, '会话强退', 'button', 'system:session:kick', '', '', '', '', '', 1, 0, 0, 4, 1, @sys, @sys),
(@btn_org_c,  @menu_org, '组织创建', 'button', 'system:org:create', '', '', '', '', '', 1, 0, 0, 1, 1, @sys, @sys),
(@btn_org_u,  @menu_org, '组织更新', 'button', 'system:org:update', '', '', '', '', '', 1, 0, 0, 2, 1, @sys, @sys),
(@btn_org_d,  @menu_org, '组织删除', 'button', 'system:org:delete', '', '', '', '', '', 1, 0, 0, 3, 1, @sys, @sys),
(@btn_org_dt, @menu_org, '组织详情', 'button', 'system:org:detail', '', '', '', '', '', 1, 0, 0, 4, 1, @sys, @sys),
(@btn_org_p,  @menu_org, '组织分页', 'button', 'system:org:page', '', '', '', '', '', 1, 0, 0, 5, 1, @sys, @sys),
(@btn_org_t,  @menu_org, '组织树', 'button', 'system:org:tree', '', '', '', '', '', 1, 0, 0, 6, 1, @sys, @sys),
(@btn_user_c,  @menu_user, '用户创建', 'button', 'system:user:create', '', '', '', '', '', 1, 0, 0, 1, 1, @sys, @sys),
(@btn_user_u,  @menu_user, '用户更新', 'button', 'system:user:update', '', '', '', '', '', 1, 0, 0, 2, 1, @sys, @sys),
(@btn_user_d,  @menu_user, '用户删除', 'button', 'system:user:delete', '', '', '', '', '', 1, 0, 0, 3, 1, @sys, @sys),
(@btn_user_dt, @menu_user, '用户详情', 'button', 'system:user:detail', '', '', '', '', '', 1, 0, 0, 4, 1, @sys, @sys),
(@btn_user_p,  @menu_user, '用户分页', 'button', 'system:user:page', '', '', '', '', '', 1, 0, 0, 5, 1, @sys, @sys),
(@btn_user_br, @menu_user, '用户绑角色', 'button', 'system:user:bind_roles', '', '', '', '', '', 1, 0, 0, 6, 1, @sys, @sys),
(@btn_user_ur, @menu_user, '用户解绑角色', 'button', 'system:user:unbind_roles', '', '', '', '', '', 1, 0, 0, 7, 1, @sys, @sys),
(@btn_user_rs, @menu_user, '用户资源', 'button', 'system:user:resources', '', '', '', '', '', 1, 0, 0, 8, 1, @sys, @sys),
(@btn_user_unlock, @menu_user, '解锁用户', 'button', 'system:user:unlock', '', '', '', '', '', 1, 0, 0, 9, 1, @sys, @sys),
(@btn_biz_user_c,  @menu_biz_user, '门户用户创建', 'button', 'biz:user:create', '', '', '', '', '', 1, 0, 0, 1, 1, @sys, @sys),
(@btn_biz_user_u,  @menu_biz_user, '门户用户更新', 'button', 'biz:user:update', '', '', '', '', '', 1, 0, 0, 2, 1, @sys, @sys),
(@btn_biz_user_d,  @menu_biz_user, '门户用户删除', 'button', 'biz:user:delete', '', '', '', '', '', 1, 0, 0, 3, 1, @sys, @sys),
(@btn_biz_user_dt, @menu_biz_user, '门户用户详情', 'button', 'biz:user:detail', '', '', '', '', '', 1, 0, 0, 4, 1, @sys, @sys),
(@btn_biz_user_p,  @menu_biz_user, '门户用户分页', 'button', 'biz:user:page', '', '', '', '', '', 1, 0, 0, 5, 1, @sys, @sys),
(@btn_role_c,  @menu_role, '角色创建', 'button', 'system:role:create', '', '', '', '', '', 1, 0, 0, 1, 1, @sys, @sys),
(@btn_role_u,  @menu_role, '角色更新', 'button', 'system:role:update', '', '', '', '', '', 1, 0, 0, 2, 1, @sys, @sys),
(@btn_role_d,  @menu_role, '角色删除', 'button', 'system:role:delete', '', '', '', '', '', 1, 0, 0, 3, 1, @sys, @sys),
(@btn_role_dt, @menu_role, '角色详情', 'button', 'system:role:detail', '', '', '', '', '', 1, 0, 0, 4, 1, @sys, @sys),
(@btn_role_p,  @menu_role, '角色分页', 'button', 'system:role:page', '', '', '', '', '', 1, 0, 0, 5, 1, @sys, @sys),
(@btn_role_br, @menu_role, '角色绑资源', 'button', 'system:role:bind_resources', '', '', '', '', '', 1, 0, 0, 6, 1, @sys, @sys),
(@btn_role_ur, @menu_role, '角色解绑资源', 'button', 'system:role:unbind_resources', '', '', '', '', '', 1, 0, 0, 7, 1, @sys, @sys),
(@btn_res_c,  @menu_res, '资源创建', 'button', 'system:resource:create', '', '', '', '', '', 1, 0, 0, 1, 1, @sys, @sys),
(@btn_res_u,  @menu_res, '资源更新', 'button', 'system:resource:update', '', '', '', '', '', 1, 0, 0, 2, 1, @sys, @sys),
(@btn_res_d,  @menu_res, '资源删除', 'button', 'system:resource:delete', '', '', '', '', '', 1, 0, 0, 3, 1, @sys, @sys),
(@btn_res_dt, @menu_res, '资源详情', 'button', 'system:resource:detail', '', '', '', '', '', 1, 0, 0, 4, 1, @sys, @sys),
(@btn_res_p,  @menu_res, '资源分页', 'button', 'system:resource:page', '', '', '', '', '', 1, 0, 0, 5, 1, @sys, @sys),
(@btn_res_l,  @menu_res, '资源列表', 'button', 'system:resource:list', '', '', '', '', '', 1, 0, 0, 6, 1, @sys, @sys),
(@btn_res_t,  @menu_res, '资源树', 'button', 'system:resource:tree', '', '', '', '', '', 1, 0, 0, 7, 1, @sys, @sys),
(@btn_audit_login, @menu_audit_login, '登录日志分页', 'button', 'system:audit:login_page', '', '', '', '', '', 1, 0, 0, 1, 1, @sys, @sys),
(@btn_audit_login_export, @menu_audit_login, '登录日志导出', 'button', 'system:audit:login_export', '', '', '', '', '', 1, 0, 0, 2, 1, @sys, @sys),
(@btn_audit_oper, @menu_audit_oper, '操作日志分页', 'button', 'system:audit:oper_page', '', '', '', '', '', 1, 0, 0, 1, 1, @sys, @sys),
(@btn_audit_oper_export, @menu_audit_oper, '操作日志导出', 'button', 'system:audit:oper_export', '', '', '', '', '', 1, 0, 0, 2, 1, @sys, @sys),
(@btn_audit_integrity, @menu_audit_oper, '审计完整性', 'button', 'system:audit:integrity', '', '', '', '', '', 1, 0, 0, 3, 1, @sys, @sys),
(@btn_config_p,  @menu_config, '配置分页', 'button', 'system:config:page', '', '', '', '', '', 1, 0, 0, 1, 1, @sys, @sys),
(@btn_config_dt, @menu_config, '配置详情', 'button', 'system:config:detail', '', '', '', '', '', 1, 0, 0, 2, 1, @sys, @sys),
(@btn_config_u,  @menu_config, '配置更新', 'button', 'system:config:update', '', '', '', '', '', 1, 0, 0, 3, 1, @sys, @sys),
(@btn_dict_c,  @menu_dict, '字典创建', 'button', 'system:dict:create', '', '', '', '', '', 1, 0, 0, 1, 1, @sys, @sys),
(@btn_dict_u,  @menu_dict, '字典更新', 'button', 'system:dict:update', '', '', '', '', '', 1, 0, 0, 2, 1, @sys, @sys),
(@btn_dict_d,  @menu_dict, '字典删除', 'button', 'system:dict:delete', '', '', '', '', '', 1, 0, 0, 3, 1, @sys, @sys),
(@btn_dict_dt, @menu_dict, '字典详情', 'button', 'system:dict:detail', '', '', '', '', '', 1, 0, 0, 4, 1, @sys, @sys),
(@btn_dict_p,  @menu_dict, '字典分页', 'button', 'system:dict:page', '', '', '', '', '', 1, 0, 0, 5, 1, @sys, @sys),
(@btn_notice_c,  @menu_notice, '公告创建', 'button', 'system:notice:create', '', '', '', '', '', 1, 0, 0, 1, 1, @sys, @sys),
(@btn_notice_u,  @menu_notice, '公告更新', 'button', 'system:notice:update', '', '', '', '', '', 1, 0, 0, 2, 1, @sys, @sys),
(@btn_notice_d,  @menu_notice, '公告删除', 'button', 'system:notice:delete', '', '', '', '', '', 1, 0, 0, 3, 1, @sys, @sys),
(@btn_notice_dt, @menu_notice, '公告详情', 'button', 'system:notice:detail', '', '', '', '', '', 1, 0, 0, 4, 1, @sys, @sys),
(@btn_notice_p,  @menu_notice, '公告分页', 'button', 'system:notice:page', '', '', '', '', '', 1, 0, 0, 5, 1, @sys, @sys),
(@btn_file_upload, @menu_file, '文件上传', 'button', 'system:file:upload', '', '', '', '', '', 1, 0, 0, 1, 1, @sys, @sys),
(@btn_file_page, @menu_file, '文件分页', 'button', 'system:file:page', '', '', '', '', '', 1, 0, 0, 2, 1, @sys, @sys),
(@btn_file_detail, @menu_file, '文件详情', 'button', 'system:file:detail', '', '', '', '', '', 1, 0, 0, 3, 1, @sys, @sys),
(@btn_file_delete, @menu_file, '文件删除', 'button', 'system:file:delete', '', '', '', '', '', 1, 0, 0, 4, 1, @sys, @sys),
(@btn_file_download_url, @menu_file, '文件下载链接', 'button', 'system:file:download_url', '', '', '', '', '', 1, 0, 0, 5, 1, @sys, @sys),
(@btn_job_page, @menu_job, '任务分页', 'button', 'system:job:page', '', '', '', '', '', 1, 0, 0, 1, 1, @sys, @sys),
(@btn_job_detail, @menu_job, '任务详情', 'button', 'system:job:detail', '', '', '', '', '', 1, 0, 0, 2, 1, @sys, @sys),
(@btn_job_create, @menu_job, '任务创建', 'button', 'system:job:create', '', '', '', '', '', 1, 0, 0, 3, 1, @sys, @sys),
(@btn_job_update, @menu_job, '任务更新', 'button', 'system:job:update', '', '', '', '', '', 1, 0, 0, 4, 1, @sys, @sys),
(@btn_job_delete, @menu_job, '任务删除', 'button', 'system:job:delete', '', '', '', '', '', 1, 0, 0, 5, 1, @sys, @sys),
(@btn_job_start, @menu_job, '任务启动', 'button', 'system:job:start', '', '', '', '', '', 1, 0, 0, 6, 1, @sys, @sys),
(@btn_job_stop, @menu_job, '任务停止', 'button', 'system:job:stop', '', '', '', '', '', 1, 0, 0, 7, 1, @sys, @sys),
(@btn_job_run, @menu_job, '立即执行', 'button', 'system:job:run_now', '', '', '', '', '', 1, 0, 0, 8, 1, @sys, @sys),
(@btn_job_options, @menu_job, '执行器选项', 'button', 'system:job:options', '', '', '', '', '', 1, 0, 0, 9, 1, @sys, @sys),
(@btn_job_log_page, @menu_job, '任务执行记录分页', 'button', 'system:job:log_page', '', '', '', '', '', 1, 0, 0, 10, 1, @sys, @sys),
(@btn_monitor_server, @menu_monitor, '服务器监控', 'button', 'system:monitor:server', '', '', '', '', '', 1, 0, 0, 1, 1, @sys, @sys),
(@btn_monitor_network, @menu_monitor, '网络监控', 'button', 'system:monitor:network', '', '', '', '', '', 1, 0, 0, 2, 1, @sys, @sys);

INSERT INTO sys_notice (id, title, content, type, status, side, sort, publish_at, remark, created_by, updated_by) VALUES
(@notice_welcome, '欢迎使用 light-spring', '本系统已内置组织、用户、角色、资源、字典、配置与通知公告等基础能力，可按业务继续扩展。', 2, 1, 'admin', 1, NOW(3), '', @sys, @sys),
(@notice_maintain, '系统维护通知', '计划于业务低峰期进行例行维护，届时可能短暂中断服务，请提前做好安排。', 1, 1, 'admin', 2, NOW(3), '', @sys, @sys);

INSERT INTO sys_config (id, config_key, config_value, value_type, group_name, remark, status, created_by, updated_by) VALUES
(@cfg_token_ttl, 'auth.token_ttl_seconds', '86400', 'int', 'auth', '会话 Token 有效期（秒）', 1, @sys, @sys),
(@cfg_idle_ttl, 'auth.idle_timeout_seconds', '1800', 'int', 'auth', '会话空闲超时（秒），0 表示关闭', 1, @sys, @sys),
(@cfg_max_sess, 'auth.max_concurrent_sessions', '5', 'int', 'auth', '单账号最大并发会话数，0 表示不限制', 1, @sys, @sys),
(@cfg_max_fail, 'auth.max_fail_attempts', '5', 'int', 'auth', '连续登录失败锁定阈值', 1, @sys, @sys),
(@cfg_lock_min, 'auth.lock_minutes', '30', 'int', 'auth', '账号锁定时长（分钟）', 1, @sys, @sys),
(@cfg_pwd_min, 'auth.password_min_len', '8', 'int', 'auth', '密码最小长度', 1, @sys, @sys),
(@cfg_pwd_complex, 'auth.password_complexity_enabled', 'true', 'bool', 'auth', '是否开启密码复杂度（大小写+数字+特殊字符）', 1, @sys, @sys),
(@cfg_pwd_expire, 'auth.password_expire_days', '90', 'int', 'auth', '密码过期天数，0 表示不过期', 1, @sys, @sys),
(@cfg_pwd_hist, 'auth.password_history_count', '5', 'int', 'auth', '禁止复用的历史密码条数', 1, @sys, @sys),
(@cfg_cap_ttl, 'captcha.ttl_seconds', '120', 'int', 'captcha', '验证码有效期（秒）', 1, @sys, @sys),
(@cfg_cap_len, 'captcha.length', '4', 'int', 'captcha', '验证码位数', 1, @sys, @sys),
(@cfg_otp_ttl, 'otp.email_ttl_seconds', '300', 'int', 'otp', '邮件验证码有效期（秒）', 1, @sys, @sys),
(@cfg_otp_len, 'otp.email_length', '6', 'int', 'otp', '邮件验证码位数', 1, @sys, @sys),
(@cfg_otp_interval, 'otp.send_interval_seconds', '60', 'int', 'otp', '同一目标发码最小间隔（秒）', 1, @sys, @sys),
(@cfg_bind_ip, 'auth.session_bind_ip', 'true', 'bool', 'auth', '会话是否绑定登录 IP', 1, @sys, @sys),
(@cfg_bind_ua, 'auth.session_bind_ua', 'false', 'bool', 'auth', '会话是否绑定 User-Agent', 1, @sys, @sys),
(@cfg_audit_enabled, 'audit.enabled', 'true', 'bool', 'audit', '是否记录操作审计', 1, @sys, @sys),
(@cfg_audit_login, 'audit.login.enabled', 'true', 'bool', 'audit', '是否记录登录与退出审计', 1, @sys, @sys),
(@cfg_audit_params, 'audit.params.enabled', 'true', 'bool', 'audit', '是否记录脱敏后的请求参数', 1, @sys, @sys),
(@cfg_audit_max_len, 'audit.param.max_length', '2000', 'int', 'audit', '审计请求参数最大长度', 1, @sys, @sys),
(@cfg_audit_read, 'audit.read_enabled', 'true', 'bool', 'audit', '是否记录敏感只读操作审计', 1, @sys, @sys),
(@cfg_rl_period, 'ratelimit.period_seconds', '60', 'int', 'ratelimit', '公开接口限流周期（秒）', 1, @sys, @sys),
(@cfg_rl_b_login, 'ratelimit.b.login_quota', '20', 'int', 'ratelimit', 'B端登录/发码/找回周期配额', 1, @sys, @sys),
(@cfg_rl_b_captcha, 'ratelimit.b.captcha_quota', '60', 'int', 'ratelimit', 'B端图形验证码周期配额', 1, @sys, @sys),
(@cfg_rl_b_pubkey, 'ratelimit.b.public_key_quota', '60', 'int', 'ratelimit', 'B端公钥周期配额', 1, @sys, @sys),
(@cfg_rl_c_login, 'ratelimit.c.login_quota', '20', 'int', 'ratelimit', 'C端登录/注册/发码/找回周期配额', 1, @sys, @sys),
(@cfg_rl_c_captcha, 'ratelimit.c.captcha_quota', '60', 'int', 'ratelimit', 'C端图形验证码周期配额', 1, @sys, @sys),
(@cfg_rl_c_pubkey, 'ratelimit.c.public_key_quota', '60', 'int', 'ratelimit', 'C端公钥周期配额', 1, @sys, @sys),
(@cfg_st_provider, 'storage.provider', 'local', 'string', 'storage', '对象存储驱动：local|s3', 1, @sys, @sys),
(@cfg_st_access, 'storage.access_mode', 'private', 'string', 'storage', '访问模式：private|public', 1, @sys, @sys),
(@cfg_st_public_url, 'storage.public_base_url', '', 'string', 'storage', '公开访问基址（AccessMode=public 时必填 https）', 1, @sys, @sys),
(@cfg_st_chunk, 'storage.chunk_size_bytes', '8388608', 'int', 'storage', '分片大小（字节）', 1, @sys, @sys),
(@cfg_st_max_obj, 'storage.max_object_bytes', '34359738368', 'int', 'storage', '单对象大小上限（字节）', 1, @sys, @sys),
(@cfg_st_upload_exp, 'storage.upload_expire_seconds', '86400', 'int', 'storage', '上传会话过期（秒）', 1, @sys, @sys),
(@cfg_st_full_hash, 'storage.integrity.full_content_hash', 'false', 'bool', 'storage', '是否计算整文件 content SHA-256', 1, @sys, @sys),
(@cfg_st_local_root, 'storage.local.root', './data/storage', 'string', 'storage', '本地存储根目录', 1, @sys, @sys),
(@cfg_st_s3_ep, 'storage.s3.endpoint', '', 'string', 'storage', 'S3 兼容 Endpoint', 1, @sys, @sys),
(@cfg_st_s3_region, 'storage.s3.region', 'us-east-1', 'string', 'storage', 'S3 Region', 1, @sys, @sys),
(@cfg_st_s3_bucket, 'storage.s3.bucket', 'light-spring', 'string', 'storage', 'S3 Bucket', 1, @sys, @sys),
(@cfg_st_s3_ak, 'storage.s3.access_key', '', 'string', 'storage', 'S3 AccessKey', 1, @sys, @sys),
(@cfg_st_s3_sk, 'storage.s3.secret_key', '', 'string', 'storage', 'S3 SecretKey', 1, @sys, @sys),
(@cfg_st_s3_path, 'storage.s3.force_path_style', 'true', 'bool', 'storage', 'S3 是否强制 path-style', 1, @sys, @sys),
(@cfg_st_s3_presign, 'storage.s3.presign_expire_seconds', '900', 'int', 'storage', 'S3 预签名过期（秒）', 1, @sys, @sys),
(@cfg_st_allowed_ext, 'storage.allowed_extensions', 'jpg,jpeg,png,gif,webp,bmp,pdf,txt,csv,doc,docx,xls,xlsx,ppt,pptx,zip,7z,mp3,mp4', 'string', 'storage', '允许上传的文件扩展名（逗号分隔；* 表示不限制扩展名）', 1, @sys, @sys),
(@cfg_mail_mode, 'mail.mode', 'stub', 'string', 'mail', '邮件通道：stub|smtp', 1, @sys, @sys),
(@cfg_mail_host, 'mail.host', '', 'string', 'mail', 'SMTP 主机', 1, @sys, @sys),
(@cfg_mail_port, 'mail.port', '465', 'int', 'mail', 'SMTP 端口', 1, @sys, @sys),
(@cfg_mail_username, 'mail.username', '', 'string', 'mail', 'SMTP 用户名', 1, @sys, @sys),
(@cfg_mail_password, 'mail.password', '', 'string', 'mail', 'SMTP 密码', 1, @sys, @sys),
(@cfg_mail_from, 'mail.from', '', 'string', 'mail', '发件人地址', 1, @sys, @sys),
(@cfg_mail_ssl, 'mail.ssl', 'true', 'bool', 'mail', '是否启用 SMTP SSL', 1, @sys, @sys);

INSERT INTO sys_job (id, code, name, handler_code, cron_expression, job_status, ext_json, created_by, updated_by) VALUES
(@job_upload_gc, 'upload_expired_gc', '上传会话过期清理', 'upload_expired_gc', '0 */15 * * * ?', 'running', '', @sys, @sys);

INSERT INTO rel_user_role (id, user_id, role_id, created_by) VALUES (@rel_ur, @user_id, @role_id, @sys);

INSERT INTO rel_role_resources (role_id, resource_id, resource_type, created_by)
SELECT @role_id, id, type, @sys FROM sys_resources;

-- 三员按职责绑定资源（与原补丁口径一致）
INSERT INTO rel_role_resources (role_id, resource_id, resource_type, created_by)
SELECT 4, r.id, r.type, @sys FROM sys_resources r
WHERE r.perm_code LIKE 'system:audit:%' OR r.name LIKE '%审计%' OR r.name LIKE '%日志%';

INSERT INTO rel_role_resources (role_id, resource_id, resource_type, created_by)
SELECT 3, r.id, r.type, @sys FROM sys_resources r
WHERE r.perm_code LIKE 'system:security_config:%'
   OR r.perm_code LIKE 'system:session:%'
   OR r.perm_code = 'system:user:unlock'
   OR r.perm_code LIKE 'system:config:%'
   OR r.perm_code LIKE 'system:monitor:%';

INSERT INTO rel_role_resources (role_id, resource_id, resource_type, created_by)
SELECT 2, r.id, r.type, @sys FROM sys_resources r
WHERE (
    r.perm_code LIKE 'system:org:%'
    OR r.perm_code LIKE 'system:user:%'
    OR r.perm_code LIKE 'system:role:%'
    OR r.perm_code LIKE 'system:resource:%'
    OR r.perm_code LIKE 'system:dict:%'
    OR r.perm_code LIKE 'system:notice:%'
    OR r.perm_code LIKE 'biz:user:%'
    OR r.perm_code LIKE 'system:shortcut:%'
    OR r.perm_code LIKE 'system:job:%'
  )
  AND r.perm_code <> 'system:user:unlock';
