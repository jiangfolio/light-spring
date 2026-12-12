-- 认证代际（对齐 gozero AuthVersion）：改密/停用递增，中间件比对会话快照以吊销旧 token（含跨服务）。
ALTER TABLE sys_user
    ADD COLUMN auth_version BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '认证代际（改密/停用递增以吊销旧会话）' AFTER must_change_password;

ALTER TABLE biz_user
    ADD COLUMN auth_version BIGINT UNSIGNED NOT NULL DEFAULT 0 COMMENT '认证代际（改密/停用递增以吊销旧会话）' AFTER must_change_password;
