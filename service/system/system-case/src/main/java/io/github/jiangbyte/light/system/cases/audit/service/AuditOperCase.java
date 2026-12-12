package io.github.jiangbyte.light.system.cases.audit.service;

import io.github.jiangbyte.light.system.cases.audit.convert.AuditOperConvert;
import io.github.jiangbyte.light.system.api.audit.dto.AuditOperExportQuery;
import io.github.jiangbyte.light.system.api.audit.dto.AuditOperItem;
import io.github.jiangbyte.light.system.api.audit.dto.AuditOperMyPageQuery;
import io.github.jiangbyte.light.system.api.audit.dto.AuditOperPageQuery;
import io.github.jiangbyte.light.system.domain.audit.adapter.repository.IAuditRepository;
import io.github.jiangbyte.light.system.domain.audit.model.entity.OperLogEntity;
import io.github.jiangbyte.light.system.domain.audit.service.IAuditService;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.ICurrentUserPort;
import io.github.jiangbyte.light.types.page.PageQuery;
import io.github.jiangbyte.light.types.page.PageResult;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 操作审计：分页与导出行拉取。
 */
@Service
@RequiredArgsConstructor
public class AuditOperCase implements IAuditOperCase {

    /**
     * 导出单次拉取上限（有界）。
     */
    static final int EXPORT_LIMIT = 50000;

    private final IAuditRepository repository;
    private final IAuditService domain;
    private final ICurrentUserPort currentUser;
    private final AuditOperConvert auditOperConvert;

    /**
     * 操作日志分页（用户名 / 模块 / 结果过滤）。
     */
    @Override
    public PageResult<AuditOperItem> page(AuditOperPageQuery query) {
        // 1. 解析分页参数
        var page = PageQuery.of(query.getPage(), query.getPage_size());
        // 2. 查询并转换
        PageResult<OperLogEntity> result =
                repository.pageOper(
                        page.page(),
                        page.pageSize(),
                        query.getUsername(),
                        query.getModule(),
                        query.getResult());
        return PageResult.of(
                result.getItems().stream().map(auditOperConvert::toItem).toList(),
                page.page(),
                page.pageSize(),
                Long.parseLong(result.getTotal()));
    }

    /**
     * 我的操作日志分页（user_id 固定当前登录人）。
     */
    @Override
    public PageResult<AuditOperItem> myPage(AuditOperMyPageQuery query) {
        // 1. 解析分页参数
        var page = PageQuery.of(query.getPage(), query.getPage_size());
        // 2. 查询并转换（user_id 强制当前登录人）
        PageResult<OperLogEntity> result =
                repository.pageOperByUser(
                        page.page(),
                        page.pageSize(),
                        currentUser.userId(),
                        query.getModule(),
                        query.getResult());
        return PageResult.of(
                result.getItems().stream().map(auditOperConvert::toItem).toList(),
                page.page(),
                page.pageSize(),
                Long.parseLong(result.getTotal()));
    }

    /**
     * 按导出条件拉取行（时间半开区间 [from, to) 必填、跨度≤31 天，有界上限）。
     */
    @Override
    public List<OperLogEntity> exportRows(AuditOperExportQuery query) {
        // 1. 导出时间窗校验
        IAuditService.ExportWindow window =
                domain.resolveExportWindow(query.getCreated_from(), query.getCreated_to());
        // 2. 按 id 倒序导出并施加有界上限
        return repository.exportOper(
                query.getUsername(),
                query.getModule(),
                query.getResult(),
                window.begin(),
                window.end(),
                EXPORT_LIMIT);
    }
}
