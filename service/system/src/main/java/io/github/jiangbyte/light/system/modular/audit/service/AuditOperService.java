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
import io.github.jiangbyte.light.system.modular.audit.param.AuditOperExportParam;
import io.github.jiangbyte.light.system.modular.audit.result.AuditOperResult;
import io.github.jiangbyte.light.system.modular.audit.param.AuditOperMyPageParam;
import io.github.jiangbyte.light.system.modular.audit.param.AuditOperPageParam;
import io.github.jiangbyte.light.system.modular.audit.entity.SysOperLog;
import io.github.jiangbyte.light.system.modular.audit.mapper.SysOperLogMapper;

import java.time.LocalDateTime;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 操作审计：分页与导出行拉取。
 */
@Service
@RequiredArgsConstructor
public class AuditOperService {

    /**
     * 导出单次拉取上限（有界）。
     */
    static final int EXPORT_LIMIT = 50000;

    private final SysOperLogMapper operLogMapper;

    /**
     * 操作日志分页（用户名 / 模块 / 结果过滤）。
     */
    public PageResult<AuditOperResult> page(AuditOperPageParam query) {
        // 1. 解析分页参数
        var page = PageParam.of(query.getPage(), query.getPage_size());
        // 2. 组装过滤条件
        LambdaQueryWrapper<SysOperLog> wrapper =
                new LambdaQueryWrapper<SysOperLog>()
                        .like(
                                StrUtil.isNotBlank(query.getUsername()),
                                SysOperLog::getUsername,
                                query.getUsername())
                        .eq(StrUtil.isNotBlank(query.getModule()), SysOperLog::getModule, query.getModule())
                        .eq(query.getResult() != null, SysOperLog::getResult, query.getResult())
                        .orderByDesc(SysOperLog::getId);
        Page<SysOperLog> result =
                operLogMapper.selectPage(new Page<>(page.page(), page.pageSize()), wrapper);
        return PageResult.of(
                result.getRecords().stream().map(this::toOperAuditItem).toList(),
                page.page(),
                page.pageSize(),
                result.getTotal());
    }

    /**
     * 我的操作日志分页（user_id 固定当前登录人）。
     */
    public PageResult<AuditOperResult> myPage(AuditOperMyPageParam query) {
        // 1. 解析分页参数
        var page = PageParam.of(query.getPage(), query.getPage_size());
        // 2. 组装过滤条件（user_id 强制当前登录人）
        LambdaQueryWrapper<SysOperLog> wrapper =
                new LambdaQueryWrapper<SysOperLog>()
                        .eq(SysOperLog::getUserId, CurrentUser.userId())
                        .eq(StrUtil.isNotBlank(query.getModule()), SysOperLog::getModule, query.getModule())
                        .eq(query.getResult() != null, SysOperLog::getResult, query.getResult())
                        .orderByDesc(SysOperLog::getId);
        Page<SysOperLog> result =
                operLogMapper.selectPage(new Page<>(page.page(), page.pageSize()), wrapper);
        return PageResult.of(
                result.getRecords().stream().map(this::toOperAuditItem).toList(),
                page.page(),
                page.pageSize(),
                result.getTotal());
    }

    /**
     * 按导出条件拉取行（时间半开区间 [from, to) 必填、跨度≤31 天，有界上限）。
     */
    public List<SysOperLog> exportRows(AuditOperExportParam query) {
        // 1. 导出必须带时间窗，避免全表扫
        if (StrUtil.isBlank(query.getCreated_from()) || StrUtil.isBlank(query.getCreated_to())) {
            throw BizException.badRequest("created_from 与 created_to 不能为空");
        }
        LocalDateTime begin = TimeUtil.parse(query.getCreated_from());
        LocalDateTime end = TimeUtil.parse(query.getCreated_to());
        if (begin == null || end == null) {
            throw BizException.badRequest("时间格式无效");
        }
        if (!end.isAfter(begin)) {
            throw BizException.badRequest("created_to 须晚于 created_from");
        }
        if (java.time.Duration.between(begin, end).toDays() > 31) {
            throw BizException.badRequest("导出时间跨度不能超过 31 天");
        }
        // 2. 组装过滤条件
        LambdaQueryWrapper<SysOperLog> wrapper =
                new LambdaQueryWrapper<SysOperLog>()
                        .like(
                                StrUtil.isNotBlank(query.getUsername()),
                                SysOperLog::getUsername,
                                query.getUsername())
                        .eq(StrUtil.isNotBlank(query.getModule()), SysOperLog::getModule, query.getModule())
                        .eq(query.getResult() != null, SysOperLog::getResult, query.getResult());
        wrapper.ge(SysOperLog::getCreatedAt, begin);
        wrapper.lt(SysOperLog::getCreatedAt, end);
        // 3. 按 id 倒序导出并施加有界上限（分页取首屏，不做 count）
        wrapper.orderByDesc(SysOperLog::getId);
        return operLogMapper.selectPage(new Page<>(1, EXPORT_LIMIT, false), wrapper).getRecords();
    }

    /**
     * 操作审计实体 → 出站 DTO（补齐结果中文名）。
     */
    public AuditOperResult toOperAuditItem(SysOperLog row) {
        AuditOperResult item = BeanUtil.toBean(row, AuditOperResult.class);
        item.setResultName(AuditSupport.resultName(row.getResult()));
        return item;
    }
}
