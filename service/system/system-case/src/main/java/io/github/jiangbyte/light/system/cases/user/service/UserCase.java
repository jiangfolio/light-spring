package io.github.jiangbyte.light.system.cases.user.service;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.infrastructure.auth.SaTokenKits;
import io.github.jiangbyte.light.system.api.user.dto.UserCreateReq;
import io.github.jiangbyte.light.system.api.user.dto.UserDetailQuery;
import io.github.jiangbyte.light.system.api.user.dto.UserItem;
import io.github.jiangbyte.light.system.api.user.dto.UserPageQuery;
import io.github.jiangbyte.light.system.api.user.dto.UserUnlockReq;
import io.github.jiangbyte.light.system.api.user.dto.UserUpdateReq;
import io.github.jiangbyte.light.system.cases.user.convert.UserConvert;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IAuditPort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.ICurrentUserPort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IPasswordPort;
import io.github.jiangbyte.light.system.domain.user.adapter.repository.IUserRepository;
import io.github.jiangbyte.light.system.domain.user.model.entity.UserEntity;
import io.github.jiangbyte.light.system.domain.user.model.entity.UserRoleRelEntity;
import io.github.jiangbyte.light.system.domain.user.service.IUserService;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IDataScopePort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IProtectPort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IReauthPort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.ISessionRegistryPort;
import io.github.jiangbyte.light.types.exception.BizException;
import io.github.jiangbyte.light.types.page.PageQuery;
import io.github.jiangbyte.light.types.page.PageResult;
import io.github.jiangbyte.light.types.response.IdResp;
import io.github.jiangbyte.light.types.response.IdsReq;
import io.github.jiangbyte.light.types.util.IdUtil;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 系统用户管理：分页 / 详情 / 增改删 / 解锁。
 */
@Service
@RequiredArgsConstructor
public class UserCase implements IUserCase {

    private final IUserRepository repository;
    private final IUserService domainService;
    private final IPasswordPort passwordPort;
    private final ICurrentUserPort currentUser;
    private final IAuditPort audit;
    private final IReauthPort reauthSupport;
    private final ISessionRegistryPort sessionRegistry;
    private final IDataScopePort dataScopeSupport;
    private final IProtectPort protectSupport;
    private final UserConvert userConvert;

    /**
     * 创建用户：组织 / 用户名 / 密码三重校验，置强制改密。
     */
    @Override
    public IdResp create(UserCreateReq req) {
        long operator = currentUser.userId();
        // 1. 校验所属组织存在，且在操作者数据范围内（SelfOnly 需操作者自身组织）
        long orgId = IdUtil.requireLong(req.getOrgId(), "org_id");
        if (!repository.orgExists(orgId)) {
            throw BizException.badRequest("所属组织不存在");
        }
        dataScopeSupport.assertAllowOrg(
                dataScopeSupport.resolve(operator), operatorOrgId(operator), orgId);
        // 2. 用户名格式与唯一
        String username = req.getUsername().trim();
        domainService.validateUsername(username);
        domainService.assertUsernameFree(username);
        // 3. 解密并校验密码策略
        String plain = passwordPort.decrypt(req.getPassword());
        domainService.validatePolicy(plain);
        // 4. 落库（强制改密，首次登录引导改密）
        UserEntity user = new UserEntity();
        user.setOrgId(orgId);
        user.setUsername(username);
        user.setPasswordHash(passwordPort.hash(plain));
        user.setNickname(StrUtil.blankToDefault(req.getNickname(), ""));
        user.setStatus(IdUtil.toInt(req.getStatus(), "status", 1));
        user.setFailCount(0);
        user.setPasswordChangedAt(LocalDateTime.now());
        user.setMustChangePassword(1);
        user.setCreatedBy(operator);
        user.setUpdatedBy(operator);
        long id = repository.save(user);
        domainService.checkAndRecordPasswordHistory(id, null, plain);
        audit.setSummary("创建用户「" + username + "」");
        return IdResp.of(id);
    }

