package com.jiangbyte.light.system.modular.resource.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jiangbyte.light.common.exception.BizException;
import com.jiangbyte.light.common.page.PageResult;
import com.jiangbyte.light.system.core.dto.CommonDtos.IdResp;
import com.jiangbyte.light.system.core.dto.CommonDtos.IdsReq;
import com.jiangbyte.light.system.core.perm.Perm;
import com.jiangbyte.light.system.core.support.CurrentUser;
import com.jiangbyte.light.system.core.support.DateText;
import com.jiangbyte.light.system.core.support.Numbers;
import com.jiangbyte.light.system.core.support.Pages;
import com.jiangbyte.light.system.modular.resource.dto.ResourceDtos.ResourceCreateReq;
import com.jiangbyte.light.system.modular.resource.dto.ResourceDtos.ResourceDetailQuery;
import com.jiangbyte.light.system.modular.resource.dto.ResourceDtos.ResourceItem;
import com.jiangbyte.light.system.modular.resource.dto.ResourceDtos.ResourceListQuery;
import com.jiangbyte.light.system.modular.resource.dto.ResourceDtos.ResourceNode;
import com.jiangbyte.light.system.modular.resource.dto.ResourceDtos.ResourcePageQuery;
import com.jiangbyte.light.system.modular.resource.dto.ResourceDtos.ResourceTreeQuery;
import com.jiangbyte.light.system.modular.resource.dto.ResourceDtos.ResourceUpdateReq;
import com.jiangbyte.light.system.modular.resource.entity.SysResource;
import com.jiangbyte.light.system.modular.resource.mapper.SysResourceMapper;
import com.jiangbyte.light.system.modular.role.entity.RelRoleResource;
import com.jiangbyte.light.system.modular.role.mapper.RelRoleResourceMapper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 资源管理：目录 / 菜单 / 按钮的增删改查、列表与树。 */
@Service
@RequiredArgsConstructor
public class ResourceService {

  private static final List<String> TYPES = List.of("directory", "menu", "button");

  private final SysResourceMapper resourceMapper;
  private final RelRoleResourceMapper roleResourceMapper;

  /** 创建资源：类型枚举、父级与权限码唯一性校验。 */
  public IdResp create(ResourceCreateReq req) {
    // 1. 校验类型
    String type = req.getType().trim();
    assertType(type);
    // 2. 校验父资源存在（0 为根）
    long parentId = Numbers.toLong(req.getParentId(), "parent_id", 0);
    if (parentId > 0 && resourceMapper.selectById(parentId) == null) {
      throw BizException.badRequest("父资源不存在");
    }
    // 3. 校验权限码唯一（空码不校验，DB 允许多 NULL）
    assertPermCodeFree(req.getPermCode(), null);
    // 4. 落库
    long operator = CurrentUser.userId();
    SysResource res = new SysResource();
    res.setParentId(parentId);
    res.setName(req.getName().trim());
    res.setType(type);
    res.setPermCode(StrUtil.blankToDefault(req.getPermCode(), null));
    res.setPath(StrUtil.blankToDefault(req.getPath(), ""));
    res.setComponentPath(StrUtil.blankToDefault(req.getComponentPath(), ""));
    res.setRedirect(StrUtil.blankToDefault(req.getRedirect(), ""));
    res.setRouteName(StrUtil.blankToDefault(req.getRouteName(), ""));
    res.setIcon(StrUtil.blankToDefault(req.getIcon(), ""));
    res.setHidden(Numbers.toInt(req.getHidden(), "hidden", 0));
    res.setKeepAlive(Numbers.toInt(req.getKeepAlive(), "keep_alive", 0));
    res.setAffix(Numbers.toInt(req.getAffix(), "affix", 0));
    res.setSort(Numbers.toInt(req.getSort(), "sort", 0));
    res.setStatus(Numbers.toInt(req.getStatus(), "status", 1));
    res.setCreatedBy(operator);
    res.setUpdatedBy(operator);
    resourceMapper.insert(res);
    IdResp resp = new IdResp();
    resp.setId(String.valueOf(res.getId()));
    return resp;
  }

