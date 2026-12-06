-- 用户头像：存 object_key，展示走独立公开读图接口
USE light_spring;

ALTER TABLE sys_user
    ADD COLUMN avatar VARCHAR(512) NOT NULL DEFAULT '' COMMENT '头像 object_key' AFTER nickname;

ALTER TABLE biz_user
    ADD COLUMN avatar VARCHAR(512) NOT NULL DEFAULT '' COMMENT '头像 object_key' AFTER nickname;
