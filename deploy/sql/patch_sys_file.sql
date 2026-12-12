-- sys_file / biz_file 元数据与上传会话 + 管理端 RBAC（幂等）
USE light_spring;

SET NAMES utf8mb4;
SET @sys = 0;
SET @role_id = 1;
SET @dir_system = 10;
SET @menu_file = 230;
SET @btn_file_upload = 231;
SET @btn_file_page = 232;
SET @btn_file_detail = 233;
SET @btn_file_delete = 234;
SET @btn_file_download_url = 235;

CREATE TABLE IF NOT EXISTS sys_file (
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
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_file_object_key (object_key),
    KEY idx_sys_file_created_by (created_by),
    KEY idx_sys_file_biz (biz_type, biz_id),
    KEY idx_sys_file_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统文件元数据';

CREATE TABLE IF NOT EXISTS biz_file (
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
    PRIMARY KEY (id),
    UNIQUE KEY uk_biz_file_object_key (object_key),
    KEY idx_biz_file_created_by (created_by),
    KEY idx_biz_file_biz (biz_type, biz_id),
    KEY idx_biz_file_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门户文件元数据';

CREATE TABLE IF NOT EXISTS sys_file_upload (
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
    PRIMARY KEY (id),
    UNIQUE KEY uk_sys_file_upload_id (upload_id),
    KEY idx_sys_file_upload_owner (created_by, status),
    KEY idx_sys_file_upload_expire (expire_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统文件上传会话';

CREATE TABLE IF NOT EXISTS biz_file_upload (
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
    PRIMARY KEY (id),
    UNIQUE KEY uk_biz_file_upload_id (upload_id),
    KEY idx_biz_file_upload_owner (created_by, status),
    KEY idx_biz_file_upload_expire (expire_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门户文件上传会话';

INSERT INTO sys_resources (
  id, parent_id, name, type, perm_code, path, component_path, redirect, route_name, icon,
  hidden, keep_alive, affix, sort, status, created_by, updated_by
)
SELECT @menu_file, @dir_system, '文件管理', 'menu', NULL, 'file', 'file/index', '', 'SystemFile', 'folder-open',
       0, 1, 0, 10, 1, @sys, @sys
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_resources WHERE route_name = 'SystemFile' AND type = 'menu');

INSERT INTO sys_resources (
  id, parent_id, name, type, perm_code, path, component_path, redirect, route_name, icon,
  hidden, keep_alive, affix, sort, status, created_by, updated_by
)
SELECT @btn_file_upload, COALESCE((SELECT id FROM sys_resources WHERE route_name = 'SystemFile' AND type = 'menu' LIMIT 1), @menu_file),
       '文件上传', 'button', 'system:file:upload', '', '', '', '', '', 1, 0, 0, 1, 1, @sys, @sys
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_resources WHERE perm_code = 'system:file:upload');

INSERT INTO sys_resources (
  id, parent_id, name, type, perm_code, path, component_path, redirect, route_name, icon,
  hidden, keep_alive, affix, sort, status, created_by, updated_by
)
SELECT @btn_file_page, COALESCE((SELECT id FROM sys_resources WHERE route_name = 'SystemFile' AND type = 'menu' LIMIT 1), @menu_file),
       '文件分页', 'button', 'system:file:page', '', '', '', '', '', 1, 0, 0, 2, 1, @sys, @sys
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_resources WHERE perm_code = 'system:file:page');

INSERT INTO sys_resources (
  id, parent_id, name, type, perm_code, path, component_path, redirect, route_name, icon,
  hidden, keep_alive, affix, sort, status, created_by, updated_by
)
SELECT @btn_file_detail, COALESCE((SELECT id FROM sys_resources WHERE route_name = 'SystemFile' AND type = 'menu' LIMIT 1), @menu_file),
       '文件详情', 'button', 'system:file:detail', '', '', '', '', '', 1, 0, 0, 3, 1, @sys, @sys
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_resources WHERE perm_code = 'system:file:detail');

INSERT INTO sys_resources (
  id, parent_id, name, type, perm_code, path, component_path, redirect, route_name, icon,
  hidden, keep_alive, affix, sort, status, created_by, updated_by
)
SELECT @btn_file_delete, COALESCE((SELECT id FROM sys_resources WHERE route_name = 'SystemFile' AND type = 'menu' LIMIT 1), @menu_file),
       '文件删除', 'button', 'system:file:delete', '', '', '', '', '', 1, 0, 0, 4, 1, @sys, @sys
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_resources WHERE perm_code = 'system:file:delete');

INSERT INTO sys_resources (
  id, parent_id, name, type, perm_code, path, component_path, redirect, route_name, icon,
  hidden, keep_alive, affix, sort, status, created_by, updated_by
)
SELECT @btn_file_download_url, COALESCE((SELECT id FROM sys_resources WHERE route_name = 'SystemFile' AND type = 'menu' LIMIT 1), @menu_file),
       '文件下载链接', 'button', 'system:file:download_url', '', '', '', '', '', 1, 0, 0, 5, 1, @sys, @sys
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM sys_resources WHERE perm_code = 'system:file:download_url');

INSERT INTO rel_role_resources (role_id, resource_id, resource_type, created_by)
SELECT @role_id, r.id, r.type, @sys
FROM sys_resources r
WHERE (
    r.route_name = 'SystemFile'
    OR r.perm_code IN (
      'system:file:upload', 'system:file:page', 'system:file:detail',
      'system:file:delete', 'system:file:download_url'
    )
  )
  AND NOT EXISTS (
    SELECT 1 FROM rel_role_resources rr
    WHERE rr.role_id = @role_id AND rr.resource_id = r.id
  );
