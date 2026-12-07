package io.github.jiangbyte.light.system.modular.audit.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.common.page.PageResult;
import io.github.jiangbyte.light.common.auth.CurrentUser;
import io.github.jiangbyte.light.common.util.TimeUtil;
import io.github.jiangbyte.light.common.page.PageQuery;
import io.github.jiangbyte.light.system.modular.audit.convert.AuditLoginConvert;
import io.github.jiangbyte.light.system.modular.audit.dto.AuditDtos.AuditLoginExportQuery;
import io.github.jiangbyte.light.system.modular.audit.dto.AuditDtos.AuditLoginItem;
import io.github.jiangbyte.light.system.modular.audit.dto.AuditDtos.AuditLoginMyPageQuery;
import io.github.jiangbyte.light.system.modular.audit.dto.AuditDtos.AuditLoginPageQuery;
import io.github.jiangbyte.light.system.modular.audit.entity.SysLoginLog;
import io.github.jiangbyte.light.system.modular.audit.mapper.SysLoginLogMapper;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** 登录审计：分页与导出行拉取。 */
@Service
@RequiredArgsConstructor
public class AuditLoginService {

  /** 导出单次拉取上限（有界，超大导出需按时间/键集切片）。 */
  static final int EXPORT_LIMIT = 50000;

  private final SysLoginLogMapper loginLogMapper;
  private final AuditLoginConvert auditLoginConvert;

  /** 登录日志分页（用户名 / 结果过滤）。 */
  public PageResult<AuditLoginItem> page(AuditLoginPageQuery query) {
    // 1. 解析分页参数
    var page = PageQuery.of(query.getPage(), query.getPage_size());
    // 2. 组装过滤条件
    LambdaQueryWrapper<SysLoginLog> wrapper =
        new LambdaQueryWrapper<SysLoginLog>()
            .like(
                StrUtil.isNotBlank(query.getUsername()),
                SysLoginLog::getUsername,
                query.getUsername())
            .eq(StrUtil.isNotBlank(query.getResult()), SysLoginLog::getResult, query.getResult())
            .orderByDesc(SysLoginLog::getId);
    Page<SysLoginLog> result =
        loginLogMapper.selectPage(new Page<>(page.page(), page.pageSize()), wrapper);
    return PageResult.of(
        result.getRecords().stream().map(auditLoginConvert::toItem).toList(),
        page.page(),
        page.pageSize(),
        result.getTotal());
  }

  /** 我的登录日志分页（用户名固定取当前登录人）。 */
  public PageResult<AuditLoginItem> myPage(AuditLoginMyPageQuery query) {
    // 1. 复用分页条件，用户名强制当前登录人
    AuditLoginPageQuery inner = new AuditLoginPageQuery();
    inner.setPage(query.getPage());
    inner.setPage_size(query.getPage_size());
    inner.setUsername(CurrentUser.username());
    inner.setResult(query.getResult());
    return page(inner);
  }

  /** 按导出条件拉取行（时间半开区间 [from, to) 必填，有界上限）。 */
  public List<SysLoginLog> exportRows(AuditLoginExportQuery query) {
    // 1. 导出必须带时间窗，避免全表扫
    if (StrUtil.isBlank(query.getCreated_from()) || StrUtil.isBlank(query.getCreated_to())) {
      throw BizException.badRequest("created_from 与 created_to 不能为空");
    }
    LocalDateTime begin = TimeUtil.parse(query.getCreated_from());
    LocalDateTime end = TimeUtil.parse(query.getCreated_to());
    if (begin == null || end == null) {
      throw BizException.badRequest("时间格式无效");
    }
    // 2. 组装过滤条件
    LambdaQueryWrapper<SysLoginLog> wrapper =
        new LambdaQueryWrapper<SysLoginLog>()
            .like(
                StrUtil.isNotBlank(query.getUsername()),
                SysLoginLog::getUsername,
                query.getUsername())
            .eq(StrUtil.isNotBlank(query.getResult()), SysLoginLog::getResult, query.getResult());
    wrapper.ge(SysLoginLog::getCreatedAt, begin);
    wrapper.lt(SysLoginLog::getCreatedAt, end);
    // 3. 按 id 倒序导出并施加有界上限
    wrapper.orderByDesc(SysLoginLog::getId).last("LIMIT " + EXPORT_LIMIT);
    return loginLogMapper.selectList(wrapper);
  }

}
