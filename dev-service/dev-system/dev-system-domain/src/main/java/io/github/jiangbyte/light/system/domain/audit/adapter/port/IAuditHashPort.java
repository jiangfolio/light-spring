package io.github.jiangbyte.light.system.domain.audit.adapter.port;

/**
 * 审计哈希能力端口：领域只声明算法输入/输出，具体 SM3 实现由 infrastructure 委托共享安全工具 {@code AuditHash}。
 */
public interface IAuditHashPort {

    /** 登录行 V2 哈希（长度前缀，prevHash 末位）。 */
    String loginV2(
            String userId,
            String username,
            String ip,
            String userAgent,
            String result,
            String message,
            String prevHash);

    /** 操作行 V2 哈希（长度前缀，prevHash 末位）。 */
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

    /** SM3 摘要（小写 hex），供旧版「|」拼接链兼容校验。 */
    String sm3Hex(String text);
}
