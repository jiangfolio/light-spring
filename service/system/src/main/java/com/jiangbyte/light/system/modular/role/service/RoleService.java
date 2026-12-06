package com.jiangbyte.light.system.modular.role.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jiangbyte.light.common.exception.BizException;
import com.jiangbyte.light.common.page.PageResult;
import com.jiangbyte.light.system.core.dto.CommonDtos.IdResp;
import com.jiangbyte.light.system.core.dto.CommonDtos.IdsReq;
import com.jiangbyte.light.system.core.support.CurrentUser;
import com.jiangbyte.light.system.core.support.DataScopeSupport;
import com.jiangbyte.light.system.core.support.DateText;
import com.jiangbyte.light.system.core.support.Numbers;
import com.jiangbyte.light.system.core.support.Pages;
import com.jiangbyte.light.system.core.support.ReauthSupport;
import com.jiangbyte.light.system.modular.role.dto.RoleDtos.RoleCreateReq;
import com.jiangbyte.light.system.modular.role.dto.RoleDtos.RoleDetailQuery;
import com.jiangbyte.light.system.modular.role.dto.RoleDtos.RoleItem;
import com.jiangbyte.light.system.modular.role.dto.RoleDtos.RolePageQuery;
import com.jiangbyte.light.system.modular.role.dto.RoleDtos.RoleUpdateReq;
import com.jiangbyte.light.system.modular.role.entity.RelRoleOrgs;
import com.jiangbyte.light.system.modular.role.entity.RelRoleResource;
import com.jiangbyte.light.system.modular.role.entity.SysRole;
import com.jiangbyte.light.system.modular.role.mapper.RelRoleOrgsMapper;
import com.jiangbyte.light.system.modular.role.mapper.RelRoleResourceMapper;
import com.jiangbyte.light.system.modular.role.mapper.SysRoleMapper;
import com.jiangbyte.light.system.modular.user.entity.RelUserRole;
import com.jiangbyte.light.system.modular.user.mapper.RelUserRoleMapper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 角色管理：分页 / 详情 / 增改删（含数据范围部门绑定）。 */
@Service
@RequiredArgsConstructor
public class RoleService {

  private static final List<Integer> DATA_SCOPES = List.of(1, 2, 3, 4, 5);

  private final SysRoleMapper roleMapper;
  private final RelRoleOrgsMapper roleOrgsMapper;
  private final RelRoleResourceMapper roleResourceMapper;
  private final RelUserRoleMapper userRoleMapper;
  private final DataScopeSupport dataScopeSupport;
  private final ReauthSupport reauthSupport;

  /** 创建角色：编码唯一、数据范围合法；范围=4 时落指定部门。 */
  public IdResp create(RoleCreateReq req) {
    // 1. 校验角色编码唯一
    assertCodeFree(req.getCode(), null);
    // 2. 校验数据范围 + 操作者天花板（不可授比自身更宽的范围）
    int dataScope = Numbers.toInt(req.getDataScope(), "data_scope", 5);
    assertDataScope(dataScope);
    assertCanGrantDataScope(dataScope);
    // 3. 落库角色
    long operator = CurrentUser.userId();
    SysRole role = new SysRole();
    role.setName(req.getName().trim());
    role.setCode(req.getCode().trim());
    role.setDataScope(dataScope);
    role.setRemark(StrUtil.blankToDefault(req.getRemark(), ""));
    role.setStatus(Numbers.toInt(req.getStatus(), "status", 1));
    role.setCreatedBy(operator);
    role.setUpdatedBy(operator);
    roleMapper.insert(role);
    // 4. 数据范围=4 时绑定指定部门
    saveOrgs(role.getId(), dataScope, req.getOrgIds());
    IdResp resp = new IdResp();
    resp.setId(String.valueOf(role.getId()));
    return resp;
  }

