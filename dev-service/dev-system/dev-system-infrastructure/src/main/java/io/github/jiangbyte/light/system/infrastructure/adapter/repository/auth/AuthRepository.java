package io.github.jiangbyte.light.system.infrastructure.adapter.repository.auth;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.shared.core.util.SafeIn;
import io.github.jiangbyte.light.system.domain.auth.adapter.repository.IAuthRepository;
import io.github.jiangbyte.light.system.domain.auth.model.entity.AuthUserEntity;
import io.github.jiangbyte.light.system.infrastructure.dao.user.SysPasswordHistoryMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.user.SysUserMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.user.po.SysPasswordHistory;
import io.github.jiangbyte.light.system.infrastructure.dao.user.po.SysUser;

import java.time.LocalDateTime;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 认证仓储实现：MyBatis-Plus 落地 + PO↔Entity 转换。
 */
@Repository
@RequiredArgsConstructor
public class AuthRepository implements IAuthRepository {

    private final SysUserMapper userMapper;
    private final SysPasswordHistoryMapper historyMapper;

    @Override
    public AuthUserEntity findById(long id) {
        SysUser po = userMapper.selectById(id);
        return po == null ? null : BeanUtil.toBean(po, AuthUserEntity.class);
    }

    @Override
    public AuthUserEntity findByUsername(String username) {
        if (StrUtil.isBlank(username)) {
            return null;
        }
        SysUser po =
                userMapper.selectOne(
                        new LambdaQueryWrapper<SysUser>()
                                .eq(SysUser::getUsername, username.trim()));
        return po == null ? null : BeanUtil.toBean(po, AuthUserEntity.class);
    }

    @Override
    public AuthUserEntity findByEmail(String email) {
        SysUser po =
                userMapper.selectOne(
                        new LambdaQueryWrapper<SysUser>().eq(SysUser::getEmail, email));
        return po == null ? null : BeanUtil.toBean(po, AuthUserEntity.class);
    }

    @Override
    public void updateEmail(long userId, String email) {
        SysUser patch = new SysUser();
        patch.setId(userId);
        patch.setEmail(email);
        patch.setUpdatedBy(userId);
        userMapper.updateById(patch);
    }

    @Override
    public void clearAuthFailure(long userId, boolean mustChange) {
        userMapper.update(
                null,
                new LambdaUpdateWrapper<SysUser>()
                        .eq(SysUser::getId, userId)
                        .set(SysUser::getFailCount, 0)
                        .set(SysUser::getLockedUntil, null)
                        .set(SysUser::getMustChangePassword, mustChange ? 1 : 0)
                        .set(SysUser::getUpdatedBy, userId));
    }

    @Override
    public boolean incrementFailCountAndMaybeLock(
            long userId, int maxFail, LocalDateTime lockUntil) {
        // 1. 有限次乐观重试：读当前 fail_count，按旧值条件回写，达阈同步写 locked_until
        for (int attempt = 0; attempt < 3; attempt++) {
            SysUser current = userMapper.selectById(userId);
            if (current == null) {
                return false;
            }
            int oldFail = current.getFailCount() == null ? 0 : current.getFailCount();
            int newFail = oldFail + 1;
            LambdaUpdateWrapper<SysUser> update =
                    new LambdaUpdateWrapper<SysUser>()
                            .eq(SysUser::getId, userId)
                            .set(SysUser::getFailCount, newFail)
                            .set(SysUser::getUpdatedBy, userId);
            if (current.getFailCount() == null) {
                update.isNull(SysUser::getFailCount);
            } else {
                update.eq(SysUser::getFailCount, current.getFailCount());
            }
            if (newFail >= maxFail) {
                update.set(SysUser::getLockedUntil, lockUntil);
            }
            if (userMapper.update(null, update) > 0) {
                return newFail >= maxFail;
            }
        }
        // 2. 重试耗尽：回读裁决是否已锁定
        SysUser latest = userMapper.selectById(userId);
        int count = latest == null || latest.getFailCount() == null ? 0 : latest.getFailCount();
        return count >= maxFail;
    }

    @Override
    public boolean updatePassword(
            long userId,
            String expectedOldHash,
            String newHash,
            boolean clearLock,
            long operator) {
        // 1. 读当前认证代际，ORM 写入 next（禁止 setSql 自增）
        SysUser current = userMapper.selectById(userId);
        if (current == null) {
            return false;
        }
        // 2. 期望旧哈希条件更新；同步递增 auth_version
        LambdaUpdateWrapper<SysUser> update =
                new LambdaUpdateWrapper<SysUser>()
                        .eq(SysUser::getId, userId)
                        .eq(SysUser::getPasswordHash, expectedOldHash)
                        .set(SysUser::getAuthVersion, nextAuthVersion(current.getAuthVersion()))
                        .set(SysUser::getPasswordHash, newHash)
                        .set(SysUser::getPasswordChangedAt, LocalDateTime.now())
                        .set(SysUser::getMustChangePassword, 0)
                        .set(SysUser::getUpdatedBy, operator);
        if (clearLock) {
            update.set(SysUser::getFailCount, 0).set(SysUser::getLockedUntil, null);
        }
        return userMapper.update(null, update) > 0;
    }

    @Override
    public List<String> recentPasswordHashes(long userId, int limit) {
        if (limit <= 0) {
            return List.of();
        }
        return historyMapper
                .selectPage(
                        new Page<>(1, limit, false),
                        new LambdaQueryWrapper<SysPasswordHistory>()
                                .select(SysPasswordHistory::getPasswordHash)
                                .eq(SysPasswordHistory::getUserId, userId)
                                .orderByDesc(SysPasswordHistory::getId))
                .getRecords()
                .stream()
                .map(SysPasswordHistory::getPasswordHash)
                .toList();
    }

    @Override
    public void savePasswordHistory(long userId, String passwordHash) {
        SysPasswordHistory history = new SysPasswordHistory();
        history.setUserId(userId);
        history.setPasswordHash(passwordHash);
        historyMapper.insert(history);
    }

    @Override
    public void trimPasswordHistory(long userId, int keep) {
        if (keep <= 0) {
            return;
        }
        List<SysPasswordHistory> newest =
                historyMapper
                        .selectPage(
                                new Page<>(1, keep, false),
                                new LambdaQueryWrapper<SysPasswordHistory>()
                                        .select(SysPasswordHistory::getId)
                                        .eq(SysPasswordHistory::getUserId, userId)
                                        .orderByDesc(SysPasswordHistory::getId))
                        .getRecords();
        if (newest.isEmpty()) {
            return;
        }
        List<Long> keepIds = newest.stream().map(SysPasswordHistory::getId).toList();
        LambdaQueryWrapper<SysPasswordHistory> wrapper =
                new LambdaQueryWrapper<SysPasswordHistory>().eq(SysPasswordHistory::getUserId, userId);
        SafeIn.applyNotIn(wrapper, SysPasswordHistory::getId, keepIds);
        historyMapper.delete(wrapper);
    }

    /** 下一认证代际：当前值 +1。 */
    private static long nextAuthVersion(Long current) {
        return (current == null ? 0L : current) + 1L;
    }
}