  /** 删除资源：存在子节点则拒绝；级联清理角色绑定。 */
  @Transactional(rollbackFor = Exception.class)
  public void delete(IdsReq req) {
    // 1. 解析并校验存在性
    List<Long> ids = Numbers.parseIds(req.getIds(), 1000);
    if (ids.isEmpty()) {
      throw BizException.badRequest("缺少 ids");
    }
    List<SysResource> resources = new ArrayList<>();
    for (int i = 0; i < ids.size(); i += 500) {
      resources.addAll(resourceMapper.selectByIds(ids.subList(i, Math.min(i + 500, ids.size()))));
    }
    if (resources.size() != ids.size()) {
      throw BizException.badRequest("资源不存在");
    }
    // 2. 存在子节点则拒绝
    Long children =
        resourceMapper.selectCount(
            new LambdaQueryWrapper<SysResource>().in(SysResource::getParentId, ids));
    if (children != null && children > 0) {
      throw BizException.badRequest("资源存在子节点，无法删除");
    }
    // 3. 级联清理角色绑定后删除资源
    for (int i = 0; i < ids.size(); i += 500) {
      List<Long> chunk = ids.subList(i, Math.min(i + 500, ids.size()));
      roleResourceMapper.delete(
          new LambdaQueryWrapper<RelRoleResource>().in(RelRoleResource::getResourceId, chunk));
      resourceMapper.deleteByIds(chunk);
    }
  }

  /** 资源详情。 */
  public ResourceItem detail(ResourceDetailQuery query) {
    // 1. 取资源
    long id = Numbers.requireLong(query.getId(), "id");
    SysResource res = resourceMapper.selectById(id);
    if (res == null) {
      throw BizException.badRequest("资源不存在");
    }
    return toItem(res);
  }

  /** 资源列表（业务有界：全量资源规模可控）。 */
  public List<ResourceItem> list(ResourceListQuery query) {
    // 1. 组装过滤条件
    LambdaQueryWrapper<SysResource> wrapper =
        new LambdaQueryWrapper<SysResource>()
            .eq(
                StrUtil.isNotBlank(query.getParent_id()),
                SysResource::getParentId,
                Numbers.toLong(query.getParent_id(), "parent_id", 0))
            .eq(StrUtil.isNotBlank(query.getType()), SysResource::getType, query.getType())
            .like(StrUtil.isNotBlank(query.getName()), SysResource::getName, query.getName())
            .eq(
                StrUtil.isNotBlank(query.getStatus()),
                SysResource::getStatus,
                Numbers.toInt(query.getStatus(), "status", 1))
            .orderByAsc(SysResource::getSort)
            .orderByAsc(SysResource::getId);
    return resourceMapper.selectList(wrapper).stream().map(this::toItem).toList();
  }

  /** 资源分页列表。 */
  public PageResult<ResourceItem> page(ResourcePageQuery query) {
    // 1. 解析分页参数
    var page = Pages.of(query.getPage(), query.getPage_size());
    // 2. 组装过滤条件
    LambdaQueryWrapper<SysResource> wrapper =
        new LambdaQueryWrapper<SysResource>()
            .like(StrUtil.isNotBlank(query.getName()), SysResource::getName, query.getName())
            .eq(StrUtil.isNotBlank(query.getType()), SysResource::getType, query.getType())
            .eq(
                StrUtil.isNotBlank(query.getParent_id()),
                SysResource::getParentId,
                Numbers.toLong(query.getParent_id(), "parent_id", 0))
            .eq(
                StrUtil.isNotBlank(query.getStatus()),
                SysResource::getStatus,
                Numbers.toInt(query.getStatus(), "status", 1))
            .orderByAsc(SysResource::getSort)
            .orderByAsc(SysResource::getId);
    Page<SysResource> result =
        resourceMapper.selectPage(new Page<>(page.page(), page.pageSize()), wrapper);
    return PageResult.of(
        result.getRecords().stream().map(this::toItem).toList(),
        page.page(),
        page.pageSize(),
        result.getTotal());
  }

