package io.github.jiangbyte.light.system.cases.audit.service;

import cn.hutool.core.bean.BeanUtil;
import io.github.jiangbyte.light.system.api.audit.param.AuditOperExportParam;
import io.github.jiangbyte.light.system.api.audit.param.AuditOperMyPageParam;
import io.github.jiangbyte.light.system.api.audit.param.AuditOperPageParam;
import io.github.jiangbyte.light.system.api.audit.result.AuditOperResult;
import io.github.jiangbyte.light.system.domain.audit.adapter.repository.IAuditRepository;
import io.github.jiangbyte.light.system.domain.audit.model.entity.OperLogEntity;
import io.github.jiangbyte.light.system.domain.audit.model.valobj.AuditResultNames;
import io.github.jiangbyte.light.system.domain.audit.service.IAuditService;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.ICurrentUserPort;
import io.github.jiangbyte.light.types.page.PageParam;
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

    static final int EXPORT_LIMIT = 50000;

    private final IAuditRepository repository;
    private final IAuditService domain;
    private final ICurrentUserPort currentUser;

    @Override
    public PageResult<AuditOperResult> page(AuditOperPageParam query) {
        var page = PageParam.of(query.getPage(), query.getPage_size());
        PageResult<OperLogEntity> result =
                repository.pageOper(
                        page.page(),
                        page.pageSize(),
                        query.getUsername(),
                        query.getModule(),
                        intFilter(query.getResult()));
        return result.withItems(result.getItems().stream().map(this::toItem).toList());
    }

    @Override
    public PageResult<AuditOperResult> myPage(AuditOperMyPageParam query) {
        var page = PageParam.of(query.getPage(), query.getPage_size());
        PageResult<OperLogEntity> result =
                repository.pageOperByUser(
                        page.page(),
                        page.pageSize(),
                        currentUser.userId(),
                        query.getModule(),
                        intFilter(query.getResult()));
        return result.withItems(result.getItems().stream().map(this::toItem).toList());
    }

    @Override
    public List<OperLogEntity> exportRows(AuditOperExportParam query) {
        IAuditService.ExportWindow window =
                domain.resolveExportWindow(query.getCreated_from(), query.getCreated_to());
        return repository.exportOper(
                query.getUsername(),
                query.getModule(),
                intFilter(query.getResult()),
                window.begin(),
                window.end(),
                EXPORT_LIMIT);
    }

    private static String intFilter(Integer value) {
        return value == null ? null : String.valueOf(value);
    }

    private AuditOperResult toItem(OperLogEntity row) {
        AuditOperResult item = BeanUtil.toBean(row, AuditOperResult.class);
        item.setResultName(AuditResultNames.name(row.getResult()));
        return item;
    }
}