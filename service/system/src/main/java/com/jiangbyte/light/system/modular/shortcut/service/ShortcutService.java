package com.jiangbyte.light.system.modular.shortcut.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jiangbyte.light.common.exception.BizException;
import com.jiangbyte.light.system.core.dto.CommonDtos.IdResp;
import com.jiangbyte.light.system.core.dto.CommonDtos.IdsReq;
import com.jiangbyte.light.system.core.support.CurrentUser;
import com.jiangbyte.light.system.core.support.DateText;
import com.jiangbyte.light.system.core.support.Numbers;
import com.jiangbyte.light.system.modular.resource.entity.SysResource;
import com.jiangbyte.light.system.modular.resource.mapper.SysResourceMapper;
import com.jiangbyte.light.system.modular.shortcut.dto.ShortcutDtos.ShortcutCreateReq;
import com.jiangbyte.light.system.modular.shortcut.dto.ShortcutDtos.ShortcutItem;
import com.jiangbyte.light.system.modular.shortcut.dto.ShortcutDtos.ShortcutListResp;
import com.jiangbyte.light.system.modular.shortcut.dto.ShortcutDtos.ShortcutUpdateReq;
import com.jiangbyte.light.system.modular.shortcut.entity.SysShortcut;
import com.jiangbyte.light.system.modular.shortcut.mapper.SysShortcutMapper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 快捷入口：当前登录人工作台菜单收藏（有界：受唯一约束与菜单规模约束）。 */
@Service
@RequiredArgsConstructor
public class ShortcutService {

  private final SysShortcutMapper shortcutMapper;
  private final SysResourceMapper resourceMapper;

  /** 创建快捷入口：资源存在 + 本人唯一（uk 兜底，重复直接拒绝）。 */
  public IdResp create(ShortcutCreateReq req) {
    long operator = CurrentUser.userId();
    // 1. 校验目标资源存在
    long resourceId = Numbers.requireLong(req.getResourceId(), "resource_id");
    if (resourceMapper.selectById(resourceId) == null) {
      throw BizException.badRequest("资源不存在");
    }
    // 2. 本人维度唯一（uk_user_shortcut_resource 兜底）
    Long exists =
        shortcutMapper.selectCount(
            new LambdaQueryWrapper<SysShortcut>()
                .eq(SysShortcut::getUserId, operator)
                .eq(SysShortcut::getResourceId, resourceId));
    if (exists != null && exists > 0) {
      throw BizException.badRequest("该资源已在快捷入口中");
    }
    // 3. 落库
    SysShortcut shortcut = new SysShortcut();
    shortcut.setUserId(operator);
    shortcut.setResourceId(resourceId);
    shortcut.setSort(Numbers.toInt(req.getSort(), "sort", 0));
    shortcut.setCreatedBy(operator);
    shortcut.setUpdatedBy(operator);
    shortcutMapper.insert(shortcut);
    IdResp resp = new IdResp();
    resp.setId(String.valueOf(shortcut.getId()));
    return resp;
  }

  /** 删除快捷入口（仅本人记录）。 */
  public void delete(IdsReq req) {
    // 1. 解析并删除本人记录
    List<Long> ids = Numbers.parseIds(req.getIds(), 1000);
    if (ids.isEmpty()) {
      throw BizException.badRequest("缺少 ids");
    }
    shortcutMapper.delete(
        new LambdaQueryWrapper<SysShortcut>()
            .eq(SysShortcut::getUserId, CurrentUser.userId())
            .in(SysShortcut::getId, ids));
  }

