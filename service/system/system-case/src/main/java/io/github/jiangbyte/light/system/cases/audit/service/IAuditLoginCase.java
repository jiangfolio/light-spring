package io.github.jiangbyte.light.system.cases.audit.service;

import io.github.jiangbyte.light.system.api.audit.param.AuditLoginExportParam;
import io.github.jiangbyte.light.system.api.audit.result.AuditLoginResult;
import io.github.jiangbyte.light.system.api.audit.param.AuditLoginMyPageParam;
import io.github.jiangbyte.light.system.api.audit.param.AuditLoginPageParam;
import io.github.jiangbyte.light.system.domain.audit.model.entity.LoginLogEntity;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;

/**
 * 登录审计用例契约：分页与导出行拉取。
 */
public interface IAuditLoginCase {

    /**
     * 登录日志分页（用户名 / 结果过滤）。
     */
    Page<AuditLoginResult> page(Page<?> page, AuditLoginPageParam query);

    /**
     * 我的登录日志分页（按 user_id 过滤：用户名可改、ID 不可变，对齐 gozero）。
     */
    Page<AuditLoginResult> myPage(Page<?> page, AuditLoginMyPageParam query);

    /**
     * 按导出条件拉取行（时间半开区间 [from, to) 必填，有界上限）。
     */
    List<LoginLogEntity> exportRows(AuditLoginExportParam query);
}
