-- 三级等保：示例——撤销应用账号对审计表的删改权限（需用高权限账号执行，按实际账号名修改）
-- 应用侧不提供审计删改接口；库层收权可进一步防篡改。
--
-- 示例（请替换 app_user）：
-- REVOKE DELETE, UPDATE ON light_spring.sys_login_log FROM 'app_user'@'%';
-- REVOKE DELETE, UPDATE ON light_spring.sys_oper_log FROM 'app_user'@'%';
-- FLUSH PRIVILEGES;
--
-- 本文件默认不执行任何变更，仅作部署说明。
USE light_spring;

SELECT 'review and apply REVOKE manually' AS notice;
