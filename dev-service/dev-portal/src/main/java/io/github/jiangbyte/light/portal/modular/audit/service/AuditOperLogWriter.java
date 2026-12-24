package io.github.jiangbyte.light.portal.modular.audit.service;

import io.github.jiangbyte.light.common.core.audit.AuditHash;
import io.github.jiangbyte.light.portal.modular.audit.entity.SysOperLog;
import io.github.jiangbyte.light.portal.modular.audit.mapper.SysOperLogMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 操作审计写入器：独立短事务 + SM3 链式哈希（prev_hash → row_hash），链尖用 FOR UPDATE 锁防并发断链；与 本项目 端同表同链法。
 *
 * <p>哈希算法统一由 {@link AuditHash} 提供（V2 长度前缀），避免各端重复实现。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuditOperLogWriter {

    private final SysOperLogMapper sysOperLogMapper;

    /**
     * 组装链式哈希并落库；独立事务，审计失败不影响业务结果。
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void write(SysOperLog row) {
        // 1. 锁链尖取 prev；查询失败不写空 prev 断链
        String prev = sysOperLogMapper.selectLastRowHashForUpdate();
        row.setPrevHash(prev == null ? "" : prev);
        // 2. 本行（V2 长度前缀，prevHash 末位，不含 createdAt）
        row.setHashVersion(2);
        row.setRowHash(
                AuditHash.operV2(
                        String.valueOf(row.getUserId() == null ? 0L : row.getUserId()),
                        row.getUsername(),
                        row.getModule(),
                        row.getAction(),
                        row.getMethod(),
                        row.getPath(),
                        row.getReqBody(),
                        row.getIp(),
                        String.valueOf(row.getLatencyMs() == null ? 0 : row.getLatencyMs()),
                        row.getResult(),
                        row.getMessage(),
                        row.getPrevHash()));
        // 3. 插入本行（链延伸）
        sysOperLogMapper.insert(row);
    }
}
