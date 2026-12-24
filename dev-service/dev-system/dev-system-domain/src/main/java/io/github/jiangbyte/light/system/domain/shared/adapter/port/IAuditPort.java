package io.github.jiangbyte.light.system.domain.shared.adapter.port;

/**
 * 操作审计摘要端口：请求线程内写入人类可读摘要，供操作日志切面读取。
 */
public interface IAuditPort {

    void setSummary(String summary);

    String getSummary();

    void clear();
}