  /** 删除角色：需二次确认；仍有用户绑定时拒绝；级联清理资源与部门关联。 */
  @Transactional(rollbackFor = Exception.class)
  public void delete(IdsReq req) {
    // 1. 二次确认票据（一次性）
    reauthSupport.require(CurrentUser.userId());
    // 2. 解析并校验存在性
    List<Long> ids = Numbers.parseIds(req.getIds(), 1000);
    if (ids.isEmpty()) {
      throw BizException.badRequest("缺少 ids");
    }
    List<SysRole> roles = new ArrayList<>();
    for (int i = 0; i < ids.size(); i += 500) {
      roles.addAll(roleMapper.selectByIds(ids.subList(i, Math.min(i + 500, ids.size()))));
    }
    if (roles.size() != ids.size()) {
      throw BizException.badRequest("角色不存在");
    }
    // 3. 仍有用户绑定则拒绝
    Long bound =
        userRoleMapper.selectCount(
            new LambdaQueryWrapper<RelUserRole>().in(RelUserRole::getRoleId, ids));
    if (bound != null && bound > 0) {
      throw BizException.badRequest("角色已绑定用户，无法删除");
    }
    // 4. 级联清理关联后删除角色
    for (int i = 0; i < ids.size(); i += 500) {
      List<Long> chunk = ids.subList(i, Math.min(i + 500, ids.size()));
      roleResourceMapper.delete(
          new LambdaQueryWrapper<RelRoleResource>().in(RelRoleResource::getRoleId, chunk));
      roleOrgsMapper.delete(
          new LambdaQueryWrapper<RelRoleOrgs>().in(RelRoleOrgs::getRoleId, chunk));
      roleMapper.deleteByIds(chunk);
    }
  }

  /** 角色详情（含部门与资源 ID 列表）。 */
  public RoleItem detail(RoleDetailQuery query) {
    // 1. 取角色
    long id = Numbers.requireLong(query.getId(), "id");
    SysRole role = roleMapper.selectById(id);
    if (role == null) {
      throw BizException.badRequest("角色不存在");
    }
    // 2. 取指定部门与资源绑定
    List<Long> orgIds = orgIdsOfRoles(List.of(id)).getOrDefault(id, List.of());
    List<Long> resourceIds = resourceIdsOfRoles(List.of(id)).getOrDefault(id, List.of());
    return toItem(role, orgIds, resourceIds);
  }

  /** 角色分页列表（关联批量补齐）。 */
  public PageResult<RoleItem> page(RolePageQuery query) {
    // 1. 解析分页参数
    var page = Pages.of(query.getPage(), query.getPage_size());
    // 2. 组装过滤条件
    LambdaQueryWrapper<SysRole> wrapper =
        new LambdaQueryWrapper<SysRole>()
            .like(StrUtil.isNotBlank(query.getName()), SysRole::getName, query.getName())
            .eq(StrUtil.isNotBlank(query.getCode()), SysRole::getCode, query.getCode())
            .eq(
                StrUtil.isNotBlank(query.getStatus()),
                SysRole::getStatus,
                Numbers.toInt(query.getStatus(), "status", 1))
            .orderByDesc(SysRole::getId);
    Page<SysRole> result = roleMapper.selectPage(new Page<>(page.page(), page.pageSize()), wrapper);
    List<SysRole> records = result.getRecords();
    // 3. 批量补齐部门与资源绑定
    List<Long> roleIds = records.stream().map(SysRole::getId).toList();
    Map<Long, List<Long>> orgMap = orgIdsOfRoles(roleIds);
    Map<Long, List<Long>> resourceMap = resourceIdsOfRoles(roleIds);
    return PageResult.of(
        records.stream()
            .map(
                role ->
                    toItem(
                        role,
                        orgMap.getOrDefault(role.getId(), List.of()),
                        resourceMap.getOrDefault(role.getId(), List.of())))
            .toList(),
        page.page(),
        page.pageSize(),
        result.getTotal());
  }

