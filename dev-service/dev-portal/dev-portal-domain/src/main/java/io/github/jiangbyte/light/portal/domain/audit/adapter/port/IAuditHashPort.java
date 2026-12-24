package io.github.jiangbyte.light.portal.domain.audit.adapter.port;

/**
 * 审计链哈希端口：封装 SM3 链式哈希算法，领域层不依赖具体安全组件。
 */
public interface IAuditHashPort {

    /**
     * 登录行 V2 哈希：user_id|username|ip|userAgent|result|message|prevHash（长度前缀）。
     */
    String loginV2(
            String userId,
            String username,
            String ip,
            String userAgent,
            String result,
            String message,
            String prevHash);

    /**
     * 操作行 V2 哈希：user_id|username|module|action|method|path|reqBody|ip|latencyMs|result|message|prevHash。
     */
    String operV2(
            String userId,
            String username,
            String module,
            String action,
            String method,
            String path,
            String reqBody,
            String ip,
            String latencyMs,
            String result,
            String message,
            String prevHash);
}
