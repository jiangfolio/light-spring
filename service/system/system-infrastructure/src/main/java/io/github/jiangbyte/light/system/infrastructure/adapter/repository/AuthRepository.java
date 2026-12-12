package io.github.jiangbyte.light.system.infrastructure.adapter.repository;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import io.github.jiangbyte.light.system.domain.auth.adapter.repository.IAuthRepository;
import io.github.jiangbyte.light.system.domain.auth.model.entity.AuthUserEntity;
import io.github.jiangbyte.light.system.infrastructure.convert.AuthPoConvert;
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
    private final AuthPoConvert convert;

    @Override
    public AuthUserEntity findById(long id) {
        SysUser po = userMapper.selectById(id);
        return po == null ? null : convert.toEntity(po);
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
        return po == null ? null : convert.toEntity(po);
    }

    @Override
    public AuthUserEntity findByEmail(String email) {
        SysUser po =
                userMapper.selectOne(
                        new LambdaQueryWrapper<SysUser>().eq(SysUser::getEmail, email));
        return po == null ? null : convert.toEntity(po);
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
        // 1. 单语句原子更新：累加 fail_count，达阈同步写 locked_until（对齐 gozero IncrFailCount）
        userMapper.update(
                null,
                new LambdaUpdateWrapper<SysUser>()
                        .eq(SysUser::getId, userId)
                        .setSql(
                                "fail_count = IFNULL(fail_count, 0) + 1, locked_until = IF(fail_count >= {0}, {1},"
                                        + " locked_until)",
                                maxFail,
                                lockUntil)
                        .set(SysUser::getUpdatedBy, userId));
        // 2. 回读失败次数，判断是否已锁定
        SysUser latest = userMapper.selectById(userId);
        int newCount = latest == null || latest.getFailCount() == null ? 1 : latest.getFailCount();
        return newCount >= maxFail;
    }

    @Override
    public boolean updatePassword(
            long userId,
            String expectedOldHash,
            String newHash,
            boolean clearLock,
            long operator) {
        LambdaUpdateWrapper<SysUser> update =
                new LambdaUpdateWrapper<SysUser>()
                        .eq(SysUser::getId, userId)
                        .eq(SysUser::getPasswordHash, expectedOldHash)
                        .setSql("auth_version = auth_version + 1")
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
                .selectList(
                        new LambdaQueryWrapper<SysPasswordHistory>()
                                .select(SysPasswordHistory::getPasswordHash)
                                .eq(SysPasswordHistory::getUserId, userId)
                                .orderByDesc(SysPasswordHistory::getId)
                                .last("LIMIT " + limit))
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
                historyMapper.selectList(
                        new LambdaQueryWrapper<SysPasswordHistory>()
                                .select(SysPasswordHistory::getId)
                                .eq(SysPasswordHistory::getUserId, userId)
                                .orderByDesc(SysPasswordHistory::getId)
                                .last("LIMIT " + keep));
        if (newest.isEmpty()) {
            return;
        }
        List<Long> keepIds = newest.stream().map(SysPasswordHistory::getId).toList();
        historyMapper.delete(
                new LambdaQueryWrapper<SysPasswordHistory>()
                        .eq(SysPasswordHistory::getUserId, userId)
                        .notIn(SysPasswordHistory::getId, keepIds));
    }
}