  /** 更新角色：编码不可撞车；数据范围与指定部门联动。 */
  @Transactional(rollbackFor = Exception.class)
  public void update(RoleUpdateReq req) {
    // 1. 存在性校验
    long id = Numbers.requireLong(req.getId(), "id");
    SysRole current = roleMapper.selectById(id);
    if (current == null) {
      throw BizException.badRequest("角色不存在");
    }
    // 2. 编码唯一性校验
    if (StrUtil.isNotBlank(req.getCode())) {
      assertCodeFree(req.getCode(), id);
    }
    // 3. 数据范围合法性 + 天花板
    int dataScope = Numbers.toInt(req.getDataScope(), "data_scope", 0);
    boolean scopeChanged = false;
    if (StrUtil.isNotBlank(req.getDataScope())) {
      assertDataScope(dataScope);
      assertCanGrantDataScope(dataScope);
      scopeChanged = current.getDataScope() == null || current.getDataScope() != dataScope;
    } else {
      // 改组织等字段时，亦不可维护自身无权持有的范围
      assertCanGrantDataScope(current.getDataScope() == null ? 0 : current.getDataScope());
    }
    boolean replaceOrgs = req.getOrgIds() != null || scopeChanged;
    Integer newStatus =
        StrUtil.isBlank(req.getStatus()) ? null : Numbers.toInt(req.getStatus(), "status", 1);
    boolean enabling =
        newStatus != null
            && newStatus == 1
            && (current.getStatus() == null || current.getStatus() != 1);
    // 4. 抬档/改部门/启用：持有人须全在操作者范围内
    if (scopeChanged || replaceOrgs || enabling) {
      dataScopeSupport.assertRoleHoldersInScope(CurrentUser.userId(), id);
    }
    // 5. 按需更新角色主体
    SysRole patch = new SysRole();
    patch.setId(id);
    patch.setName(StrUtil.blankToDefault(req.getName(), null));
    patch.setCode(StrUtil.blankToDefault(req.getCode(), null));
    patch.setDataScope(StrUtil.isBlank(req.getDataScope()) ? null : dataScope);
    patch.setRemark(StrUtil.blankToDefault(req.getRemark(), null));
    patch.setStatus(newStatus);
    patch.setUpdatedBy(CurrentUser.userId());
    roleMapper.updateById(patch);
    // 6. 部门绑定联动：范围!=4 清空；范围=4 且传入 org_ids 时全量替换
    Integer finalScope;
    if (StrUtil.isNotBlank(req.getDataScope())) {
      finalScope = dataScope;
    } else {
      finalScope = current.getDataScope();
    }
    if (finalScope != null && finalScope != 4) {
      roleOrgsMapper.delete(new LambdaQueryWrapper<RelRoleOrgs>().eq(RelRoleOrgs::getRoleId, id));
    } else if (finalScope != null && finalScope == 4 && req.getOrgIds() != null) {
      roleOrgsMapper.delete(new LambdaQueryWrapper<RelRoleOrgs>().eq(RelRoleOrgs::getRoleId, id));
      saveOrgs(id, finalScope, req.getOrgIds());
    }
  }

  /** 落指定部门绑定（范围=4 时）。 */
  private void saveOrgs(long roleId, int dataScope, List<String> orgIds) {
    // 1. 仅数据范围=4 需要部门绑定
    if (dataScope != 4 || orgIds == null || orgIds.isEmpty()) {
      return;
    }
    List<Long> ids = Numbers.parseIds(orgIds, 1000);
    long operator = CurrentUser.userId();
    // 2. 逐条插入（去重后规模有限）
    for (Long orgId : ids) {
      RelRoleOrgs rel = new RelRoleOrgs();
      rel.setRoleId(roleId);
      rel.setOrgId(orgId);
      rel.setCreatedBy(operator);
      roleOrgsMapper.insert(rel);
    }
  }

  private void assertCodeFree(String code, Long selfId) {
    if (StrUtil.isBlank(code)) {
      return;
    }
    SysRole exist =
        roleMapper.selectOne(new LambdaQueryWrapper<SysRole>().eq(SysRole::getCode, code.trim()));
    if (exist != null && (selfId == null || !exist.getId().equals(selfId))) {
      throw BizException.badRequest("角色编码已存在");
    }
  }

  private void assertDataScope(int dataScope) {
    if (!DATA_SCOPES.contains(dataScope)) {
      throw BizException.badRequest("data_scope 无效");
    }
  }

