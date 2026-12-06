package com.jiangbyte.light.system.modular.user.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jiangbyte.light.system.core.support.CurrentUser;
import com.jiangbyte.light.system.core.support.DateText;
import com.jiangbyte.light.system.core.support.Numbers;
import com.jiangbyte.light.system.modular.resource.dto.ResourceDtos.ResourceNode;
import com.jiangbyte.light.system.modular.resource.entity.SysResource;
import com.jiangbyte.light.system.modular.resource.mapper.SysResourceMapper;
import com.jiangbyte.light.system.modular.role.entity.RelRoleResource;
import com.jiangbyte.light.system.modular.role.mapper.RelRoleResourceMapper;
import com.jiangbyte.light.system.modular.user.dto.UserDtos.UserResourcesQuery;
import com.jiangbyte.light.system.modular.user.dto.UserDtos.UserResourcesResp;
import com.jiangbyte.light.system.modular.user.entity.RelUserRole;
import com.jiangbyte.light.system.modular.user.mapper.RelUserRoleMapper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** 用户资源树与权限码：用户 → 角色 → 资源（启用）。 */
@Service
@RequiredArgsConstructor
public class UserResourceService {

  private final RelUserRoleMapper userRoleMapper;
  private final RelRoleResourceMapper roleResourceMapper;
  private final SysResourceMapper resourceMapper;

  /** 查询用户资源树与权限码；user_id 缺省取当前登录人。 */
  public UserResourcesResp resources(UserResourcesQuery query) {
    // 1. 确定目标用户
    long userId =
        StrUtil.isBlank(query.getUser_id())
            ? CurrentUser.userId()
            : Numbers.requireLong(query.getUser_id(), "user_id");
    // 2. 取用户角色
    List<Long> roleIds =
        userRoleMapper
            .selectList(
                new LambdaQueryWrapper<RelUserRole>()
                    .select(RelUserRole::getRoleId)
                    .eq(RelUserRole::getUserId, userId))
            .stream()
            .map(RelUserRole::getRoleId)
            .distinct()
            .toList();
    // 3. 角色批量取资源 ID（去重，500 一批）
    Set<Long> resourceIds = new LinkedHashSet<>();
    for (int i = 0; i < roleIds.size(); i += 500) {
      List<Long> chunk = roleIds.subList(i, Math.min(i + 500, roleIds.size()));
      roleResourceMapper
          .selectList(
              new LambdaQueryWrapper<RelRoleResource>()
                  .select(RelRoleResource::getResourceId)
                  .in(RelRoleResource::getRoleId, chunk))
          .forEach(row -> resourceIds.add(row.getResourceId()));
    }
    // 4. 无任何资源时返回空态（保留结构，不静默丢字段）
    UserResourcesResp resp = new UserResourcesResp();
    if (resourceIds.isEmpty()) {
      resp.setResources(new ArrayList<>());
      resp.setPerms(new ArrayList<>());
      return resp;
    }
    // 5. 批量取启用资源（500 一批）
    List<Long> idList = new ArrayList<>(resourceIds);
    Map<Long, SysResource> resources = new LinkedHashMap<>();
    for (int i = 0; i < idList.size(); i += 500) {
      resourceMapper
          .selectList(
              new LambdaQueryWrapper<SysResource>()
                  .in(SysResource::getId, idList.subList(i, Math.min(i + 500, idList.size())))
                  .eq(SysResource::getStatus, 1)
                  .orderByAsc(SysResource::getSort)
                  .orderByAsc(SysResource::getId))
          .forEach(row -> resources.put(row.getId(), row));
    }
    if (resources.isEmpty()) {
      resp.setResources(new ArrayList<>());
      resp.setPerms(new ArrayList<>());
      return resp;
    }
    // 6. 组装树（父缺失的节点保留为根，不丢资源；分组保留查询顺序）
    Map<Long, List<SysResource>> byParent =
        resources.values().stream()
            .collect(
                Collectors.groupingBy(
                    SysResource::getParentId, LinkedHashMap::new, Collectors.toList()));
    Set<Long> present = resources.keySet();
    List<ResourceNode> roots = new ArrayList<>();
    for (SysResource row : resources.values()) {
      if (row.getParentId() == 0 || !present.contains(row.getParentId())) {
        roots.add(toNode(row, byParent));
      }
    }
    resp.setResources(roots);
    // 7. 权限码 = 启用资源上的 perm_code 集合
    resp.setPerms(
        resources.values().stream()
            .map(SysResource::getPermCode)
            .filter(StrUtil::isNotBlank)
            .distinct()
            .toList());
    return resp;
  }

  /** 资源节点递归组装（分组保留查询顺序）。 */
  private ResourceNode toNode(SysResource row, Map<Long, List<SysResource>> byParent) {
    ResourceNode node = new ResourceNode();
    node.setId(String.valueOf(row.getId()));
    node.setParentId(String.valueOf(row.getParentId()));
    node.setName(row.getName());
    node.setType(row.getType());
    node.setPermCode(StrUtil.blankToDefault(row.getPermCode(), ""));
    node.setPath(row.getPath());
    node.setComponentPath(row.getComponentPath());
    node.setRedirect(row.getRedirect());
    node.setRouteName(row.getRouteName());
    node.setIcon(row.getIcon());
    node.setHidden(String.valueOf(row.getHidden()));
    node.setKeepAlive(String.valueOf(row.getKeepAlive()));
    node.setAffix(String.valueOf(row.getAffix()));
    node.setSort(String.valueOf(row.getSort()));
    node.setStatus(String.valueOf(row.getStatus()));
    node.setCreatedBy(String.valueOf(row.getCreatedBy()));
    node.setUpdatedBy(String.valueOf(row.getUpdatedBy()));
    node.setCreatedAt(DateText.format(row.getCreatedAt()));
    node.setUpdatedAt(DateText.format(row.getUpdatedAt()));
    List<ResourceNode> children = new ArrayList<>();
    for (SysResource child : byParent.getOrDefault(row.getId(), List.of())) {
      children.add(toNode(child, byParent));
    }
    node.setChildren(children);
    return node;
  }
}
