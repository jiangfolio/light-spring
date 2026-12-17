package io.github.jiangbyte.light.system.modular.audit.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.auth.CurrentUser;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.common.page.PageParam;
import io.github.jiangbyte.light.common.page.PageResult;
import io.github.jiangbyte.light.common.util.TimeUtil;
import cn.hutool.core.bean.BeanUtil;
import io.github.jiangbyte.light.system.core.support.AuditSupport;
import io.github.jiangbyte.light.system.modular.audit.param.AuditLoginExportParam;
import io.github.jiangbyte.light.system.modular.audit.result.AuditLoginResult;
import io.github.jiangbyte.light.system.modular.audit.param.AuditLoginMyPageParam;
import io.github.jiangbyte.light.system.modular.audit.param.AuditLoginPageParam;
import io.github.jiangbyte.light.system.modular.audit.entity.SysLoginLog;
import io.github.jiangbyte.light.system.modular.audit.mapper.SysLoginLogMapper;

import java.time.LocalDateTime;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 登录审计：分页与导出行拉取。
 */
@Service
@RequiredArgsConstructor
public class AuditLoginService {

    /**
     * 导出单次拉取上限（有界，超大导出需按时间/键集切片）。
     */
    static final int EXPORT_LIMIT = 50000;

    private final SysLoginLogMapper loginLogMapper;
    /**
     * 登录日志分页（用户名 / 结果过滤）。
     */
    public PageResult<AuditLoginResult> page(AuditLoginPageParam query) {
        // 1. 解析分页参数
        var page = PageParam.of(query.getPage(), query.getPage_size());
        // 2. 组装过滤条件
        LambdaQueryWrapper<SysLoginLog> wrapper =
                new LambdaQueryWrapper<SysLoginLog>()
                        .like(
                                StrUtil.isNotBlank(query.getUsername()),
                                SysLoginLog::getUsername,
                                query.getUsername())
                        .eq(query.getResult() != null, SysLoginLog::getResult, query.getResult())
                        .orderByDesc(SysLoginLog::getId);
        Page<SysLoginLog> result =
                loginLogMapper.selectPage(new Page<>(page.page(), page.pageSize()), wrapper);
        return PageResult.of(
                result.getRecords().stream().map(this::toLoginAuditItem).toList(),
                page.page(),
                page.pageSize(),
                result.getTotal());
    }

    /**
     * 我的登录日志分页（按 user_id 过滤：用户名可改、ID 不可变，对齐 gozero）。
     */
    public PageResult<AuditLoginResult> myPage(AuditLoginMyPageParam query) {
        var page = PageParam.of(query.getPage(), query.getPage_size());
        long userId = CurrentUser.userId();
        LambdaQueryWrapper<SysLoginLog> wrapper =
                new LambdaQueryWrapper<SysLoginLog>()
                        .eq(SysLoginLog::getUserId, userId)
                        .eq(query.getResult() != null, SysLoginLog::getResult, query.getResult())
                        .orderByDesc(SysLoginLog::getId);
        Page<SysLoginLog> result =
                loginLogMapper.selectPage(new Page<>(page.page(), page.pageSize()), wrapper);
        return PageResult.of(
                result.getRecords().stream().map(this::toLoginAuditItem).toList(),
                page.page(),
                page.pageSize(),
                result.getTotal());
    }

    /**
     * 按导出条件拉取行（时间半开区间 [from, to) 必填，有界上限）。
     */
    public List<SysLoginLog> exportRows(AuditLoginExportParam query) {
        // 1. 导出必须带时间窗，避免全表扫
        if (StrUtil.isBlank(query.getCreated_from()) || StrUtil.isBlank(query.getCreated_to())) {
            throw BizException.badRequest("created_from 与 created_to 不能为空");
        }
        LocalDateTime begin = TimeUtil.parse(query.getCreated_from());
        LocalDateTime end = TimeUtil.parse(query.getCreated_to());
        if (begin == null || end == null) {
            throw BizException.badRequest("时间格式无效");
        }
        // 1.1 时间窗校验：to > from 且跨度不超过 31 天（对齐 gozero）
        if (!end.isAfter(begin)) {
            throw BizException.badRequest("created_to 须晚于 created_from");
        }
        if (java.time.Duration.between(begin, end).toDays() > 31) {
            throw BizException.badRequest("导出时间跨度不能超过 31 天");
        }
        // 2. 组装过滤条件
        LambdaQueryWrapper<SysLoginLog> wrapper =
                new LambdaQueryWrapper<SysLoginLog>()
                        .like(
                                StrUtil.isNotBlank(query.getUsername()),
                                SysLoginLog::getUsername,
                                query.getUsername())
                        .eq(query.getResult() != null, SysLoginLog::getResult, query.getResult());
        wrapper.ge(SysLoginLog::getCreatedAt, begin);
        wrapper.lt(SysLoginLog::getCreatedAt, end);
        // 3. 按 id 倒序导出并施加有界上限（分页取首屏，不做 count）
        wrapper.orderByDesc(SysLoginLog::getId);
        return loginLogMapper.selectPage(new Page<>(1, EXPORT_LIMIT, false), wrapper).getRecords();
    }

    /**
     * 登录审计实体 → 出站 DTO（补齐结果中文名）。
     */
    public AuditLoginResult toLoginAuditItem(SysLoginLog row) {
        AuditLoginResult item = BeanUtil.toBean(row, AuditLoginResult.class);
        item.setResultName(AuditSupport.resultName(row.getResult()));
        return item;
    }
}
