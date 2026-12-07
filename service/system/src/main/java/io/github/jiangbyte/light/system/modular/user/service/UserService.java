package io.github.jiangbyte.light.system.modular.user.service;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.crypto.Sm2PasswordCipher;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.common.page.PageResult;
import io.github.jiangbyte.light.common.response.IdResp;
import io.github.jiangbyte.light.common.response.IdsReq;
import io.github.jiangbyte.light.common.auth.CurrentUser;
import io.github.jiangbyte.light.common.util.IdUtil;
import io.github.jiangbyte.light.common.page.PageQuery;
import io.github.jiangbyte.light.system.core.support.DataScopeSupport;
import io.github.jiangbyte.light.system.core.support.PasswordSupport;
import io.github.jiangbyte.light.system.core.support.ReauthSupport;
import io.github.jiangbyte.light.system.core.support.SessionRegistry;
import io.github.jiangbyte.light.system.modular.org.mapper.SysOrgMapper;
import io.github.jiangbyte.light.system.modular.user.convert.UserConvert;
import io.github.jiangbyte.light.system.modular.user.dto.UserDtos.UserCreateReq;
import io.github.jiangbyte.light.system.modular.user.dto.UserDtos.UserDetailQuery;
import io.github.jiangbyte.light.system.modular.user.dto.UserDtos.UserItem;
import io.github.jiangbyte.light.system.modular.user.dto.UserDtos.UserPageQuery;
import io.github.jiangbyte.light.system.modular.user.dto.UserDtos.UserUnlockReq;
import io.github.jiangbyte.light.system.modular.user.dto.UserDtos.UserUpdateReq;
import io.github.jiangbyte.light.system.modular.user.entity.RelUserRole;
import io.github.jiangbyte.light.system.modular.user.entity.SysPasswordHistory;
import io.github.jiangbyte.light.system.modular.user.entity.SysUser;
import io.github.jiangbyte.light.system.modular.user.mapper.RelUserRoleMapper;
import io.github.jiangbyte.light.system.modular.user.mapper.SysPasswordHistoryMapper;
import io.github.jiangbyte.light.system.modular.user.mapper.SysUserMapper;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 系统用户管理：分页 / 详情 / 增改删 / 解锁。 */
@Service
@RequiredArgsConstructor
public class UserService {

  /** 内置保护账号：种子超管，禁止删除。 */
  private static final long PROTECTED_USER_ID = 1L;

  private final SysUserMapper userMapper;
  private final SysOrgMapper orgMapper;
  private final RelUserRoleMapper userRoleMapper;
  private final SysPasswordHistoryMapper passwordHistoryMapper;
  private final Sm2PasswordCipher pwdCipher;
  private final PasswordSupport passwordSupport;
  private final ReauthSupport reauthSupport;
  private final SessionRegistry sessionRegistry;
  private final DataScopeSupport dataScopeSupport;
  private final UserConvert userConvert;

  /** 创建用户：组织 / 用户名 / 密码三重校验，置强制改密。 */
  public IdResp create(UserCreateReq req) {
    // 1. 校验所属组织存在，且在操作者数据范围内
    long orgId = IdUtil.requireLong(req.getOrgId(), "org_id");
    if (orgMapper.selectById(orgId) == null) {
      throw BizException.badRequest("所属组织不存在");
    }
    long operator = CurrentUser.userId();
    dataScopeSupport.assertAllowOrg(dataScopeSupport.resolve(operator), 0, orgId);
    // 2. 校验用户名唯一
    String username = req.getUsername().trim();
    assertUsernameFree(username);
    // 3. 解密并校验密码策略
    String plain = pwdCipher.decryptPassword(req.getPassword());
    passwordSupport.validatePolicy(plain);
    // 4. 落库（强制改密，首次登录引导改密）
    SysUser user = new SysUser();
    user.setOrgId(orgId);
    user.setUsername(username);
    user.setPasswordHash(passwordSupport.hash(plain));
    user.setNickname(StrUtil.blankToDefault(req.getNickname(), ""));
    user.setStatus(IdUtil.toInt(req.getStatus(), "status", 1));
    user.setFailCount(0);
    user.setPasswordChangedAt(LocalDateTime.now());
    user.setMustChangePassword(1);
    user.setCreatedBy(operator);
    user.setUpdatedBy(operator);
    userMapper.insert(user);
    passwordSupport.checkSysHistoryAndSave(user.getId(), null, plain);
    return IdResp.of(user.getId());
  }

