package io.github.jiangbyte.light.system.modular.audit.param;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 登录日志导出查询（时间半开区间 [from, to)）。
 */
@Data
public class AuditLoginExportParam {
    private String username;
    private Integer result;
    private String created_from;
    private String created_to;
}
