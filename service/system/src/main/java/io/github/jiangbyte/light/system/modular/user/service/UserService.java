package io.github.jiangbyte.light.system.modular.user.service;

import java.util.Objects;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.audit.AuditSummary;
import io.github.jiangbyte.light.common.auth.CurrentUser;
import io.github.jiangbyte.light.common.auth.SaTokenKits;
import io.github.jiangbyte.light.common.crypto.Sm2PasswordCipher;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.common.page.PageParam;
import io.github.jiangbyte.light.common.page.PageResult;
import io.github.jiangbyte.light.common.response.IdsParam;
import io.github.jiangbyte.light.system.core.support.DataScopeSupport;
import io.github.jiangbyte.light.system.core.support.PasswordSupport;
import io.github.jiangbyte.light.system.core.support.ProtectSupport;
import io.github.jiangbyte.light.system.core.support.ReauthSupport;
import io.github.jiangbyte.light.system.core.support.SessionRegistry;
import io.github.jiangbyte.light.system.modular.org.mapper.SysOrgMapper;
import cn.hutool.core.bean.BeanUtil;
import io.github.jiangbyte.light.system.modular.user.param.UserCreateParam;
import io.github.jiangbyte.light.system.modular.user.param.UserDetailParam;
import io.github.jiangbyte.light.system.modular.user.result.UserResult;
import io.github.jiangbyte.light.system.modular.user.param.UserPageParam;
import io.github.jiangbyte.light.system.modular.user.param.UserUnlockParam;
import io.github.jiangbyte.light.system.modular.user.param.UserUpdateParam;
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
import java.util.regex.Pattern;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 系统用户管理：分页 / 详情 / 增改删 / 解锁。
 */
@Service
@RequiredArgsConstructor
public class UserService {

    /**
     * 用户名规则：3~32 位字母数字下划线（对齐 gozero ValidateUsername）。
     */
    private static final Pattern USERNAME_RE = Pattern.compile("^[a-zA-Z0-9_]{3,32}$");

    private final SysUserMapper userMapper;
    private final SysOrgMapper orgMapper;
    private final RelUserRoleMapper userRoleMapper;
    private final SysPasswordHistoryMapper passwordHistoryMapper;
    private final Sm2PasswordCipher pwdCipher;
    private final PasswordSupport passwordSupport;
    private final ReauthSupport reauthSupport;
    private final SessionRegistry sessionRegistry;
    private final DataScopeSupport dataScopeSupport;
    private final ProtectSupport protectSupport;
    /**
     * 创建用户：组织 / 用户名 / 密码三重校验，置强制改密。
     */
    public void create(UserCreateParam req) {
        long operator = CurrentUser.userId();
        // 1. 校验所属组织存在，且在操作者数据范围内（SelfOnly 需操作者自身组织）
        long orgId = req.getOrgId();
        if (orgMapper.selectById(orgId) == null) {
            throw BizException.badRequest("所属组织不存在");
        }
        dataScopeSupport.assertAllowOrg(
                dataScopeSupport.resolve(operator), operatorOrgId(operator), orgId);
        // 2. 用户名格式与唯一
        String username = req.getUsername().trim();
        validateUsername(username);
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
        user.setStatus((req.getStatus() == null ? 1 : req.getStatus()));
        user.setFailCount(0);
        user.setPasswordChangedAt(LocalDateTime.now());
        user.setMustChangePassword(1);
        user.setCreatedBy(operator);
        user.setUpdatedBy(operator);
        userMapper.insert(user);
        passwordSupport.checkSysHistoryAndSave(user.getId(), null, plain);
        AuditSummary.set("创建用户「" + username + "」");
    }

    /**
     * 删除用户：需二次确认；保护账号（持 super_admin）与本人不可删。
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(IdsParam req) {
        // 1. 二次确认票据（一次性）
        long operator = CurrentUser.userId();
        reauthSupport.require(operator);
        // 2. 解析 ID（去重、上限 100）并全量校验存在性
        List<Long> ids = req.getIds();
        if (ids.isEmpty()) {
            throw BizException.badRequest("缺少 ids");
        }
        if (ids.size() > 100) {
            throw BizException.badRequest("单次最多处理 100 条");
        }
        List<SysUser> users = listByIds(ids);
        if (users.size() != ids.size()) {
            throw BizException.of(404, "用户不存在");
        }
        // 3. 保护账号（角色判定，非超管不可删）与数据范围
        DataScopeSupport.DataScopeResult scope = dataScopeSupport.resolve(operator);
        for (SysUser target : users) {
            protectSupport.assertCanMutateUser(operator, target.getId(), false);
            long orgId = target.getOrgId() == null ? 0 : target.getOrgId();
            dataScopeSupport.assertAllowUser(scope, operator, target.getId(), orgId);
        }
        // 4. 清角色关联与密码历史后删用户
        for (int i = 0; i < ids.size(); i += 500) {
            List<Long> chunk = ids.subList(i, Math.min(i + 500, ids.size()));
            userRoleMapper.delete(
                    new LambdaQueryWrapper<RelUserRole>().in(RelUserRole::getUserId, chunk));
            passwordHistoryMapper.delete(
                    new LambdaQueryWrapper<SysPasswordHistory>().in(SysPasswordHistory::getUserId, chunk));
            userMapper.deleteByIds(chunk);
        }
        // 5. 强退被删用户的在线会话
        for (Long targetId : ids) {
            sessionRegistry.clearUser(SessionRegistry.REALM_ADMIN, targetId);
            SaTokenKits.SYSTEM.logout(targetId);
        }
        AuditSummary.set("删除用户 " + ids.size() + " 个");
    }

    /**
     * 用户详情（含角色 ID 列表）。
     */
    public UserResult detail(UserDetailParam query) {
        long id = query.getId();
        SysUser user = userMapper.selectById(id);
        if (user == null) {
            throw BizException.of(404, "用户不存在");
        }
        assertUserInScope(user);
        return toUserItem(user, roleIdsOfUsers(List.of(id)).getOrDefault(id, List.of()));
    }

