-- 可选：修复历史 seed 用错客户端字符集导致的双重编码乱码。
-- 干净重导（init + patches，--default-character-set=utf8mb4）后一般不需要本脚本。
USE light_spring;

UPDATE sys_resources
SET name = CONVERT(BINARY CONVERT(name USING latin1) USING utf8mb4)
WHERE name IS NOT NULL AND name <> ''
  AND CONVERT(name USING latin1) NOT LIKE '%?%'
  AND name <> CONVERT(BINARY CONVERT(name USING latin1) USING utf8mb4);

UPDATE sys_org
SET name = CONVERT(BINARY CONVERT(name USING latin1) USING utf8mb4)
WHERE name IS NOT NULL AND name <> ''
  AND CONVERT(name USING latin1) NOT LIKE '%?%'
  AND name <> CONVERT(BINARY CONVERT(name USING latin1) USING utf8mb4);

UPDATE sys_role
SET name = CONVERT(BINARY CONVERT(name USING latin1) USING utf8mb4)
WHERE name IS NOT NULL AND name <> ''
  AND CONVERT(name USING latin1) NOT LIKE '%?%'
  AND name <> CONVERT(BINARY CONVERT(name USING latin1) USING utf8mb4);

UPDATE sys_role
SET remark = CONVERT(BINARY CONVERT(remark USING latin1) USING utf8mb4)
WHERE remark IS NOT NULL AND remark <> ''
  AND CONVERT(remark USING latin1) NOT LIKE '%?%'
  AND remark <> CONVERT(BINARY CONVERT(remark USING latin1) USING utf8mb4);

UPDATE sys_user
SET nickname = CONVERT(BINARY CONVERT(nickname USING latin1) USING utf8mb4)
WHERE nickname IS NOT NULL AND nickname <> ''
  AND CONVERT(nickname USING latin1) NOT LIKE '%?%'
  AND nickname <> CONVERT(BINARY CONVERT(nickname USING latin1) USING utf8mb4);

UPDATE sys_config
SET remark = CONVERT(BINARY CONVERT(remark USING latin1) USING utf8mb4)
WHERE remark IS NOT NULL AND remark <> ''
  AND CONVERT(remark USING latin1) NOT LIKE '%?%'
  AND remark <> CONVERT(BINARY CONVERT(remark USING latin1) USING utf8mb4);

UPDATE sys_dict
SET label = CONVERT(BINARY CONVERT(label USING latin1) USING utf8mb4)
WHERE label IS NOT NULL AND label <> ''
  AND CONVERT(label USING latin1) NOT LIKE '%?%'
  AND label <> CONVERT(BINARY CONVERT(label USING latin1) USING utf8mb4);

UPDATE sys_dict
SET remark = CONVERT(BINARY CONVERT(remark USING latin1) USING utf8mb4)
WHERE remark IS NOT NULL AND remark <> ''
  AND CONVERT(remark USING latin1) NOT LIKE '%?%'
  AND remark <> CONVERT(BINARY CONVERT(remark USING latin1) USING utf8mb4);

UPDATE sys_notice
SET title = CONVERT(BINARY CONVERT(title USING latin1) USING utf8mb4)
WHERE title IS NOT NULL AND title <> ''
  AND CONVERT(title USING latin1) NOT LIKE '%?%'
  AND title <> CONVERT(BINARY CONVERT(title USING latin1) USING utf8mb4);

UPDATE sys_notice
SET content = CONVERT(BINARY CONVERT(content USING latin1) USING utf8mb4)
WHERE content IS NOT NULL AND content <> ''
  AND CONVERT(content USING latin1) NOT LIKE '%?%'
  AND content <> CONVERT(BINARY CONVERT(content USING latin1) USING utf8mb4);

UPDATE sys_notice
SET remark = CONVERT(BINARY CONVERT(remark USING latin1) USING utf8mb4)
WHERE remark IS NOT NULL AND remark <> ''
  AND CONVERT(remark USING latin1) NOT LIKE '%?%'
  AND remark <> CONVERT(BINARY CONVERT(remark USING latin1) USING utf8mb4);