  /** 当前用户快捷入口列表（关联资源名/路径/图标，登录即可）。 */
  public ShortcutListResp list() {
    long userId = CurrentUser.userId();
    // 1. 取本人快捷入口（按 sort 升序）
    List<SysShortcut> shortcuts =
        shortcutMapper.selectList(
            new LambdaQueryWrapper<SysShortcut>()
                .eq(SysShortcut::getUserId, userId)
                .orderByAsc(SysShortcut::getSort)
                .orderByDesc(SysShortcut::getId));
    if (shortcuts.isEmpty()) {
      ShortcutListResp resp = new ShortcutListResp();
      resp.setItems(new ArrayList<>());
      return resp;
    }
    // 2. 批量补齐资源信息（500 一批，菜单规模有界）
    List<Long> resourceIds = shortcuts.stream().map(SysShortcut::getResourceId).toList();
    Map<Long, SysResource> resources = new HashMap<>();
    for (int i = 0; i < resourceIds.size(); i += 500) {
      List<Long> chunk = resourceIds.subList(i, Math.min(i + 500, resourceIds.size()));
      List<SysResource> rows =
          resourceMapper.selectList(
              new LambdaQueryWrapper<SysResource>().in(SysResource::getId, chunk));
      rows.forEach(row -> resources.put(row.getId(), row));
    }
    // 3. 组装响应（资源被删的保留占位，不静默丢行）
    List<ShortcutItem> items = new ArrayList<>(shortcuts.size());
    for (SysShortcut shortcut : shortcuts) {
      items.add(toItem(shortcut, resources.get(shortcut.getResourceId())));
    }
    ShortcutListResp resp = new ShortcutListResp();
    resp.setItems(items);
    return resp;
  }

  /** 更新快捷入口（仅本人记录；换资源时校验存在与唯一）。 */
  @Transactional(rollbackFor = Exception.class)
  public void update(ShortcutUpdateReq req) {
    long userId = CurrentUser.userId();
    // 1. 校验记录存在；他人记录 → 403
    long id = Numbers.requireLong(req.getId(), "id");
    SysShortcut exist = shortcutMapper.selectById(id);
    if (exist == null) {
      throw BizException.of(404, "快捷入口不存在");
    }
    if (exist.getUserId() == null || exist.getUserId() != userId) {
      throw BizException.forbidden("无权修改他人快捷入口");
    }
    // 2. 换资源时校验存在与本人唯一
    if (StrUtil.isNotBlank(req.getResourceId())) {
      long resourceId = Numbers.requireLong(req.getResourceId(), "resource_id");
      if (resourceMapper.selectById(resourceId) == null) {
        throw BizException.badRequest("资源不存在");
      }
      if (resourceId != exist.getResourceId()) {
        Long dup =
            shortcutMapper.selectCount(
                new LambdaQueryWrapper<SysShortcut>()
                    .eq(SysShortcut::getUserId, userId)
                    .eq(SysShortcut::getResourceId, resourceId));
        if (dup != null && dup > 0) {
          throw BizException.badRequest("该资源已在快捷入口中");
        }
      }
    }
    // 3. 按需更新
    SysShortcut patch = new SysShortcut();
    patch.setId(id);
    patch.setResourceId(
        StrUtil.isBlank(req.getResourceId())
            ? null
            : Numbers.requireLong(req.getResourceId(), "resource_id"));
    patch.setSort(StrUtil.isBlank(req.getSort()) ? null : Numbers.toInt(req.getSort(), "sort", 0));
    patch.setUpdatedBy(userId);
    shortcutMapper.updateById(patch);
  }

  private ShortcutItem toItem(SysShortcut shortcut, SysResource resource) {
    ShortcutItem item = new ShortcutItem();
    item.setId(String.valueOf(shortcut.getId()));
    item.setResourceId(String.valueOf(shortcut.getResourceId()));
    item.setTitle(resource == null ? "" : StrUtil.blankToDefault(resource.getName(), ""));
    item.setPath(resource == null ? "" : resource.getPath());
    item.setIcon(resource == null ? "" : resource.getIcon());
    item.setSort(String.valueOf(shortcut.getSort()));
    item.setCreatedAt(DateText.format(shortcut.getCreatedAt()));
    item.setUpdatedAt(DateText.format(shortcut.getUpdatedAt()));
    return item;
  }
}
