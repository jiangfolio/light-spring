package io.github.jiangbyte.light.system.core.support;

import java.util.Set;

/**
 * system 服务路径约定：公开端点与免审计端点清单。
 */
public final class ApiPaths {

    /**
     * 公开端点（登录校验白名单）。
     */
    public static final Set<String> PUBLIC_PATHS =
            Set.of(
                    "/api/v1/auth/captcha",
                    "/api/v1/auth/login",
                    "/api/v1/auth/public/key",
                    "/api/v1/auth/email/send/code",
                    "/api/v1/auth/password/forgot/reset",
                    "/api/v1/auth/password/forgot/send/code",
                    "/api/v1/config/public",
                    "/api/v1/user/avatar",
                    "/api/v1/file/public",
                    "/api/v1/file/download",
                    "/api/v1/file/signed");

    /**
     * 免操作审计端点：公开端点 + 高频二进制流（下载 / 分片上传）。
     */
    public static final Set<String> OPER_LOG_SKIP_PATHS =
            Set.of(
                    "/api/v1/auth/captcha",
                    "/api/v1/auth/login",
                    "/api/v1/auth/public/key",
                    "/api/v1/auth/email/send/code",
                    "/api/v1/auth/password/forgot/reset",
                    "/api/v1/auth/password/forgot/send/code",
                    "/api/v1/config/public",
                    "/api/v1/user/avatar",
                    "/api/v1/file/public",
                    "/api/v1/file/download",
                    "/api/v1/file/signed",
                    "/api/v1/file/upload/part");

    private ApiPaths() {
    }
}
