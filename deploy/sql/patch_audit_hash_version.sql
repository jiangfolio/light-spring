-- 审计哈希 V2（长度前缀编码，对齐 gozero HashVersionLengthPrefixed）：新增 hash_version 列。
ALTER TABLE sys_login_log
    ADD COLUMN hash_version TINYINT NOT NULL DEFAULT 0 COMMENT '哈希算法版本：0/1=|拼接 2=长度前缀' AFTER row_hash;

ALTER TABLE sys_oper_log
    ADD COLUMN hash_version TINYINT NOT NULL DEFAULT 0 COMMENT '哈希算法版本：0/1=|拼接 2=长度前缀' AFTER row_hash;
