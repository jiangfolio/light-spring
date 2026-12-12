-- S3/MinIO 直传：multipart uploadId 长度可达上百字符，放宽 upload_id 列以兼容。
ALTER TABLE sys_file_upload
    MODIFY COLUMN upload_id VARCHAR(128) NOT NULL DEFAULT '' COMMENT '存储层上传会话ID';

ALTER TABLE biz_file_upload
    MODIFY COLUMN upload_id VARCHAR(128) NOT NULL DEFAULT '' COMMENT '存储层上传会话ID';
