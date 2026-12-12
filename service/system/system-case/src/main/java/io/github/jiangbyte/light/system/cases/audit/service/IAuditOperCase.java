package io.github.jiangbyte.light.system.cases.audit.service;

import io.github.jiangbyte.light.system.api.audit.dto.AuditOperExportQuery;
import io.github.jiangbyte.light.system.api.audit.dto.AuditOperItem;
import io.github.jiangbyte.light.system.api.audit.dto.AuditOperMyPageQuery;
import io.github.jiangbyte.light.system.api.audit.dto.AuditOperPageQuery;
import io.github.jiangbyte.light.system.domain.audit.model.entity.OperLogEntity;
import io.github.jiangbyte.light.types.page.PageResult;

import java.util.List;

/**
 * 操作审计用例契约：分页与导出行拉取。
 */
public interface IAuditOperCase {

    /**
     * 操作日志分页（用户名 / 模块 / 结果过滤）。
     */
    PageResult<AuditOperItem> page(AuditOperPageQuery query);

    /**
     * 我的操作日志分页（user_id 固定当前登录人）。
     */
    PageResult<AuditOperItem> myPage(AuditOperMyPageQuery query);

    /**
     * 按导出条件拉取行（时间半开区间 [from, to) 必填、跨度≤31 天，有界上限）。
     */
    List<OperLogEntity> exportRows(AuditOperExportQuery query);
}
