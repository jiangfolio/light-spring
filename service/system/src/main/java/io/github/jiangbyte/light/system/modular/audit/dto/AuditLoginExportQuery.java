package io.github.jiangbyte.light.system.modular.audit.dto;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 登录日志导出查询（时间半开区间 [from, to)）。
 */
@Data
public class AuditLoginExportQuery {
    private String username;
    private String result;
    private String created_from;
    private String created_to;
}