  /** 删除用户：需二次确认；保护账号与本人不可删。 */
  @Transactional(rollbackFor = Exception.class)
  public void delete(IdsReq req) {
    // 1. 二次确认票据（一次性）
    reauthSupport.require(CurrentUser.userId());
    // 2. 解析 ID 并全量校验存在性
    List<Long> ids = IdUtil.parseIds(req.getIds(), 1000);
    if (ids.isEmpty()) {
      throw BizException.badRequest("缺少 ids");
    }
    long operator = CurrentUser.userId();
    if (ids.contains(operator)) {
      throw BizException.badRequest("不能删除当前登录账号");
    }
    if (ids.contains(PROTECTED_USER_ID)) {
      throw BizException.forbidden("内置账号不允许删除");
    }
    List<SysUser> users = listByIds(ids);
    if (users.size() != ids.size()) {
      throw BizException.badRequest("用户不存在");
    }
    // 2.5 数据范围：每个目标用户必须可被操作者访问
    DataScopeSupport.DataScopeResult scope = dataScopeSupport.resolve(operator);
    for (SysUser target : users) {
      long orgId = target.getOrgId() == null ? 0 : target.getOrgId();
      dataScopeSupport.assertAllowUser(scope, operator, target.getId(), orgId);
    }
    // 3. 短事务：清角色关联与密码历史后删用户
    for (int i = 0; i < ids.size(); i += 500) {
      List<Long> chunk = ids.subList(i, Math.min(i + 500, ids.size()));
      userRoleMapper.delete(
          new LambdaQueryWrapper<RelUserRole>().in(RelUserRole::getUserId, chunk));
      passwordHistoryMapper.delete(
          new LambdaQueryWrapper<SysPasswordHistory>().in(SysPasswordHistory::getUserId, chunk));
      userMapper.deleteByIds(chunk);
    }
    // 4. 强退被删用户的在线会话
    for (Long id : ids) {
      sessionRegistry.clearUser(SessionRegistry.REALM_ADMIN, id);
      StpUtil.logout(id);
    }
  }

  /** 用户详情（含角色 ID 列表）。 */
  public UserItem detail(UserDetailQuery query) {
    long id = IdUtil.requireLong(query.getId(), "id");
    SysUser user = userMapper.selectById(id);
    if (user == null) {
      throw BizException.badRequest("用户不存在");
    }
    assertUserInScope(user);
    return userConvert.toItem(user, roleIdsOfUsers(List.of(id)).getOrDefault(id, List.of()));
  }

  /** 用户分页列表（角色批量补齐，避免 N+1）。 */
  public PageResult<UserItem> page(UserPageQuery query) {
    // 1. 解析分页参数
    var page = PageQuery.of(query.getPage(), query.getPage_size());
    // 2. 组装过滤条件
    long operator = CurrentUser.userId();
    DataScopeSupport.DataScopeResult scope = dataScopeSupport.resolve(operator);
    LambdaQueryWrapper<SysUser> wrapper =
        new LambdaQueryWrapper<SysUser>()
            .like(
                StrUtil.isNotBlank(query.getUsername()), SysUser::getUsername, query.getUsername())
            .eq(
                StrUtil.isNotBlank(query.getOrg_id()),
                SysUser::getOrgId,
                IdUtil.toLong(query.getOrg_id(), "org_id", 0))
            .eq(
                StrUtil.isNotBlank(query.getStatus()),
                SysUser::getStatus,
                IdUtil.toInt(query.getStatus(), "status", 1))
            .orderByDesc(SysUser::getId);
    // 3. 按数据范围形态收窄查询；空组织集合直接返回空页
    switch (scope) {
      case DataScopeSupport.DataScopeResult.All() -> {}
      case DataScopeSupport.DataScopeResult.SelfOnly() -> wrapper.eq(SysUser::getId, operator);
      case DataScopeSupport.DataScopeResult.Orgs(var orgIds) -> {
        if (orgIds.isEmpty()) {
          return PageResult.of(List.of(), page.page(), page.pageSize(), 0);
        }
        wrapper.in(SysUser::getOrgId, orgIds);
      }
    }
    // 4. 分页查询并批量补齐当前页角色，避免 N+1
    Page<SysUser> result = userMapper.selectPage(new Page<>(page.page(), page.pageSize()), wrapper);
    List<SysUser> records = result.getRecords();
    List<Long> userIds = records.stream().map(SysUser::getId).toList();
    Map<Long, List<Long>> roleMap = roleIdsOfUsers(userIds);
    return PageResult.of(
        records.stream()
            .map(user -> userConvert.toItem(user, roleMap.getOrDefault(user.getId(), List.of())))
            .toList(),
        page.page(),
        page.pageSize(),
        result.getTotal());
  }

