package io.github.jiangbyte.light.system.infrastructure.adapter.repository;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.system.domain.biz.user.adapter.repository.IBizUserRepository;
import io.github.jiangbyte.light.system.domain.biz.user.model.entity.BizUserEntity;
import io.github.jiangbyte.light.system.infrastructure.dao.biz.user.BizPasswordHistoryMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.biz.user.BizUserMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.biz.user.po.BizPasswordHistory;
import io.github.jiangbyte.light.system.infrastructure.dao.biz.user.po.BizUser;
import io.github.jiangbyte.light.types.page.PageResult;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 门户用户仓储实现：MyBatis-Plus 落地 + PO↔Entity 转换。
 */
@Repository
@RequiredArgsConstructor
public class BizUserRepository implements IBizUserRepository {

    private static final int CHUNK = 500;

    private final BizUserMapper userMapper;
    private final BizPasswordHistoryMapper historyMapper;

    @Override
    public long save(BizUserEntity user) {
        BizUser po = BeanUtil.toBean(user, BizUser.class);
        userMapper.insert(po);
        return po.getId();
    }

    @Override
    public BizUserEntity findById(long id) {
        BizUser po = userMapper.selectById(id);
        return po == null ? null : BeanUtil.toBean(po, BizUserEntity.class);
    }

    @Override
    public BizUserEntity findByUsername(String username) {
        BizUser po =
                userMapper.selectOne(
                        new LambdaQueryWrapper<BizUser>().eq(BizUser::getUsername, username));
        return po == null ? null : BeanUtil.toBean(po, BizUserEntity.class);
    }

    @Override
    public List<BizUserEntity> findByIds(List<Long> ids) {
        List<BizUserEntity> result = new ArrayList<>();
        for (int i = 0; i < ids.size(); i += CHUNK) {
            List<Long> chunk = ids.subList(i, Math.min(i + CHUNK, ids.size()));
            userMapper.selectByIds(chunk).forEach(po -> result.add(BeanUtil.toBean(po, BizUserEntity.class)));
        }
        return result;
    }

    @Override
    public PageResult<BizUserEntity> page(long page, long pageSize, String username, Integer status) {
        LambdaQueryWrapper<BizUser> wrapper =
                new LambdaQueryWrapper<BizUser>()
                        .like(StrUtil.isNotBlank(username), BizUser::getUsername, username)
                        .eq(status != null, BizUser::getStatus, status)
                        .orderByDesc(BizUser::getCreatedAt);
        Page<BizUser> result = userMapper.selectPage(new Page<>(page, pageSize), wrapper);
        return PageResult.of(
                result.getRecords().stream().map(po -> BeanUtil.toBean(po, BizUserEntity.class)).toList(),
                page,
                pageSize,
                result.getTotal());
    }

    @Override
    public void deleteByIds(List<Long> ids) {
        for (int i = 0; i < ids.size(); i += CHUNK) {
            userMapper.deleteByIds(ids.subList(i, Math.min(i + CHUNK, ids.size())));
        }
    }

    @Override
    public void updateProfile(long id, String nickname, Integer status, long operator) {
        LambdaUpdateWrapper<BizUser> update =
                new LambdaUpdateWrapper<BizUser>()
                        .eq(BizUser::getId, id)
                        .set(BizUser::getUpdatedBy, operator)
                        .set(BizUser::getUpdatedAt, LocalDateTime.now());
        if (nickname != null) {
            update.set(BizUser::getNickname, nickname);
        }
        if (status != null) {
            update.set(BizUser::getStatus, status);
            if (status == 1) {
                update.set(BizUser::getFailCount, 0).set(BizUser::getLockedUntil, null);
            } else {
                // 停用递增认证代际，使门户端旧 token 失效（跨服务吊销）
                BizUser current = userMapper.selectById(id);
                if (current != null) {
                    update.set(
                            BizUser::getAuthVersion, nextAuthVersion(current.getAuthVersion()));
                }
            }
        }
        userMapper.update(null, update);
    }

    @Override
    public void updatePassword(long id, String passwordHash, long operator) {
        // 1. 读当前认证代际，ORM 写入 next（禁止 setSql 自增）
        BizUser current = userMapper.selectById(id);
        if (current == null) {
            return;
        }
        // 2. 改密并递增代际、强制下次改密、清空锁定
        userMapper.update(
                null,
                new LambdaUpdateWrapper<BizUser>()
                        .eq(BizUser::getId, id)
                        .set(BizUser::getAuthVersion, nextAuthVersion(current.getAuthVersion()))
                        .set(BizUser::getPasswordHash, passwordHash)
                        .set(BizUser::getPasswordChangedAt, LocalDateTime.now())
                        .set(BizUser::getMustChangePassword, 1)
                        .set(BizUser::getFailCount, 0)
                        .set(BizUser::getLockedUntil, null)
                        .set(BizUser::getUpdatedBy, operator)
                        .set(BizUser::getUpdatedAt, LocalDateTime.now()));
    }

    @Override
    public void unlock(long id, long operator) {
        userMapper.update(
                null,
                new LambdaUpdateWrapper<BizUser>()
                        .eq(BizUser::getId, id)
                        .set(BizUser::getFailCount, 0)
                        .set(BizUser::getLockedUntil, null)
                        .set(BizUser::getUpdatedBy, operator)
                        .set(BizUser::getUpdatedAt, LocalDateTime.now()));
    }

    @Override
    public void deletePasswordHistoryByUserIds(List<Long> userIds) {
        for (int i = 0; i < userIds.size(); i += CHUNK) {
            List<Long> chunk = userIds.subList(i, Math.min(i + CHUNK, userIds.size()));
            historyMapper.delete(
                    new LambdaQueryWrapper<BizPasswordHistory>()
                            .in(BizPasswordHistory::getUserId, chunk));
        }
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
                                .orderByDesc(BizPasswordHistory::getId))
                .getRecords()
                .stream()
                .map(BizPasswordHistory::getPasswordHash)
                .toList();
    }

    @Override
    public void savePasswordHistory(long userId, String passwordHash) {
        BizPasswordHistory history = new BizPasswordHistory();
        history.setUserId(userId);
        history.setPasswordHash(passwordHash);
        historyMapper.insert(history);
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
        historyMapper.delete(
                new LambdaQueryWrapper<BizPasswordHistory>()
                        .eq(BizPasswordHistory::getUserId, userId)
                        .notIn(BizPasswordHistory::getId, keepIds));
    }

    /** 下一认证代际：当前值 +1。 */
    private static long nextAuthVersion(Long current) {
        return (current == null ? 0L : current) + 1L;
    }
}