  /** 资源树形列表。 */
  public List<ResourceNode> tree(ResourceTreeQuery query) {
    // 1. 一次性拉取过滤后的全量资源
    LambdaQueryWrapper<SysResource> wrapper =
        new LambdaQueryWrapper<SysResource>()
            .like(StrUtil.isNotBlank(query.getName()), SysResource::getName, query.getName())
            .eq(StrUtil.isNotBlank(query.getType()), SysResource::getType, query.getType())
            .eq(
                StrUtil.isNotBlank(query.getStatus()),
                SysResource::getStatus,
                Numbers.toInt(query.getStatus(), "status", 1))
            .orderByAsc(SysResource::getSort)
            .orderByAsc(SysResource::getId);
    List<SysResource> resources = resourceMapper.selectList(wrapper);
    // 2. 按父分组；组内顺序沿用查询排序
    Map<Long, List<SysResource>> byParent =
        resources.stream()
            .collect(
                Collectors.groupingBy(
                    SysResource::getParentId, LinkedHashMap::new, Collectors.toList()));
    // 3. 父缺失的节点保留为根，不静默丢资源
    Set<Long> present = resources.stream().map(SysResource::getId).collect(Collectors.toSet());
    List<ResourceNode> roots = new ArrayList<>();
    for (SysResource res : resources) {
      if (res.getParentId() == 0 || !present.contains(res.getParentId())) {
        roots.add(toNode(res, byParent));
      }
    }
    return roots;
  }

  /** 更新资源：类型 / 权限码唯一性、父级不能为自身或后代。 */
  public void update(ResourceUpdateReq req) {
    // 1. 存在性校验
    long id = Numbers.requireLong(req.getId(), "id");
    SysResource exist = resourceMapper.selectById(id);
    if (exist == null) {
      throw BizException.badRequest("资源不存在");
    }
    // 2. 类型与权限码校验
    if (StrUtil.isNotBlank(req.getType())) {
      assertType(req.getType().trim());
    }
    if (StrUtil.isNotBlank(req.getPermCode())) {
      assertPermCodeFree(req.getPermCode(), id);
    }
    // 3. 父级调整：不能为自身，且不能落入自己的子树
    if (StrUtil.isNotBlank(req.getParentId())) {
      long parentId = Numbers.toLong(req.getParentId(), "parent_id", 0);
      if (parentId == id) {
        throw BizException.badRequest("父资源不能是自身");
      }
      if (parentId > 0) {
        Set<Long> descendants = collectDescendants(id);
        if (descendants.contains(parentId)) {
          throw BizException.badRequest("父资源不能是自身的子节点");
        }
        if (resourceMapper.selectById(parentId) == null) {
          throw BizException.badRequest("父资源不存在");
        }
      }
    }
    // 4. 按需更新
    SysResource patch = new SysResource();
    patch.setId(id);
    patch.setParentId(
        StrUtil.isBlank(req.getParentId())
            ? null
            : Numbers.toLong(req.getParentId(), "parent_id", 0));
    patch.setName(StrUtil.blankToDefault(req.getName(), null));
    patch.setType(StrUtil.blankToDefault(req.getType(), null));
    patch.setPermCode(StrUtil.isBlank(req.getPermCode()) ? null : req.getPermCode().trim());
    patch.setPath(StrUtil.blankToDefault(req.getPath(), null));
    patch.setComponentPath(StrUtil.blankToDefault(req.getComponentPath(), null));
    patch.setRedirect(StrUtil.blankToDefault(req.getRedirect(), null));
    patch.setRouteName(StrUtil.blankToDefault(req.getRouteName(), null));
    patch.setIcon(StrUtil.blankToDefault(req.getIcon(), null));
    patch.setHidden(
        StrUtil.isBlank(req.getHidden()) ? null : Numbers.toInt(req.getHidden(), "hidden", 0));
    patch.setKeepAlive(
        StrUtil.isBlank(req.getKeepAlive())
            ? null
            : Numbers.toInt(req.getKeepAlive(), "keep_alive", 0));
    patch.setAffix(
        StrUtil.isBlank(req.getAffix()) ? null : Numbers.toInt(req.getAffix(), "affix", 0));
    patch.setSort(StrUtil.isBlank(req.getSort()) ? null : Numbers.toInt(req.getSort(), "sort", 0));
    patch.setStatus(
        StrUtil.isBlank(req.getStatus()) ? null : Numbers.toInt(req.getStatus(), "status", 1));
    patch.setUpdatedBy(CurrentUser.userId());
    resourceMapper.updateById(patch);
  }