  /** 解锁用户：清失败计数与锁定时间。 */
  public void unlock(UserUnlockReq req) {
    // 1. 二次确认
    long operator = CurrentUser.userId();
    reauthSupport.require(operator);
    // 2. 存在性 + 数据范围
    long id = IdUtil.requireLong(req.getId(), "id");
    SysUser exist = userMapper.selectById(id);
    if (exist == null) {
      throw BizException.badRequest("用户不存在");
    }
    assertUserInScope(exist);
    // 3. 列级清锁
    SysUser patch = new SysUser();
    patch.setId(id);
    patch.setFailCount(0);
    patch.setLockedUntil(null);
    patch.setUpdatedBy(operator);
    userMapper.updateById(patch);
  }

  /** 更新用户：仅更新传入字段；改密走策略与历史校验并置强制改密。 */
  public void update(UserUpdateReq req) {
    // 1. 存在性 + 数据范围
    long id = IdUtil.requireLong(req.getId(), "id");
    SysUser exist = userMapper.selectById(id);
    if (exist == null) {
      throw BizException.badRequest("用户不存在");
    }
    assertUserInScope(exist);
    // 2. 调整组织时校验存在且在范围内
    if (StrUtil.isNotBlank(req.getOrgId())) {
      long orgId = IdUtil.requireLong(req.getOrgId(), "org_id");
      if (orgMapper.selectById(orgId) == null) {
        throw BizException.badRequest("所属组织不存在");
      }
      dataScopeSupport.assertAllowOrg(
          dataScopeSupport.resolve(CurrentUser.userId()), 0, orgId);
    }
    // 3. 改密：解密 + 策略 + 历史防复用，置强制改密
    String newHash = null;
    if (StrUtil.isNotBlank(req.getPassword())) {
      String plain = pwdCipher.decryptPassword(req.getPassword());
      passwordSupport.validatePolicy(plain);
      passwordSupport.checkSysHistoryAndSave(id, exist.getPasswordHash(), plain);
      newHash = passwordSupport.hash(plain);
    }
    // 4. 按需更新
    SysUser patch = new SysUser();
    patch.setId(id);
    patch.setOrgId(
        StrUtil.isBlank(req.getOrgId()) ? null : IdUtil.requireLong(req.getOrgId(), "org_id"));
    patch.setNickname(StrUtil.blankToDefault(req.getNickname(), null));
    patch.setStatus(
        StrUtil.isBlank(req.getStatus()) ? null : IdUtil.toInt(req.getStatus(), "status", 1));
    patch.setUpdatedBy(CurrentUser.userId());
    userMapper.updateById(patch);
    // 5. 密码单独列级更新（带改密时间与强制改密标记）
    if (newHash != null) {
      SysUser passwordPatch = new SysUser();
      passwordPatch.setId(id);
      passwordPatch.setPasswordHash(newHash);
      passwordPatch.setPasswordChangedAt(LocalDateTime.now());
      passwordPatch.setMustChangePassword(1);
      passwordPatch.setUpdatedBy(CurrentUser.userId());
      userMapper.updateById(passwordPatch);
    }
  }

  /** 目标用户须在操作者数据范围内。 */
  private void assertUserInScope(SysUser target) {
    long operator = CurrentUser.userId();
    long orgId = target.getOrgId() == null ? 0 : target.getOrgId();
    dataScopeSupport.assertAllowUser(
        dataScopeSupport.resolve(operator), operator, target.getId(), orgId);
  }

  /** 校验用户名未被占用。 */
  private void assertUsernameFree(String username) {
    SysUser exist =
        userMapper.selectOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username));
    if (exist != null) {
      throw BizException.badRequest("用户名已存在");
    }
  }

  /** 批量取用户（500 一批）。 */
  private List<SysUser> listByIds(List<Long> ids) {
    List<SysUser> result = new ArrayList<>();
    for (int i = 0; i < ids.size(); i += 500) {
      result.addAll(userMapper.selectByIds(ids.subList(i, Math.min(i + 500, ids.size()))));
    }
    return result;
  }

  /** 批量取用户角色映射（500 一批，避免 N+1）。 */
  private Map<Long, List<Long>> roleIdsOfUsers(List<Long> userIds) {
    Map<Long, List<Long>> result = new HashMap<>();
    if (userIds == null || userIds.isEmpty()) {
      return result;
    }
    for (int i = 0; i < userIds.size(); i += 500) {
      List<Long> chunk = userIds.subList(i, Math.min(i + 500, userIds.size()));
      List<RelUserRole> rows =
          userRoleMapper.selectList(
              new LambdaQueryWrapper<RelUserRole>()
                  .select(RelUserRole::getUserId, RelUserRole::getRoleId)
                  .in(RelUserRole::getUserId, chunk));
      for (RelUserRole row : rows) {
        result.computeIfAbsent(row.getUserId(), key -> new ArrayList<>()).add(row.getRoleId());
      }
    }
    return result;
  }

}
