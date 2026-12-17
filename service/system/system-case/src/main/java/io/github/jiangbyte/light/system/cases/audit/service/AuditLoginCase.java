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
import io.github.jiangbyte.light.types.page.PageParam;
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

    static final int EXPORT_LIMIT = 50000;

    private final IAuditRepository repository;
    private final IAuditService domain;
    private final ICurrentUserPort currentUser;

    @Override
    public PageResult<AuditLoginResult> page(AuditLoginPageParam query) {
        var page = PageParam.of(query.getPage(), query.getPage_size());
        PageResult<LoginLogEntity> result =
                repository.pageLogin(
                        page.page(), page.pageSize(), query.getUsername(), intFilter(query.getResult()));
        return result.withItems(result.getItems().stream().map(this::toItem).toList());
    }

    @Override
    public PageResult<AuditLoginResult> myPage(AuditLoginMyPageParam query) {
        var page = PageParam.of(query.getPage(), query.getPage_size());
        PageResult<LoginLogEntity> result =
                repository.pageLoginByUser(
                        page.page(), page.pageSize(), currentUser.userId(), intFilter(query.getResult()));
        return result.withItems(result.getItems().stream().map(this::toItem).toList());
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

    private AuditLoginResult toItem(LoginLogEntity row) {
        AuditLoginResult item = BeanUtil.toBean(row, AuditLoginResult.class);
        item.setResultName(AuditResultNames.name(row.getResult()));
        return item;
    }
}