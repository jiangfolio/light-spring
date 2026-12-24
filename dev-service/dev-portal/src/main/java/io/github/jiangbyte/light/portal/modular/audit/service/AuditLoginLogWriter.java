package io.github.jiangbyte.light.portal.modular.audit.service;

import io.github.jiangbyte.light.common.core.audit.AuditHash;
import io.github.jiangbyte.light.portal.modular.audit.entity.SysLoginLog;
import io.github.jiangbyte.light.portal.modular.audit.mapper.SysLoginLogMapper;
import io.github.jiangbyte.light.portal.modular.config.model.SysConfigReader;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 登录审计写入器：独立短事务 + SM3 链式哈希（V2 长度前缀），链尖用 FOR UPDATE 锁防并发断链；与 本项目 LoginRowHashV2 一致。
 *
 * <p>哈希算法统一由 {@link AuditHash} 提供，避免各端重复实现。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditLoginLogWriter {

    private final SysLoginLogMapper sysLoginLogMapper;
    private final SysConfigReader appConfig;

    /**
     * 组装链式哈希并落库；独立事务，审计失败不影响业务结果。
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void write(SysLoginLog row) {
        if (!appConfig.boolValue("audit.login.enabled", true)) {
            return;
        }
        // 1. 锁链尖取 prev
        String prev = sysLoginLogMapper.selectLastRowHashForUpdate();
        row.setPrevHash(prev == null ? "" : prev);
        // 2. V2 长度前缀：user_id|username|ip|userAgent|result|message|prevHash
        row.setHashVersion(2);
        row.setRowHash(
                AuditHash.loginV2(
                        String.valueOf(row.getUserId() == null ? 0L : row.getUserId()),
                        row.getUsername(),
                        row.getIp(),
                        row.getUserAgent(),
                        row.getResult(),
                        row.getMessage(),
                        row.getPrevHash()));
        // 3. 插入本行（链延伸）
        sysLoginLogMapper.insert(row);
    }
}