  /**
   * 数据范围天花板（对齐 gozero privceil）：授予档位不得宽于操作者启用角色的最高档。 1本人 &lt; 2本部门 &lt; 3本部门及以下 &lt; 4指定部门 &lt;
   * 5全局。
   */
  private void assertCanGrantDataScope(int grant) {
    long operatorId = CurrentUser.userId();
    // 1. 取操作者启用角色
    List<Long> roleIds =
        userRoleMapper
            .selectList(
                new LambdaQueryWrapper<RelUserRole>()
                    .select(RelUserRole::getRoleId)
                    .eq(RelUserRole::getUserId, operatorId))
            .stream()
            .map(RelUserRole::getRoleId)
            .distinct()
            .toList();
    if (roleIds.isEmpty()) {
      throw BizException.forbidden("无权授予该数据范围");
    }
    List<SysRole> roles = new ArrayList<>();
    for (int i = 0; i < roleIds.size(); i += 500) {
      roles.addAll(
          roleMapper.selectList(
              new LambdaQueryWrapper<SysRole>()
                  .in(SysRole::getId, roleIds.subList(i, Math.min(i + 500, roleIds.size())))
                  .eq(SysRole::getStatus, 1)));
    }
    // 2. 超管或已有全局档：可授任意
    boolean isSuper = roles.stream().anyMatch(r -> "super_admin".equals(r.getCode()));
    int opMax =
        roles.stream()
            .mapToInt(r -> r.getDataScope() == null ? 0 : r.getDataScope())
            .max()
            .orElse(0);
    if (isSuper || opMax == 5) {
      return;
    }
    // 3. 非全局不可授全局
    if (grant == 5) {
      throw BizException.forbidden("无权授予全局数据范围");
    }
    // 4. 仅本人：只能授本人
    if (opMax == 1 && grant != 1) {
      throw BizException.forbidden("无权授予该数据范围");
    }
    // 5. 指定部门档与部门档互斥简化：Custom 操作者不可授 Dept/Below
    if ((grant == 2 || grant == 3) && opMax == 4) {
      throw BizException.forbidden("无权授予该数据范围");
    }
    // 6. 数值档位不得高于操作者
    if (opMax < grant) {
      throw BizException.forbidden("无权授予该数据范围");
    }
  }

  /** 批量取角色指定部门（500 一批）。 */
  private Map<Long, List<Long>> orgIdsOfRoles(List<Long> roleIds) {
    Map<Long, List<Long>> result = new HashMap<>();
    if (roleIds == null || roleIds.isEmpty()) {
      return result;
    }
    for (int i = 0; i < roleIds.size(); i += 500) {
      List<Long> chunk = roleIds.subList(i, Math.min(i + 500, roleIds.size()));
      roleOrgsMapper
          .selectList(
              new LambdaQueryWrapper<RelRoleOrgs>()
                  .select(RelRoleOrgs::getRoleId, RelRoleOrgs::getOrgId)
                  .in(RelRoleOrgs::getRoleId, chunk))
          .forEach(
              row ->
                  result
                      .computeIfAbsent(row.getRoleId(), key -> new ArrayList<>())
                      .add(row.getOrgId()));
    }
    return result;
  }

  /** 批量取角色资源（500 一批）。 */
  private Map<Long, List<Long>> resourceIdsOfRoles(List<Long> roleIds) {
    Map<Long, List<Long>> result = new HashMap<>();
    if (roleIds == null || roleIds.isEmpty()) {
      return result;
    }
    for (int i = 0; i < roleIds.size(); i += 500) {
      List<Long> chunk = roleIds.subList(i, Math.min(i + 500, roleIds.size()));
      roleResourceMapper
          .selectList(
              new LambdaQueryWrapper<RelRoleResource>()
                  .select(RelRoleResource::getRoleId, RelRoleResource::getResourceId)
                  .in(RelRoleResource::getRoleId, chunk))
          .forEach(
              row ->
                  result
                      .computeIfAbsent(row.getRoleId(), key -> new ArrayList<>())
                      .add(row.getResourceId()));
    }
    return result;
  }

  private RoleItem toItem(SysRole role, List<Long> orgIds, List<Long> resourceIds) {
    RoleItem item = new RoleItem();
    item.setId(String.valueOf(role.getId()));
    item.setName(role.getName());
    item.setCode(role.getCode());
    item.setDataScope(String.valueOf(role.getDataScope()));
    item.setOrgIds(orgIds.stream().map(String::valueOf).toList());
    item.setResourceIds(resourceIds.stream().map(String::valueOf).toList());
    item.setRemark(role.getRemark());
    item.setStatus(String.valueOf(role.getStatus()));
    item.setCreatedBy(String.valueOf(role.getCreatedBy()));
    item.setUpdatedBy(String.valueOf(role.getUpdatedBy()));
    item.setCreatedAt(DateText.format(role.getCreatedAt()));
    item.setUpdatedAt(DateText.format(role.getUpdatedAt()));
    return item;
  }
}