    /**
     * 删除用户：需二次确认；保护账号（持 super_admin）与本人不可删。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(IdsReq req) {
        // 1. 二次确认票据（一次性）
        long operator = currentUser.userId();
        reauthSupport.require(operator);
        // 2. 解析 ID（去重、上限 100）并全量校验存在性
        List<Long> ids = IdUtil.parseIds(req.getIds(), Integer.MAX_VALUE);
        if (ids.isEmpty()) {
            throw BizException.badRequest("缺少 ids");
        }
        if (ids.size() > 100) {
            throw BizException.badRequest("单次最多处理 100 条");
        }
        List<UserEntity> users = repository.findByIds(ids);
        if (users.size() != ids.size()) {
            throw BizException.of(404, "用户不存在");
        }
        // 3. 保护账号（角色判定，非超管不可删）与数据范围
        IDataScopePort.DataScopeResult scope = dataScopeSupport.resolve(operator);
        for (UserEntity target : users) {
            protectSupport.assertCanMutateUser(operator, target.getId(), false);
            long orgId = target.getOrgId() == null ? 0 : target.getOrgId();
            dataScopeSupport.assertAllowUser(scope, operator, target.getId(), orgId);
        }
        // 4. 清角色关联与密码历史后删用户
        repository.deleteUserRolesByUserIds(ids);
        repository.deletePasswordHistoryByUserIds(ids);
        repository.deleteByIds(ids);
        // 5. 强退被删用户的在线会话
        for (Long targetId : ids) {
            sessionRegistry.clearUser(ISessionRegistryPort.REALM_ADMIN, targetId);
            SaTokenKits.SYSTEM.logout(targetId);
        }
        audit.setSummary("删除用户 " + ids.size() + " 个");
    }

    /**
     * 用户详情（含角色 ID 列表）。
     */
    @Override
    public UserItem detail(UserDetailQuery query) {
        long id = IdUtil.requireLong(query.getId(), "id");
        UserEntity user = repository.findById(id);
        if (user == null) {
            throw BizException.of(404, "用户不存在");
        }
        assertUserInScope(user);
        return userConvert.toItem(user, roleIdsOfUsers(List.of(id)).getOrDefault(id, List.of()));
    }

    /**
     * 用户分页列表（角色批量补齐，避免 N+1）。
     */
    @Override
    public PageResult<UserItem> page(UserPageQuery query) {
        // 1. 解析分页参数
        var page = PageQuery.of(query.getPage(), query.getPage_size());
        // 2. 组装过滤条件
        long operator = currentUser.userId();
        IDataScopePort.DataScopeResult scope = dataScopeSupport.resolve(operator);
        Long onlyUserId = null;
        Collection<Long> visibleOrgIds = null;
        // 3. 按数据范围形态收窄查询；空组织集合直接返回空页
        switch (scope) {
            case IDataScopePort.DataScopeResult.All() -> {
            }
            case IDataScopePort.DataScopeResult.SelfOnly() -> onlyUserId = operator;
            case IDataScopePort.DataScopeResult.Orgs(var orgIds) -> {
                if (orgIds.isEmpty()) {
                    return PageResult.of(List.of(), page.page(), page.pageSize(), 0);
                }
                visibleOrgIds = orgIds;
            }
        }
        // 4. 分页查询并批量补齐当前页角色，避免 N+1
        PageResult<UserEntity> result =
                repository.page(
                        page.page(),
                        page.pageSize(),
                        query.getUsername(),
                        StrUtil.isBlank(query.getOrg_id())
                                ? null
                                : IdUtil.toLong(query.getOrg_id(), "org_id", 0),
                        StrUtil.isBlank(query.getStatus())
                                ? null
                                : IdUtil.toInt(query.getStatus(), "status", 1),
                        onlyUserId,
                        visibleOrgIds);
        List<UserEntity> records = result.getItems();
        List<Long> userIds = records.stream().map(UserEntity::getId).toList();
        Map<Long, List<Long>> roleMap = roleIdsOfUsers(userIds);
        return PageResult.of(
                records.stream()
                        .map(
                                user ->
                                        userConvert.toItem(
                                                user,
                                                roleMap.getOrDefault(user.getId(), List.of())))
                        .toList(),
                page.page(),
                page.pageSize(),
                Long.parseLong(result.getTotal()));
    }

