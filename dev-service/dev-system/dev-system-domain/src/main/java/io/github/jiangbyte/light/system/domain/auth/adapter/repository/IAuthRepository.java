package io.github.jiangbyte.light.system.domain.auth.adapter.repository;

import io.github.jiangbyte.light.system.domain.auth.model.entity.AuthUserEntity;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 认证仓储端口：领域只声明「要存什么/取什么」，实现落在 infrastructure。
 */
public interface IAuthRepository {

    AuthUserEntity findById(long id);

    AuthUserEntity findByUsername(String username);

    AuthUserEntity findByEmail(String email);

    /** 更新邮箱列。 */
    void updateEmail(long userId, String email);

    /**
     * 登录成功后清空失败计数/锁定时间，并按需写入强制改密标记。
     */
    void clearAuthFailure(long userId, boolean mustChange);

    /**
     * 认证失败：单条原子 SQL 累加失败计数，达阈同步写入锁定时间。
     *
     * @return 是否已达锁定阈值
     */
    boolean incrementFailCountAndMaybeLock(long userId, int maxFail, LocalDateTime lockUntil);

    /**
     * 更新密码列（递增认证代际、清除强制改密、按需清锁），要求旧哈希未被并发修改。
     *
     * @return 是否更新成功（并发修改时返回 {@code false}）
     */
    boolean updatePassword(
            long userId,
            String expectedOldHash,
            String newHash,
            boolean clearLock,
            long operator);

    /** 最近 N 条密码历史哈希（新→旧）。 */
    List<String> recentPasswordHashes(long userId, int limit);

    /** 记录一条被替换的旧密码哈希。 */
    void savePasswordHistory(long userId, String passwordHash);

    /** 裁剪历史为最近 keep 条。 */
    void trimPasswordHistory(long userId, int keep);
}
