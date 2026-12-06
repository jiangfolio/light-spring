package com.jiangbyte.light.system.modular.audit.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jiangbyte.light.common.page.PageResult;
import com.jiangbyte.light.system.core.support.AuditSupport;
import com.jiangbyte.light.system.core.support.CurrentUser;
import com.jiangbyte.light.system.core.support.DateText;
import com.jiangbyte.light.system.core.support.Pages;
import com.jiangbyte.light.system.modular.audit.dto.AuditDtos.AuditOperExportQuery;
import com.jiangbyte.light.system.modular.audit.dto.AuditDtos.AuditOperItem;
import com.jiangbyte.light.system.modular.audit.dto.AuditDtos.AuditOperMyPageQuery;
import com.jiangbyte.light.system.modular.audit.dto.AuditDtos.AuditOperPageQuery;
import com.jiangbyte.light.system.modular.audit.entity.SysOperLog;
import com.jiangbyte.light.system.modular.audit.mapper.SysOperLogMapper;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** 操作审计：分页与导出行拉取。 */
@Service
@RequiredArgsConstructor
public class AuditOperService {

  /** 导出单次拉取上限（有界）。 */
  static final int EXPORT_LIMIT = 50000;

  private final SysOperLogMapper operLogMapper;

  /** 操作日志分页（用户名 / 模块 / 结果过滤）。 */
  public PageResult<AuditOperItem> page(AuditOperPageQuery query) {
    // 1. 解析分页参数
    var page = Pages.of(query.getPage(), query.getPage_size());
    // 2. 组装过滤条件
    LambdaQueryWrapper<SysOperLog> wrapper =
        new LambdaQueryWrapper<SysOperLog>()
            .like(
                StrUtil.isNotBlank(query.getUsername()),
                SysOperLog::getUsername,
                query.getUsername())
            .eq(StrUtil.isNotBlank(query.getModule()), SysOperLog::getModule, query.getModule())
            .eq(StrUtil.isNotBlank(query.getResult()), SysOperLog::getResult, query.getResult())
            .orderByDesc(SysOperLog::getId);
    Page<SysOperLog> result =
        operLogMapper.selectPage(new Page<>(page.page(), page.pageSize()), wrapper);
    return PageResult.of(
        result.getRecords().stream().map(AuditOperService::toItem).toList(),
        page.page(),
        page.pageSize(),
        result.getTotal());
  }

  /** 我的操作日志分页（user_id 固定当前登录人）。 */
  public PageResult<AuditOperItem> myPage(AuditOperMyPageQuery query) {
    // 1. 解析分页参数
    var page = Pages.of(query.getPage(), query.getPage_size());
    // 2. 组装过滤条件（user_id 强制当前登录人）
    LambdaQueryWrapper<SysOperLog> wrapper =
        new LambdaQueryWrapper<SysOperLog>()
            .eq(SysOperLog::getUserId, CurrentUser.userId())
            .eq(StrUtil.isNotBlank(query.getModule()), SysOperLog::getModule, query.getModule())
            .eq(StrUtil.isNotBlank(query.getResult()), SysOperLog::getResult, query.getResult())
            .orderByDesc(SysOperLog::getId);
    Page<SysOperLog> result =
        operLogMapper.selectPage(new Page<>(page.page(), page.pageSize()), wrapper);
    return PageResult.of(
        result.getRecords().stream().map(AuditOperService::toItem).toList(),
        page.page(),
        page.pageSize(),
        result.getTotal());
  }

  /** 按导出条件拉取行（时间半开区间 [from, to)，有界上限）。 */
  public List<SysOperLog> exportRows(AuditOperExportQuery query) {
    // 1. 组装过滤条件
    LambdaQueryWrapper<SysOperLog> wrapper =
        new LambdaQueryWrapper<SysOperLog>()
            .like(
                StrUtil.isNotBlank(query.getUsername()),
                SysOperLog::getUsername,
                query.getUsername())
            .eq(StrUtil.isNotBlank(query.getModule()), SysOperLog::getModule, query.getModule())
            .eq(StrUtil.isNotBlank(query.getResult()), SysOperLog::getResult, query.getResult());
    LocalDateTime begin = DateText.parse(query.getCreated_from());
    LocalDateTime end = DateText.parse(query.getCreated_to());
    wrapper.ge(begin != null, SysOperLog::getCreatedAt, begin);
    wrapper.lt(end != null, SysOperLog::getCreatedAt, end);
    // 2. 按 id 倒序导出并施加有界上限
    wrapper.orderByDesc(SysOperLog::getId).last("LIMIT " + EXPORT_LIMIT);
    return operLogMapper.selectList(wrapper);
  }

  /** SysOperLog → AuditOperItem。 */
  public static AuditOperItem toItem(SysOperLog row) {
    AuditOperItem item = new AuditOperItem();
    item.setId(String.valueOf(row.getId()));
    item.setUserId(String.valueOf(row.getUserId()));
    item.setUsername(row.getUsername());
    item.setModule(row.getModule());
    item.setAction(row.getAction());
    item.setMethod(row.getMethod());
    item.setPath(row.getPath());
    item.setReqBody(row.getReqBody());
    item.setIp(row.getIp());
    item.setLatencyMs(String.valueOf(row.getLatencyMs()));
    item.setResult(row.getResult());
    item.setResultName(AuditSupport.resultName(row.getResult()));
    item.setMessage(row.getMessage());
    item.setCreatedAt(DateText.format(row.getCreatedAt()));
    return item;
  }
}
