package io.github.jiangbyte.light.system.cases.audit.service;

import io.github.jiangbyte.light.system.cases.audit.convert.AuditLoginConvert;
import io.github.jiangbyte.light.system.api.audit.dto.AuditLoginExportQuery;
import io.github.jiangbyte.light.system.api.audit.dto.AuditLoginItem;
import io.github.jiangbyte.light.system.api.audit.dto.AuditLoginMyPageQuery;
import io.github.jiangbyte.light.system.api.audit.dto.AuditLoginPageQuery;
import io.github.jiangbyte.light.system.domain.audit.adapter.repository.IAuditRepository;
import io.github.jiangbyte.light.system.domain.audit.model.entity.LoginLogEntity;
import io.github.jiangbyte.light.system.domain.audit.service.IAuditService;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.ICurrentUserPort;
import io.github.jiangbyte.light.types.page.PageQuery;
import io.github.jiangbyte.light.types.page.PageResult;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 登录审计：分页与导出行拉取。
 */
@Service
@RequiredArgsConstructor
public class AuditLoginCase implements IAuditLoginCase {

    /**
     * 导出单次拉取上限（有界，超大导出需按时间/键集切片）。
     */
    static final int EXPORT_LIMIT = 50000;

    private final IAuditRepository repository;
    private final IAuditService domain;
    private final ICurrentUserPort currentUser;
    private final AuditLoginConvert auditLoginConvert;

    /**
     * 登录日志分页（用户名 / 结果过滤）。
     */
    @Override
    public PageResult<AuditLoginItem> page(AuditLoginPageQuery query) {
        // 1. 解析分页参数
        var page = PageQuery.of(query.getPage(), query.getPage_size());
        // 2. 查询并转换
        PageResult<LoginLogEntity> result =
                repository.pageLogin(
                        page.page(),
                        page.pageSize(),
                        query.getUsername(),
                        query.getResult());
        return PageResult.of(
                result.getItems().stream().map(auditLoginConvert::toItem).toList(),
                page.page(),
                page.pageSize(),
                Long.parseLong(result.getTotal()));
    }

    /**
     * 我的登录日志分页（按 user_id 过滤：用户名可改、ID 不可变，对齐 gozero）。
     */
    @Override
    public PageResult<AuditLoginItem> myPage(AuditLoginMyPageQuery query) {
        var page = PageQuery.of(query.getPage(), query.getPage_size());
        PageResult<LoginLogEntity> result =
                repository.pageLoginByUser(
                        page.page(), page.pageSize(), currentUser.userId(), query.getResult());
        return PageResult.of(
                result.getItems().stream().map(auditLoginConvert::toItem).toList(),
                page.page(),
                page.pageSize(),
                Long.parseLong(result.getTotal()));
    }

    /**
     * 按导出条件拉取行（时间半开区间 [from, to) 必填，有界上限）。
     */
    @Override
    public List<LoginLogEntity> exportRows(AuditLoginExportQuery query) {
        // 1. 导出时间窗校验
        IAuditService.ExportWindow window =
                domain.resolveExportWindow(query.getCreated_from(), query.getCreated_to());
        // 2. 按 id 倒序导出并施加有界上限
        return repository.exportLogin(
                query.getUsername(),
                query.getResult(),
                window.begin(),
                window.end(),
                EXPORT_LIMIT);
    }
}
