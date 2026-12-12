package io.github.jiangbyte.light.system.cases.audit.service;

import io.github.jiangbyte.light.system.api.audit.dto.AuditLoginExportQuery;
import io.github.jiangbyte.light.system.api.audit.dto.AuditLoginItem;
import io.github.jiangbyte.light.system.api.audit.dto.AuditLoginMyPageQuery;
import io.github.jiangbyte.light.system.api.audit.dto.AuditLoginPageQuery;
import io.github.jiangbyte.light.system.domain.audit.model.entity.LoginLogEntity;
import io.github.jiangbyte.light.types.page.PageResult;

import java.util.List;

/**
 * 登录审计用例契约：分页与导出行拉取。
 */
public interface IAuditLoginCase {

    /**
     * 登录日志分页（用户名 / 结果过滤）。
     */
    PageResult<AuditLoginItem> page(AuditLoginPageQuery query);

    /**
     * 我的登录日志分页（按 user_id 过滤：用户名可改、ID 不可变，对齐 gozero）。
     */
    PageResult<AuditLoginItem> myPage(AuditLoginMyPageQuery query);

    /**
     * 按导出条件拉取行（时间半开区间 [from, to) 必填，有界上限）。
     */
    List<LoginLogEntity> exportRows(AuditLoginExportQuery query);
}
