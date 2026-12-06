package com.jiangbyte.light.system.modular.notice.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jiangbyte.light.common.exception.BizException;
import com.jiangbyte.light.common.page.PageResult;
import com.jiangbyte.light.system.core.dto.CommonDtos.IdResp;
import com.jiangbyte.light.system.core.dto.CommonDtos.IdsReq;
import com.jiangbyte.light.system.core.support.CurrentUser;
import com.jiangbyte.light.system.core.support.DateText;
import com.jiangbyte.light.system.core.support.Numbers;
import com.jiangbyte.light.system.core.support.Pages;
import com.jiangbyte.light.system.modular.notice.dto.NoticeDtos.NoticeCreateReq;
import com.jiangbyte.light.system.modular.notice.dto.NoticeDtos.NoticeDetailQuery;
import com.jiangbyte.light.system.modular.notice.dto.NoticeDtos.NoticeInfo;
import com.jiangbyte.light.system.modular.notice.dto.NoticeDtos.NoticePageQuery;
import com.jiangbyte.light.system.modular.notice.dto.NoticeDtos.NoticeUpdateReq;
import com.jiangbyte.light.system.modular.notice.entity.SysNotice;
import com.jiangbyte.light.system.modular.notice.mapper.SysNoticeMapper;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** 通知公告管理：草稿维护与发布流转。 */
@Service
@RequiredArgsConstructor
public class NoticeService {

  private static final Set<String> SIDES = Set.of("admin", "portal");
  private static final Set<Integer> TYPES = Set.of(1, 2);

  /** 状态：0草稿 1已发布。 */
  private static final int STATUS_DRAFT = 0;

  private static final int STATUS_PUBLISHED = 1;

  private final SysNoticeMapper noticeMapper;

  /** 创建公告：默认草稿态。 */
  public IdResp create(NoticeCreateReq req) {
    // 1. 校验类型与端侧枚举
    int type = Numbers.toInt(req.getType(), "type", 0);
    assertType(type);
    String side = req.getSide().trim();
    assertSide(side);
    // 2. 落库（草稿态）
    long operator = CurrentUser.userId();
    SysNotice notice = new SysNotice();
    notice.setTitle(req.getTitle().trim());
    notice.setContent(req.getContent());
    notice.setType(type);
    notice.setStatus(STATUS_DRAFT);
    notice.setSide(side);
    notice.setSort(Numbers.toInt(req.getSort(), "sort", 0));
    notice.setRemark(StrUtil.blankToDefault(req.getRemark(), ""));
    notice.setCreatedBy(operator);
    notice.setUpdatedBy(operator);
    noticeMapper.insert(notice);
    IdResp resp = new IdResp();
    resp.setId(String.valueOf(notice.getId()));
    return resp;
  }

  /** 删除公告。 */
  public void delete(IdsReq req) {
    // 1. 解析并校验存在性
    List<Long> ids = Numbers.parseIds(req.getIds(), 1000);
    if (ids.isEmpty()) {
      throw BizException.badRequest("缺少 ids");
    }
    List<SysNotice> notices = new ArrayList<>();
    for (int i = 0; i < ids.size(); i += 500) {
      notices.addAll(noticeMapper.selectByIds(ids.subList(i, Math.min(i + 500, ids.size()))));
    }
    if (notices.size() != ids.size()) {
      throw BizException.badRequest("公告不存在");
    }
    // 2. 分批删除
    for (int i = 0; i < ids.size(); i += 500) {
      noticeMapper.deleteByIds(ids.subList(i, Math.min(i + 500, ids.size())));
    }
  }

  /** 公告详情。 */
  public NoticeInfo detail(NoticeDetailQuery query) {
    long id = Numbers.requireLong(query.getId(), "id");
    SysNotice notice = noticeMapper.selectById(id);
    if (notice == null) {
      throw BizException.badRequest("公告不存在");
    }
    return toInfo(notice);
  }

