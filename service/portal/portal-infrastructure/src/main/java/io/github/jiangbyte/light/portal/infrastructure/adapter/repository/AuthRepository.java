package io.github.jiangbyte.light.portal.infrastructure.adapter.repository;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import io.github.jiangbyte.light.portal.domain.auth.adapter.repository.IAuthRepository;
import io.github.jiangbyte.light.portal.domain.auth.model.entity.AuthUserEntity;
import io.github.jiangbyte.light.portal.domain.auth.model.entity.PasswordHistoryEntity;
import io.github.jiangbyte.light.portal.infrastructure.convert.AuthPoConvert;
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
    private final AuthPoConvert convert;

    @Override
    public Optional<AuthUserEntity> findById(long id) {
        return Optional.ofNullable(userMapper.selectById(id)).map(convert::toEntity);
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
        return Optional.ofNullable(po).map(convert::toEntity);
    }

    @Override
    public Optional<AuthUserEntity> findByEmail(String email) {
        BizUser po =
                userMapper.selectOne(new LambdaQueryWrapper<BizUser>().eq(BizUser::getEmail, email));
        return Optional.ofNullable(po).map(convert::toEntity);
    }

    @Override
    public long register(AuthUserEntity user) {
        BizUser po = convert.toPo(user);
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
        // 1. 单语句原子更新：MySQL SET 左到右赋值，IF 比较的是 +1 后的 fail_count
        userMapper.update(
                null,
                new LambdaUpdateWrapper<BizUser>()
                        .eq(BizUser::getId, userId)
                        .setSql(
                                "fail_count = IFNULL(fail_count, 0) + 1, locked_until = IF(fail_count >= {0}, {1},"
                                        + " locked_until)",
                                maxFail,
                                lockUntil)
                        .set(BizUser::getUpdatedAt, LocalDateTime.now()));
        // 2. 回读失败次数（不影响锁定裁决，裁决已由 SQL 完成）
        BizUser latest = userMapper.selectById(userId);
        return latest == null || latest.getFailCount() == null ? 1 : latest.getFailCount();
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
        int rows =
                userMapper.update(
                        null,
                        new LambdaUpdateWrapper<BizUser>()
                                .setSql("auth_version = auth_version + 1")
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
                .selectList(
                        new LambdaQueryWrapper<BizPasswordHistory>()
                                .select(BizPasswordHistory::getPasswordHash)
                                .eq(BizPasswordHistory::getUserId, userId)
                                .orderByDesc(BizPasswordHistory::getCreatedAt)
                                .orderByDesc(BizPasswordHistory::getId)
                                .last("LIMIT " + limit))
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
        historyMapper.insert(convert.toHistoryPo(history));
    }

    @Override
    public void trimPasswordHistory(long userId, int keep) {
        if (keep <= 0) {
            return;
        }
        List<BizPasswordHistory> newest =
                historyMapper.selectList(
                        new LambdaQueryWrapper<BizPasswordHistory>()
                                .select(BizPasswordHistory::getId)
                                .eq(BizPasswordHistory::getUserId, userId)
                                .orderByDesc(BizPasswordHistory::getId)
                                .last("LIMIT " + keep));
        if (newest.isEmpty()) {
            return;
        }
        List<Long> keepIds = newest.stream().map(BizPasswordHistory::getId).toList();
        historyMapper.delete(
                new LambdaQueryWrapper<BizPasswordHistory>()
                        .eq(BizPasswordHistory::getUserId, userId)
                        .notIn(BizPasswordHistory::getId, keepIds));
    }
}
