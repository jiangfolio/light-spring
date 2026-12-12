package io.github.jiangbyte.light.system.types.perm;

import java.util.regex.Pattern;

/**
 * 权限码常量（对齐 light-gozero {@code common/perm}）。 三段式：{模块}:{资源}:{动作}，段内多单词用 _；须与 sys_resource.perm_code
 * 一致。
 */
public final class Perm {

    private Perm() {
    }

    /**
     * 权限码格式：三段小写，段内可用下划线。
     */
    public static final String PATTERN = "^[a-z]+(_[a-z]+)*:[a-z]+(_[a-z]+)*:[a-z]+(_[a-z]+)*$";

    private static final Pattern CODE_PATTERN = Pattern.compile(PATTERN);

    // —— org ——
    public static final String SYSTEM_ORG_CREATE = "system:org:create";
    public static final String SYSTEM_ORG_UPDATE = "system:org:update";
    public static final String SYSTEM_ORG_DELETE = "system:org:delete";
    public static final String SYSTEM_ORG_DETAIL = "system:org:detail";
    public static final String SYSTEM_ORG_PAGE = "system:org:page";
    public static final String SYSTEM_ORG_TREE = "system:org:tree";

    // —— user ——
    public static final String SYSTEM_USER_CREATE = "system:user:create";
    public static final String SYSTEM_USER_UPDATE = "system:user:update";
    public static final String SYSTEM_USER_DELETE = "system:user:delete";
    public static final String SYSTEM_USER_DETAIL = "system:user:detail";
    public static final String SYSTEM_USER_PAGE = "system:user:page";
    public static final String SYSTEM_USER_BIND_ROLES = "system:user:bind_roles";
    public static final String SYSTEM_USER_UNBIND_ROLES = "system:user:unbind_roles";
    public static final String SYSTEM_USER_RESOURCES = "system:user:resources";
    public static final String SYSTEM_USER_UNLOCK = "system:user:unlock";

    // —— role ——
    public static final String SYSTEM_ROLE_CREATE = "system:role:create";
    public static final String SYSTEM_ROLE_UPDATE = "system:role:update";
    public static final String SYSTEM_ROLE_DELETE = "system:role:delete";
    public static final String SYSTEM_ROLE_DETAIL = "system:role:detail";
    public static final String SYSTEM_ROLE_PAGE = "system:role:page";
    public static final String SYSTEM_ROLE_BIND_RESOURCES = "system:role:bind_resources";
    public static final String SYSTEM_ROLE_UNBIND_RESOURCES = "system:role:unbind_resources";

    // —— resource ——
    public static final String SYSTEM_RESOURCE_CREATE = "system:resource:create";
    public static final String SYSTEM_RESOURCE_UPDATE = "system:resource:update";
    public static final String SYSTEM_RESOURCE_DELETE = "system:resource:delete";
    public static final String SYSTEM_RESOURCE_DETAIL = "system:resource:detail";
    public static final String SYSTEM_RESOURCE_PAGE = "system:resource:page";
    public static final String SYSTEM_RESOURCE_LIST = "system:resource:list";
    public static final String SYSTEM_RESOURCE_TREE = "system:resource:tree";

    // —— audit ——
    public static final String SYSTEM_AUDIT_LOGIN_PAGE = "system:audit:login_page";
    public static final String SYSTEM_AUDIT_OPER_PAGE = "system:audit:oper_page";
    public static final String SYSTEM_AUDIT_LOGIN_EXPORT = "system:audit:login_export";
    public static final String SYSTEM_AUDIT_OPER_EXPORT = "system:audit:oper_export";
    public static final String SYSTEM_AUDIT_INTEGRITY = "system:audit:integrity";

    // —— config ——
    public static final String SYSTEM_CONFIG_PAGE = "system:config:page";
    public static final String SYSTEM_CONFIG_DETAIL = "system:config:detail";
    public static final String SYSTEM_CONFIG_UPDATE = "system:config:update";

    public static final String SYSTEM_SECURITY_CONFIG_PAGE = "system:security_config:page";
    public static final String SYSTEM_SECURITY_CONFIG_UPDATE = "system:security_config:update";

    // —— dict ——
    public static final String SYSTEM_DICT_CREATE = "system:dict:create";
    public static final String SYSTEM_DICT_UPDATE = "system:dict:update";
    public static final String SYSTEM_DICT_DELETE = "system:dict:delete";
    public static final String SYSTEM_DICT_DETAIL = "system:dict:detail";
    public static final String SYSTEM_DICT_PAGE = "system:dict:page";

    // —— notice ——
    public static final String SYSTEM_NOTICE_CREATE = "system:notice:create";
    public static final String SYSTEM_NOTICE_UPDATE = "system:notice:update";
    public static final String SYSTEM_NOTICE_DELETE = "system:notice:delete";
    public static final String SYSTEM_NOTICE_DETAIL = "system:notice:detail";
    public static final String SYSTEM_NOTICE_PAGE = "system:notice:page";

    // —— file ——
    public static final String SYSTEM_FILE_UPLOAD = "system:file:upload";
    public static final String SYSTEM_FILE_PAGE = "system:file:page";
    public static final String SYSTEM_FILE_DETAIL = "system:file:detail";
    public static final String SYSTEM_FILE_DELETE = "system:file:delete";
    public static final String SYSTEM_FILE_DOWNLOAD_URL = "system:file:download_url";

    // —— session ——
    public static final String SYSTEM_SESSION_PAGE = "system:session:page";
    public static final String SYSTEM_SESSION_STATS = "system:session:stats";
    public static final String SYSTEM_SESSION_TOKENS = "system:session:tokens";
    public static final String SYSTEM_SESSION_KICK = "system:session:kick";

    // —— biz user（管理端） ——
    public static final String BIZ_USER_CREATE = "biz:user:create";
    public static final String BIZ_USER_UPDATE = "biz:user:update";
    public static final String BIZ_USER_DELETE = "biz:user:delete";
    public static final String BIZ_USER_DETAIL = "biz:user:detail";
    public static final String BIZ_USER_PAGE = "biz:user:page";

    /**
     * 校验权限码格式（空白视为不合法）。
     */
    public static boolean valid(String code) {
        return code != null && CODE_PATTERN.matcher(code.trim()).matches();
    }
}
