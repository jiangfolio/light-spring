package io.github.jiangbyte.light.system.modular.audit.service;

import io.github.jiangbyte.light.common.util.IdUtil;
import io.github.jiangbyte.light.system.core.support.AuditSupport;
import io.github.jiangbyte.light.system.modular.audit.dto.AuditIntegrityCheckQuery;
import io.github.jiangbyte.light.system.modular.audit.dto.AuditIntegrityCheckResp;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 审计完整性巡检：抽检近期登录/操作日志的 SM3 哈希链。
 */
@Service
@RequiredArgsConstructor
public class AuditIntegrityService {

    private static final int DEFAULT_LIMIT = 200;
    private static final int MAX_LIMIT = 2000;

    private final AuditSupport auditSupport;

    /**
     * 抽检两张审计表近期哈希链。
     */
    public AuditIntegrityCheckResp check(AuditIntegrityCheckQuery query) {
        // 1. 解析抽检条数（默认 200，上限 2000）
        int limit = IdUtil.toInt(query.getLimit(), "limit", DEFAULT_LIMIT);
        if (limit < 1) {
            limit = DEFAULT_LIMIT;
        }
        if (limit > MAX_LIMIT) {
            limit = MAX_LIMIT;
        }
        // 2. 分别抽检登录与操作日志链
        AuditSupport.IntegrityResult loginResult = auditSupport.checkIntegrity(true, limit);
        AuditSupport.IntegrityResult operResult = auditSupport.checkIntegrity(false, limit);
        // 3. 汇总结果（查询失败不得报完整）
        AuditIntegrityCheckResp resp = new AuditIntegrityCheckResp();
        resp.setLoginOk(loginResult.ok() ? "1" : "0");
        resp.setOperOk(operResult.ok() ? "1" : "0");
        resp.setLoginChecked(String.valueOf(loginResult.checked()));
        resp.setOperChecked(String.valueOf(operResult.checked()));
        resp.setMessage(
                (loginResult.ok() ? "登录日志链校验通过" : "登录日志异常")
                        + "；"
                        + (operResult.ok() ? "操作日志链校验通过" : "操作日志异常")
                        + "（"
                        + loginResult.message()
                        + "；"
                        + operResult.message()
                        + "）");
        return resp;
    }
}
