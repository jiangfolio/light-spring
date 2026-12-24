package io.github.jiangbyte.light.portal.domain.audit.service;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.portal.domain.audit.adapter.port.IAuditHashPort;
import io.github.jiangbyte.light.portal.domain.audit.model.entity.LoginLogEntity;
import io.github.jiangbyte.light.portal.domain.audit.model.entity.OperLogEntity;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 审计领域服务实现（纯规则，哈希算法经端口注入）。
 */
@Service
@RequiredArgsConstructor
public class AuditService implements IAuditService {

    /**
     * 长度前缀哈希算法版本
     */
    private static final int HASH_VERSION_LENGTH_PREFIXED = 2;

    private final IAuditHashPort auditHashPort;

    @Override
    public String truncate(String value, int maxLength) {
        return StrUtil.maxLength(StrUtil.blankToDefault(value, ""), maxLength);
    }

    @Override
    public void sealLogin(LoginLogEntity row, String prevHash) {
        row.setPrevHash(prevHash == null ? "" : prevHash);
        row.setHashVersion(HASH_VERSION_LENGTH_PREFIXED);
        row.setRowHash(
                auditHashPort.loginV2(
                        String.valueOf(row.getUserId() == null ? 0L : row.getUserId()),
                        row.getUsername(),
                        row.getIp(),
                        row.getUserAgent(),
                        row.getResult(),
                        row.getMessage(),
                        row.getPrevHash()));
    }

    @Override
    public void sealOper(OperLogEntity row, String prevHash) {
        row.setPrevHash(prevHash == null ? "" : prevHash);
        row.setHashVersion(HASH_VERSION_LENGTH_PREFIXED);
        row.setRowHash(
                auditHashPort.operV2(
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
    }

    @Override
    public long retryDelaySeconds(int attempts) {
        return Math.min(1L << Math.min(Math.max(attempts - 1, 0), 8), 300L);
    }
}
