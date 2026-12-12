package io.github.jiangbyte.light.system.domain.audit.service;

import io.github.jiangbyte.light.system.domain.audit.model.entity.LoginLogEntity;
import io.github.jiangbyte.light.system.domain.audit.model.entity.OperLogEntity;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 审计领域服务：查询过滤器校验与 SM3 哈希链完整性规则。
 */
public interface IAuditService {

    /** 解析完整性抽检条数：默认 200，非法/小于 1 回落默认，上限 2000。 */
    int resolveIntegrityLimit(String raw);

    /** 解析并校验导出时间半开区间 [from, to)：必填、to>from、跨度不超过 31 天。 */
    ExportWindow resolveExportWindow(String createdFrom, String createdTo);

    /** 抽检登录日志哈希链：窗口内相邻行衔接 + 本行哈希重算。 */
    IntegrityResult checkLoginIntegrity(List<LoginLogEntity> rows);

    /** 抽检操作日志哈希链：窗口内相邻行衔接 + 本行哈希重算。 */
    IntegrityResult checkOperIntegrity(List<OperLogEntity> rows);

    /**
     * 完整性巡检结果：查询失败不得误报「完整」。
     */
    record IntegrityResult(boolean ok, int checked, String message) {
    }

    /**
     * 导出时间窗。
     */
    record ExportWindow(LocalDateTime begin, LocalDateTime end) {
    }
}
