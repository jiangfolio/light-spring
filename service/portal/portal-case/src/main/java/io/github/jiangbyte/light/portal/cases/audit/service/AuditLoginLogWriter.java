package io.github.jiangbyte.light.portal.cases.audit.service;

import io.github.jiangbyte.light.portal.domain.audit.adapter.repository.IAuditRepository;
import io.github.jiangbyte.light.portal.domain.audit.model.entity.LoginLogEntity;
import io.github.jiangbyte.light.portal.domain.audit.service.IAuditService;
import io.github.jiangbyte.light.portal.domain.shared.adapter.port.IAppConfigPort;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 登录审计写入器：独立短事务 + SM3 链式哈希（V2 长度前缀），链尖用 FOR UPDATE 锁防并发断链。
 *
 * <p>链式规则由领域服务提供，持久化经仓储端口完成。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLoginLogWriter {

    private final IAuditRepository repository;
    private final IAuditService domain;
    private final IAppConfigPort appConfig;

    /**
     * 组装链式哈希并落库；独立事务，审计失败不影响业务结果。
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void write(LoginLogEntity row) {
        if (!appConfig.getBool("audit.login.enabled", true)) {
            return;
        }
        // 1. 锁链尖取 prev
        String prev = repository.selectLastLoginRowHashForUpdate();
        // 2. 领域服务组装前哈希与本行哈希
        domain.sealLogin(row, prev);
        // 3. 插入本行（链延伸）
        repository.insertLoginLog(row);
    }
}