    /**
     * 用户分页列表（角色批量补齐，避免 N+1）。
     */
    public PageResult<UserResult> page(UserPageParam query) {
        // 1. 解析分页参数
        var page = PageParam.of(query.getPage(), query.getPage_size());
        // 2. 组装过滤条件
        long operator = CurrentUser.userId();
        DataScopeSupport.DataScopeResult scope = dataScopeSupport.resolve(operator);
        LambdaQueryWrapper<SysUser> wrapper =
                new LambdaQueryWrapper<SysUser>()
                        .like(
                                StrUtil.isNotBlank(query.getUsername()), SysUser::getUsername, query.getUsername())
                        .eq(
                                query.getOrg_id() != null,
                                SysUser::getOrgId,
                                (query.getOrg_id() == null ? 0L : query.getOrg_id()))
                        .eq(
                                query.getStatus() != null,
                                SysUser::getStatus,
                                (query.getStatus() == null ? 1 : query.getStatus()))
                        .orderByDesc(SysUser::getCreatedAt);
        // 3. 按数据范围形态收窄查询；空组织集合直接返回空页
        switch (scope) {
            case DataScopeSupport.DataScopeResult.All() -> {
            }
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
                        .map(user -> toUserItem(user, roleMap.getOrDefault(user.getId(), List.of())))
                        .toList(),
                page.page(),
                page.pageSize(),
                result.getTotal());
    }

    /**
     * 解锁用户：清失败计数与锁定时间（显式置 NULL）。
     */
    public void unlock(UserUnlockParam req) {
        // 1. 二次确认
        long operator = CurrentUser.userId();
        reauthSupport.require(operator);
        // 2. 存在性 + 数据范围 + 保护账号
        long id = req.getId();
        SysUser exist = userMapper.selectById(id);
        if (exist == null) {
            throw BizException.of(404, "用户不存在");
        }
        assertUserInScope(exist);
        protectSupport.assertCanMutateUser(operator, id, false);
        // 3. 列级清锁（LambdaUpdateWrapper 可显式写 NULL）
        userMapper.update(
                null,
                new LambdaUpdateWrapper<SysUser>()
                        .eq(SysUser::getId, id)
                        .set(SysUser::getFailCount, 0)
                        .set(SysUser::getLockedUntil, null)
                        .set(SysUser::getUpdatedBy, operator));
        AuditSummary.set("解锁用户「" + StrUtil.blankToDefault(exist.getUsername(), "") + "」");
    }