  private void assertType(String type) {
    if (!TYPES.contains(type)) {
      throw BizException.badRequest("资源类型仅支持 directory/menu/button");
    }
  }

  /** 权限码格式 + 唯一校验（空白跳过）。 */
  private void assertPermCodeFree(String permCode, Long selfId) {
    if (StrUtil.isBlank(permCode)) {
      return;
    }
    String code = permCode.trim();
    // 1. 三段式格式与 gozero / Perm 常量一致
    if (!Perm.valid(code)) {
      throw BizException.badRequest("权限码格式须为 module:resource:action");
    }
    // 2. 全局唯一（排除自身）
    SysResource exist =
        resourceMapper.selectOne(
            new LambdaQueryWrapper<SysResource>().eq(SysResource::getPermCode, code));
    if (exist != null && (selfId == null || !exist.getId().equals(selfId))) {
      throw BizException.badRequest("权限码已存在");
    }
  }

  /** 收集全部后代 ID（资源树深度有限）。 */
  private Set<Long> collectDescendants(long rootId) {
    Set<Long> result = new java.util.HashSet<>();
    List<Long> frontier = List.of(rootId);
    while (!frontier.isEmpty()) {
      List<SysResource> children =
          resourceMapper.selectList(
              new LambdaQueryWrapper<SysResource>()
                  .select(SysResource::getId)
                  .in(SysResource::getParentId, frontier));
      frontier = children.stream().map(SysResource::getId).filter(result::add).toList();
    }
    return result;
  }

  private ResourceItem toItem(SysResource res) {
    ResourceItem item = new ResourceItem();
    fillCommon(res, item);
    return item;
  }

  private ResourceNode toNode(SysResource res, Map<Long, List<SysResource>> byParent) {
    ResourceNode node = new ResourceNode();
    fillCommon(res, node);
    List<ResourceNode> children = new ArrayList<>();
    for (SysResource child : byParent.getOrDefault(res.getId(), List.of())) {
      children.add(toNode(child, byParent));
    }
    node.setChildren(children);
    return node;
  }

  private void fillCommon(SysResource res, ResourceItem item) {
    item.setId(String.valueOf(res.getId()));
    item.setParentId(String.valueOf(res.getParentId()));
    item.setName(res.getName());
    item.setType(res.getType());
    item.setPermCode(StrUtil.blankToDefault(res.getPermCode(), ""));
    item.setPath(res.getPath());
    item.setComponentPath(res.getComponentPath());
    item.setRedirect(res.getRedirect());
    item.setRouteName(res.getRouteName());
    item.setIcon(res.getIcon());
    item.setHidden(String.valueOf(res.getHidden()));
    item.setKeepAlive(String.valueOf(res.getKeepAlive()));
    item.setAffix(String.valueOf(res.getAffix()));
    item.setSort(String.valueOf(res.getSort()));
    item.setStatus(String.valueOf(res.getStatus()));
    item.setCreatedBy(String.valueOf(res.getCreatedBy()));
    item.setUpdatedBy(String.valueOf(res.getUpdatedBy()));
    item.setCreatedAt(DateText.format(res.getCreatedAt()));
    item.setUpdatedAt(DateText.format(res.getUpdatedAt()));
  }
}
