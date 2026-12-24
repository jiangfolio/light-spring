package io.github.jiangbyte.light.portal.infrastructure.adapter.repository.auth;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.shared.core.util.SafeIn;
import io.github.jiangbyte.light.portal.domain.auth.adapter.repository.IAuthRepository;
import io.github.jiangbyte.light.portal.domain.auth.model.entity.AuthUserEntity;
import io.github.jiangbyte.light.portal.domain.auth.model.entity.PasswordHistoryEntity;
import io.github.jiangbyte.light.portal.infrastructure.dao.biz.user.BizPasswordHistoryMapper;
import io.github.jiangbyte.light.portal.infrastructure.dao.biz.user.BizUserMapper;
import io.github.jiangbyte.light.portal.infrastructure.dao.biz.user.po.BizPasswordHistory;
import io.github.jiangbyte.light.portal.infrastructure.dao.biz.user.po.BizUser;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 认证仓储实现：MyBatis-Plus 落地 + PO↔Entity 转换。
 */
@Repository
@RequiredArgsConstructor
public class AuthRepository implements IAuthRepository {

    private final BizUserMapper userMapper;
    private final BizPasswordHistoryMapper historyMapper;

    @Override
    public Optional<AuthUserEntity> findById(long id) {
        return Optional.ofNullable(userMapper.selectById(id))
                .map(row -> BeanUtil.toBean(row, AuthUserEntity.class));
    }

    @Override
    public Optional<AuthUserEntity> findByUsername(String username) {
        if (StrUtil.isBlank(username)) {
            return Optional.empty();
        }
        BizUser po =
                userMapper.selectOne(
                        new LambdaQueryWrapper<BizUser>()
                                .eq(BizUser::getUsername, username.trim()));
        return Optional.ofNullable(po).map(row -> BeanUtil.toBean(row, AuthUserEntity.class));
    }

    @Override
    public Optional<AuthUserEntity> findByEmail(String email) {
        BizUser po =
                userMapper.selectOne(new LambdaQueryWrapper<BizUser>().eq(BizUser::getEmail, email));
        return Optional.ofNullable(po).map(row -> BeanUtil.toBean(row, AuthUserEntity.class));
    }

    @Override
    public long register(AuthUserEntity user) {
        BizUser po = BeanUtil.toBean(user, BizUser.class);
        userMapper.insert(po);
        return po.getId() == null ? 0L : po.getId();
    }

    @Override
    public void updateEmail(long userId, String email) {
        BizUser upd = new BizUser();
        upd.setId(userId);
        upd.setEmail(email);
        upd.setUpdatedAt(LocalDateTime.now());
        userMapper.updateById(upd);
    }

    @Override
    public int incrementFailCountAndMaybeLock(
            long userId, int maxFail, LocalDateTime lockUntil) {
        // 1. 有限次乐观重试：读当前 fail_count，按旧值条件回写，达阈同步写 locked_until
        LocalDateTime now = LocalDateTime.now();
        for (int attempt = 0; attempt < 3; attempt++) {
            BizUser current = userMapper.selectById(userId);
            if (current == null) {
                return 0;
            }
            int oldFail = current.getFailCount() == null ? 0 : current.getFailCount();
            int newFail = oldFail + 1;
            LambdaUpdateWrapper<BizUser> update =
                    new LambdaUpdateWrapper<BizUser>()
                            .eq(BizUser::getId, userId)
                            .set(BizUser::getFailCount, newFail)
                            .set(BizUser::getUpdatedAt, now);
            if (current.getFailCount() == null) {
                update.isNull(BizUser::getFailCount);
            } else {
                update.eq(BizUser::getFailCount, current.getFailCount());
            }
            if (newFail >= maxFail) {
                update.set(BizUser::getLockedUntil, lockUntil);
            }
            if (userMapper.update(null, update) > 0) {
                return newFail;
            }
        }
        // 2. 重试耗尽：回读当前失败次数
        BizUser latest = userMapper.selectById(userId);
        return latest == null || latest.getFailCount() == null ? 0 : latest.getFailCount();
    }

    @Override
    public void clearAuthFailure(long userId) {
        userMapper.update(
                null,
                new LambdaUpdateWrapper<BizUser>()
                        .eq(BizUser::getId, userId)
                        .set(BizUser::getFailCount, 0)
                        .set(BizUser::getLockedUntil, null)
                        .set(BizUser::getUpdatedAt, LocalDateTime.now()));
    }

    @Override
    public boolean updatePassword(
            long userId, String expectedOldHash, String newHash, LocalDateTime now) {
        // 1. 读当前认证代际，ORM 写入 next（禁止 setSql 自增）
        BizUser current = userMapper.selectById(userId);
        if (current == null) {
            return false;
        }
        // 2. 期望旧哈希条件更新；同步递增 auth_version
        int rows =
                userMapper.update(
                        null,
                        new LambdaUpdateWrapper<BizUser>()
                                .set(BizUser::getAuthVersion, nextAuthVersion(current.getAuthVersion()))
                                .set(BizUser::getPasswordHash, newHash)
                                .set(BizUser::getPasswordChangedAt, now)
                                .set(BizUser::getMustChangePassword, 0)
                                .set(BizUser::getFailCount, 0)
                                .set(BizUser::getLockedUntil, null)
                                .set(BizUser::getUpdatedAt, now)
                                .eq(BizUser::getId, userId)
                                .eq(BizUser::getPasswordHash, expectedOldHash));
        return rows > 0;
    }

    @Override
    public List<String> recentPasswordHashes(long userId, int limit) {
        if (limit <= 0) {
            return List.of();
        }
        return historyMapper
                .selectPage(
                        new Page<>(1, limit, false),
                        new LambdaQueryWrapper<BizPasswordHistory>()
                                .select(BizPasswordHistory::getPasswordHash)
                                .eq(BizPasswordHistory::getUserId, userId)
                                .orderByDesc(BizPasswordHistory::getCreatedAt)
                                .orderByDesc(BizPasswordHistory::getId))
                .getRecords()
                .stream()
                .map(BizPasswordHistory::getPasswordHash)
                .toList();
    }

    @Override
    public void savePasswordHistory(long userId, String passwordHash, LocalDateTime createdAt) {
        PasswordHistoryEntity history = new PasswordHistoryEntity();
        history.setUserId(userId);
        history.setPasswordHash(passwordHash);
        history.setCreatedAt(createdAt);
        historyMapper.insert(BeanUtil.toBean(history, BizPasswordHistory.class));
    }

    @Override
    public void trimPasswordHistory(long userId, int keep) {
        if (keep <= 0) {
            return;
        }
        List<BizPasswordHistory> newest =
                historyMapper
                        .selectPage(
                                new Page<>(1, keep, false),
                                new LambdaQueryWrapper<BizPasswordHistory>()
                                        .select(BizPasswordHistory::getId)
                                        .eq(BizPasswordHistory::getUserId, userId)
                                        .orderByDesc(BizPasswordHistory::getId))
                        .getRecords();
        if (newest.isEmpty()) {
            return;
        }
        List<Long> keepIds = newest.stream().map(BizPasswordHistory::getId).toList();
        LambdaQueryWrapper<BizPasswordHistory> wrapper =
                new LambdaQueryWrapper<BizPasswordHistory>().eq(BizPasswordHistory::getUserId, userId);
        SafeIn.applyNotIn(wrapper, BizPasswordHistory::getId, keepIds);
        historyMapper.delete(wrapper);
    }

    /** 下一认证代际：当前值 +1。 */
    private static long nextAuthVersion(Long current) {
        return (current == null ? 0L : current) + 1L;
    }
}