    /**
     * 解锁用户：清失败计数与锁定时间（显式置 NULL）。
     */
    @Override
    public void unlock(UserUnlockReq req) {
        // 1. 二次确认
        long operator = currentUser.userId();
        reauthSupport.require(operator);
        // 2. 存在性 + 数据范围 + 保护账号
        long id = IdUtil.requireLong(req.getId(), "id");
        UserEntity exist = repository.findById(id);
        if (exist == null) {
            throw BizException.of(404, "用户不存在");
        }
        assertUserInScope(exist);
        protectSupport.assertCanMutateUser(operator, id, false);
        // 3. 列级清锁（LambdaUpdateWrapper 可显式写 NULL）
        domainService.unlock(id, operator);
        audit.setSummary("解锁用户「" + StrUtil.blankToDefault(exist.getUsername(), "") + "」");
    }

    /**
     * 更新用户：仅更新传入字段；改密走二次确认 + 策略 + 历史并踢会话；状态流转带锁定副作用。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(UserUpdateReq req) {
        long operator = currentUser.userId();
        // 1. 存在性 + 数据范围 + 保护账号
        long id = IdUtil.requireLong(req.getId(), "id");
        UserEntity exist = repository.findById(id);
        if (exist == null) {
            throw BizException.of(404, "用户不存在");
        }
        assertUserInScope(exist);
        protectSupport.assertCanMutateUser(operator, id, false);
        // 2. 调整组织时校验存在且在范围内（SelfOnly 用操作者自身组织）
        Long newOrgId = null;
        if (StrUtil.isNotBlank(req.getOrgId())) {
            newOrgId = IdUtil.requireLong(req.getOrgId(), "org_id");
            if (!repository.orgExists(newOrgId)) {
                throw BizException.badRequest("所属组织不存在");
            }
            dataScopeSupport.assertAllowOrg(
                    dataScopeSupport.resolve(operator), operatorOrgId(operator), newOrgId);
        }
        // 3. 改密：需二次确认 + 策略 + 历史防复用
        String newHash = null;
        if (StrUtil.isNotBlank(req.getPassword())) {
            reauthSupport.require(operator);
            String plain = passwordPort.decrypt(req.getPassword());
            domainService.validatePolicy(plain);
            domainService.checkAndRecordPasswordHistory(id, exist.getPasswordHash(), plain);
            newHash = passwordPort.hash(plain);
        }
        // 4. 主体字段更新（LambdaUpdateWrapper 支持显式清锁定/计数）
        Integer newStatus =
                StrUtil.isBlank(req.getStatus()) ? null : IdUtil.toInt(req.getStatus(), "status", 1);
        domainService.updateProfile(id, newOrgId, req.getNickname(), newStatus, operator);
        // 5. 密码列级更新（清锁 + 强制改密），随后踢掉全部会话
        if (newHash != null) {
            domainService.updatePassword(id, newHash, operator);
            kickSessions(id);
        }
        // 6. 停用时踢掉其全部会话
        if (newStatus != null && newStatus == 0) {
            kickSessions(id);
        }
        audit.setSummary("更新用户「" + StrUtil.blankToDefault(exist.getUsername(), "") + "」");
    }

    /**
     * 目标用户须在操作者数据范围内。
     */
    private void assertUserInScope(UserEntity target) {
        long operator = currentUser.userId();
        long orgId = target.getOrgId() == null ? 0 : target.getOrgId();
        dataScopeSupport.assertAllowUser(
                dataScopeSupport.resolve(operator), operator, target.getId(), orgId);
    }

    /**
     * 操作者组织 ID（0 表示无组织）。
     */
    private long operatorOrgId(long userId) {
        return repository.findUserOrgId(userId);
    }

    /**
     * 踢掉目标用户全部会话（登记簿 + Sa-Token）。
     */
    private void kickSessions(long userId) {
        sessionRegistry.clearUser(ISessionRegistryPort.REALM_ADMIN, userId);
        try {
            SaTokenKits.SYSTEM.logout(userId);
        } catch (Exception ex) {
            // 无登录上下文时忽略（目标用户可能离线）
        }
    }

    /**
     * 批量取用户角色映射（500 一批，避免 N+1）。
     */
    private Map<Long, List<Long>> roleIdsOfUsers(List<Long> userIds) {
        Map<Long, List<Long>> result = new HashMap<>();
        if (userIds == null || userIds.isEmpty()) {
            return result;
        }
        for (UserRoleRelEntity row : repository.findUserRolesByUserIds(userIds)) {
            result.computeIfAbsent(row.getUserId(), key -> new ArrayList<>()).add(row.getRoleId());
        }
        return result;
    }
}