  /** 管理端公告分页（全状态）。 */
  public PageResult<NoticeInfo> page(NoticePageQuery query) {
    // 1. 解析分页参数并组装过滤条件
    var page = Pages.of(query.getPage(), query.getPage_size());
    LambdaQueryWrapper<SysNotice> wrapper =
        new LambdaQueryWrapper<SysNotice>()
            .eq(StrUtil.isNotBlank(query.getSide()), SysNotice::getSide, query.getSide())
            .like(StrUtil.isNotBlank(query.getTitle()), SysNotice::getTitle, query.getTitle())
            .eq(
                StrUtil.isNotBlank(query.getType()),
                SysNotice::getType,
                Numbers.toInt(query.getType(), "type", 1))
            .eq(
                StrUtil.isNotBlank(query.getStatus()),
                SysNotice::getStatus,
                Numbers.toInt(query.getStatus(), "status", 1))
            .orderByAsc(SysNotice::getSort)
            .orderByDesc(SysNotice::getId);
    Page<SysNotice> result =
        noticeMapper.selectPage(new Page<>(page.page(), page.pageSize()), wrapper);
    return PageResult.of(
        result.getRecords().stream().map(this::toInfo).toList(),
        page.page(),
        page.pageSize(),
        result.getTotal());
  }

  /** 更新公告：状态首次流转为已发布时记录发布时间。 */
  public void update(NoticeUpdateReq req) {
    // 1. 存在性校验
    long id = Numbers.requireLong(req.getId(), "id");
    SysNotice exist = noticeMapper.selectById(id);
    if (exist == null) {
      throw BizException.badRequest("公告不存在");
    }
    // 2. 类型与端侧校验
    if (StrUtil.isNotBlank(req.getType())) {
      assertType(Numbers.toInt(req.getType(), "type", 0));
    }
    if (StrUtil.isNotBlank(req.getSide())) {
      assertSide(req.getSide().trim());
    }
    // 3. 按需更新
    SysNotice patch = new SysNotice();
    patch.setId(id);
    patch.setTitle(StrUtil.blankToDefault(req.getTitle(), null));
    patch.setContent(StrUtil.blankToDefault(req.getContent(), null));
    patch.setType(StrUtil.isBlank(req.getType()) ? null : Numbers.toInt(req.getType(), "type", 0));
    patch.setSide(StrUtil.blankToDefault(req.getSide(), null));
    patch.setSort(StrUtil.isBlank(req.getSort()) ? null : Numbers.toInt(req.getSort(), "sort", 0));
    patch.setRemark(StrUtil.blankToDefault(req.getRemark(), null));
    patch.setUpdatedBy(CurrentUser.userId());
    noticeMapper.updateById(patch);
    // 4. 状态流转：草稿 → 已发布时补发布时间（已发布保持原时间）
    if (StrUtil.isNotBlank(req.getStatus())) {
      int status = Numbers.toInt(req.getStatus(), "status", STATUS_DRAFT);
      assertStatus(status);
      SysNotice statusPatch = new SysNotice();
      statusPatch.setId(id);
      statusPatch.setStatus(status);
      statusPatch.setUpdatedBy(CurrentUser.userId());
      if (status == STATUS_PUBLISHED && exist.getStatus() != STATUS_PUBLISHED) {
        statusPatch.setPublishAt(LocalDateTime.now());
      }
      noticeMapper.updateById(statusPatch);
    }
  }

  private void assertType(int type) {
    if (!TYPES.contains(type)) {
      throw BizException.badRequest("公告类型仅支持 1通知 2公告");
    }
  }

  private void assertSide(String side) {
    if (!SIDES.contains(side)) {
      throw BizException.badRequest("端侧仅支持 admin/portal");
    }
  }

  private void assertStatus(int status) {
    if (status != STATUS_DRAFT && status != STATUS_PUBLISHED) {
      throw BizException.badRequest("状态仅支持 0草稿 1已发布");
    }
  }

  /** SysNotice → NoticeInfo（notice.published 复用）。 */
  public NoticeInfo toInfo(SysNotice notice) {
    NoticeInfo info = new NoticeInfo();
    info.setId(String.valueOf(notice.getId()));
    info.setTitle(notice.getTitle());
    info.setContent(notice.getContent());
    info.setType(String.valueOf(notice.getType()));
    info.setStatus(String.valueOf(notice.getStatus()));
    info.setSide(notice.getSide());
    info.setSort(String.valueOf(notice.getSort()));
    info.setPublishAt(DateText.format(notice.getPublishAt()));
    info.setRemark(notice.getRemark());
    info.setCreatedBy(String.valueOf(notice.getCreatedBy()));
    info.setUpdatedBy(String.valueOf(notice.getUpdatedBy()));
    info.setCreatedAt(DateText.format(notice.getCreatedAt()));
    info.setUpdatedAt(DateText.format(notice.getUpdatedAt()));
    return info;
  }
}
