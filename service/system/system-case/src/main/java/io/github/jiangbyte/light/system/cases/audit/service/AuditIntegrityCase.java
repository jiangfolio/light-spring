package io.github.jiangbyte.light.system.cases.audit.service;

import io.github.jiangbyte.light.system.api.audit.param.AuditIntegrityCheckParam;
import io.github.jiangbyte.light.system.api.audit.result.AuditIntegrityCheckResult;
import io.github.jiangbyte.light.system.domain.audit.adapter.repository.IAuditRepository;
import io.github.jiangbyte.light.system.domain.audit.service.IAuditService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 审计完整性巡检：抽检近期登录/操作日志的 SM3 哈希链。
 */
@Service
@RequiredArgsConstructor
public class AuditIntegrityCase implements IAuditIntegrityCase {

    private final IAuditRepository repository;
    private final IAuditService domain;

    /**
     * 抽检两张审计表近期哈希链。
     */
    @Override
    public AuditIntegrityCheckResult check(AuditIntegrityCheckParam query) {
        // 1. 解析抽检条数（默认 200，上限 2000）
        int limit = domain.resolveIntegrityLimit(query.getLimit());
        // 2. 分别抽检登录与操作日志链
        IAuditService.IntegrityResult loginResult = checkLogin(limit);
        IAuditService.IntegrityResult operResult = checkOper(limit);
        // 3. 汇总结果（查询失败不得报完整）
        AuditIntegrityCheckResult resp = new AuditIntegrityCheckResult();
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

    /**
     * 查询失败时按「未通过」返回，避免误报完整。
     */
    private IAuditService.IntegrityResult checkLogin(int limit) {
        try {
            return domain.checkLoginIntegrity(repository.recentLoginLogs(limit));
        } catch (Exception ex) {
            return new IAuditService.IntegrityResult(
                    false, 0, "审计日志查询失败：" + ex.getMessage());
        }
    }

    /**
     * 查询失败时按「未通过」返回，避免误报完整。
     */
    private IAuditService.IntegrityResult checkOper(int limit) {
        try {
            return domain.checkOperIntegrity(repository.recentOperLogs(limit));
        } catch (Exception ex) {
            return new IAuditService.IntegrityResult(
                    false, 0, "审计日志查询失败：" + ex.getMessage());
        }
    }
}
