package io.github.jiangbyte.light.system.cases.audit.service;

import cn.hutool.core.bean.BeanUtil;
import io.github.jiangbyte.light.system.api.audit.param.AuditLoginExportParam;
import io.github.jiangbyte.light.system.api.audit.param.AuditLoginMyPageParam;
import io.github.jiangbyte.light.system.api.audit.param.AuditLoginPageParam;
import io.github.jiangbyte.light.system.api.audit.result.AuditLoginResult;
import io.github.jiangbyte.light.system.domain.audit.adapter.repository.IAuditRepository;
import io.github.jiangbyte.light.system.domain.audit.model.entity.LoginLogEntity;
import io.github.jiangbyte.light.system.domain.audit.model.valobj.AuditResultNames;
import io.github.jiangbyte.light.system.domain.audit.service.IAuditService;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.ICurrentUserPort;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 登录审计：分页与导出行拉取。
 */
@Service
@RequiredArgsConstructor
public class AuditLoginCase implements IAuditLoginCase {

    static final int EXPORT_LIMIT = 50000;

    private final IAuditRepository repository;
    private final IAuditService domain;
    private final ICurrentUserPort currentUser;

    @Override
    public Page<AuditLoginResult> page(Page<?> page, AuditLoginPageParam query) {
        Page<LoginLogEntity> result =
                repository.pageLogin(
                        page, query.getUsername(), intFilter(query.getResult()));
        Page<AuditLoginResult> target = BeanUtil.toBean(result, Page.class);
        target.setRecords(
                result.getRecords().stream()
                        .map(
                                row -> {
                                    AuditLoginResult item =
                                            BeanUtil.toBean(row, AuditLoginResult.class);
                                    item.setResultName(AuditResultNames.name(row.getResult()));
                                    return item;
                                })
                        .toList());
        return target;
    }

    @Override
    public Page<AuditLoginResult> myPage(Page<?> page, AuditLoginMyPageParam query) {
        Page<LoginLogEntity> result =
                repository.pageLoginByUser(
                        page, currentUser.userId(), intFilter(query.getResult()));
        Page<AuditLoginResult> target = BeanUtil.toBean(result, Page.class);
        target.setRecords(
                result.getRecords().stream()
                        .map(
                                row -> {
                                    AuditLoginResult item =
                                            BeanUtil.toBean(row, AuditLoginResult.class);
                                    item.setResultName(AuditResultNames.name(row.getResult()));
                                    return item;
                                })
                        .toList());
        return target;
    }

    @Override
    public List<LoginLogEntity> exportRows(AuditLoginExportParam query) {
        IAuditService.ExportWindow window =
                domain.resolveExportWindow(query.getCreated_from(), query.getCreated_to());
        return repository.exportLogin(
                query.getUsername(),
                intFilter(query.getResult()),
                window.begin(),
                window.end(),
                EXPORT_LIMIT);
    }

    private static String intFilter(Integer value) {
        return value == null ? null : String.valueOf(value);
    }

}
