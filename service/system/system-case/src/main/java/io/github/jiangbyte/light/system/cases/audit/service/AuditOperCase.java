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
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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
    public Page<AuditOperResult> page(Page<?> page, AuditOperPageParam query) {
        Page<OperLogEntity> result =
                repository.pageOper(
                        page,
                        query.getUsername(),
                        query.getModule(),
                        intFilter(query.getResult()));
        Page<AuditOperResult> target = BeanUtil.toBean(result, Page.class);
        target.setRecords(
                result.getRecords().stream()
                        .map(
                                row -> {
                                    AuditOperResult item =
                                            BeanUtil.toBean(row, AuditOperResult.class);
                                    item.setResultName(AuditResultNames.name(row.getResult()));
                                    return item;
                                })
                        .toList());
        return target;
    }

    @Override
    public Page<AuditOperResult> myPage(Page<?> page, AuditOperMyPageParam query) {
        Page<OperLogEntity> result =
                repository.pageOperByUser(
                        page,
                        currentUser.userId(),
                        query.getModule(),
                        intFilter(query.getResult()));
        Page<AuditOperResult> target = BeanUtil.toBean(result, Page.class);
        target.setRecords(
                result.getRecords().stream()
                        .map(
                                row -> {
                                    AuditOperResult item =
                                            BeanUtil.toBean(row, AuditOperResult.class);
                                    item.setResultName(AuditResultNames.name(row.getResult()));
                                    return item;
                                })
                        .toList());
        return target;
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

}
