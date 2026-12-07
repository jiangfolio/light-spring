-- 允许上传的文件扩展名白名单（运维可调；上传 init 强制校验）
USE light_spring;

INSERT INTO sys_config (config_key, config_value, value_type, group_name, remark, status, created_by, updated_by)
SELECT 'storage.allowed_extensions',
       'jpg,jpeg,png,gif,webp,bmp,pdf,txt,csv,doc,docx,xls,xlsx,ppt,pptx,zip,7z,mp3,mp4',
       'string',
       'storage',
       '允许上传的文件扩展名（逗号分隔；* 表示不限制扩展名）',
       1,
       0,
       0
WHERE NOT EXISTS (SELECT 1 FROM sys_config WHERE config_key = 'storage.allowed_extensions');