    /**
     * 更新用户：仅更新传入字段；改密走二次确认 + 策略 + 历史并踢会话；状态流转带锁定副作用。
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(UserUpdateParam req) {
        long operator = CurrentUser.userId();
        // 1. 存在性 + 数据范围 + 保护账号
        long id = req.getId();
        SysUser exist = userMapper.selectById(id);
        if (exist == null) {
            throw BizException.of(404, "用户不存在");
        }
        assertUserInScope(exist);
        protectSupport.assertCanMutateUser(operator, id, false);
        // 2. 调整组织时校验存在且在范围内（SelfOnly 用操作者自身组织）
        Long newOrgId = null;
        if (req.getOrgId() != null) {
            newOrgId = req.getOrgId();
            if (orgMapper.selectById(newOrgId) == null) {
                throw BizException.badRequest("所属组织不存在");
            }
            dataScopeSupport.assertAllowOrg(
                    dataScopeSupport.resolve(operator), operatorOrgId(operator), newOrgId);
        }
        // 3. 改密：需二次确认 + 策略 + 历史防复用
        String newHash = null;
        if (StrUtil.isNotBlank(req.getPassword())) {
            reauthSupport.require(operator);
            String plain = pwdCipher.decryptPassword(req.getPassword());
            passwordSupport.validatePolicy(plain);
            passwordSupport.checkSysHistoryAndSave(id, exist.getPasswordHash(), plain);
            newHash = passwordSupport.hash(plain);
        }
        // 4. 主体字段更新（LambdaUpdateWrapper 支持显式清锁定/计数）
        Integer newStatus =
                req.getStatus() == null ? null : (req.getStatus() == null ? 1 : req.getStatus());
        LambdaUpdateWrapper<SysUser> update =
                new LambdaUpdateWrapper<SysUser>()
                        .eq(SysUser::getId, id)
                        .set(SysUser::getUpdatedBy, operator);
        if (newOrgId != null) {
            update.set(SysUser::getOrgId, newOrgId);
        }
        if (req.getNickname() != null) {
            update.set(SysUser::getNickname, req.getNickname());
        }
        if (newStatus != null) {
            update.set(SysUser::getStatus, newStatus);
            // 启用时清失败计数与锁定；停用时递增认证代际吊销旧 token（对齐 gozero）
            if (newStatus == 1) {
                update.set(SysUser::getFailCount, 0).set(SysUser::getLockedUntil, null);
            } else {
                update.set(SysUser::getAuthVersion, nextAuthVersion(exist.getAuthVersion()));
            }
        }
        userMapper.update(null, update);
        // 5. 密码列级更新（清锁 + 强制改密），随后踢掉全部会话
        if (newHash != null) {
            // 读最新代际再写入 next（主体更新可能已抬过一代）
            SysUser current = userMapper.selectById(id);
            if (current != null) {
                userMapper.update(
                        null,
                        new LambdaUpdateWrapper<SysUser>()
                                .eq(SysUser::getId, id)
                                .set(
                                        SysUser::getAuthVersion,
                                        nextAuthVersion(current.getAuthVersion()))
                                .set(SysUser::getPasswordHash, newHash)
                                .set(SysUser::getPasswordChangedAt, LocalDateTime.now())
                                .set(SysUser::getMustChangePassword, 1)
                                .set(SysUser::getFailCount, 0)
                                .set(SysUser::getLockedUntil, null)
                                .set(SysUser::getUpdatedBy, operator));
            }
            kickSessions(id);
        }
        // 6. 停用时踢掉其全部会话
        if (newStatus != null && newStatus == 0) {
            kickSessions(id);
        }
        AuditSummary.set("更新用户「" + StrUtil.blankToDefault(exist.getUsername(), "") + "」");
    }

    /**
     * 目标用户须在操作者数据范围内。
     */
    private void assertUserInScope(SysUser target) {
        long operator = CurrentUser.userId();
        long orgId = target.getOrgId() == null ? 0 : target.getOrgId();
        dataScopeSupport.assertAllowUser(
                dataScopeSupport.resolve(operator), operator, target.getId(), orgId);
    }

    /**
     * 操作者组织 ID（0 表示无组织）。
     */
    private long operatorOrgId(long userId) {
        SysUser user = userMapper.selectById(userId);
        return user == null || user.getOrgId() == null ? 0 : user.getOrgId();
    }

    /**
     * 踢掉目标用户全部会话（登记簿 + Sa-Token）。
     */
    private void kickSessions(long userId) {
        sessionRegistry.clearUser(SessionRegistry.REALM_ADMIN, userId);
        try {
            SaTokenKits.SYSTEM.logout(userId);
        } catch (Exception ex) {
            // 无登录上下文时忽略（目标用户可能离线）
        }
    }

    /**
     * 校验用户名格式（对齐 gozero ValidateUsername）。
     */
    private void validateUsername(String username) {
        if (!USERNAME_RE.matcher(username).matches()) {
            throw BizException.badRequest("用户名仅支持字母、数字和下划线，长度 3～32");
        }
    }

    /**
     * 校验用户名未被占用。
     */
    private void assertUsernameFree(String username) {
        SysUser exist =
                userMapper.selectOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username));
        if (exist != null) {
            throw BizException.badRequest("用户名已存在");
        }
    }

    /**
     * 批量取用户（500 一批）。
     */
    private List<SysUser> listByIds(List<Long> ids) {
        List<SysUser> result = new ArrayList<>();
        for (int i = 0; i < ids.size(); i += 500) {
            result.addAll(userMapper.selectByIds(ids.subList(i, Math.min(i + 500, ids.size()))));
        }
        return result;
    }

    /**
     * 批量取用户角色映射（500 一批，避免 N+1）。
     */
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

    private UserResult toUserItem(SysUser user, List<Long> roleIds) {
        UserResult item = BeanUtil.toBean(user, UserResult.class);
        item.setRoleIds(roleIds);
        return item;
    }

    /** 下一认证代际：当前值 +1。 */
    private static long nextAuthVersion(Long current) {
        return (current == null ? 0L : current) + 1L;
    }
}
