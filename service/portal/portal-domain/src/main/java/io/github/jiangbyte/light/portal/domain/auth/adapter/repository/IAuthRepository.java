package io.github.jiangbyte.light.portal.domain.auth.adapter.repository;

import io.github.jiangbyte.light.portal.domain.auth.model.entity.AuthUserEntity;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 认证仓储端口：领域只声明「要存什么/取什么」，实现落在 infrastructure。
 */
public interface IAuthRepository {

    /** 按主键查询用户。 */
    Optional<AuthUserEntity> findById(long id);

    /** 按用户名查询用户（入参去空白）。 */
    Optional<AuthUserEntity> findByUsername(String username);

    /** 按邮箱查询用户。 */
    Optional<AuthUserEntity> findByEmail(String email);

    /** 新增用户，返回自增主键；唯一键冲突由调用方收敛。 */
    long register(AuthUserEntity user);

    /** 更新邮箱列。 */
    void updateEmail(long userId, String email);

    /**
     * 认证失败：单条原子 SQL 累加失败计数，达阈同步写入锁定时间。
     *
     * @return 累加后的失败计数
     */
    int incrementFailCountAndMaybeLock(long userId, int maxFail, LocalDateTime lockUntil);

    /** 登录成功后清空失败计数与锁定时间。 */
    void clearAuthFailure(long userId);

    /**
     * 条件更新密码列（递增认证代际、清除强制改密/失败计数/锁定），要求旧哈希未被并发修改。
     *
     * @return 是否更新成功（并发修改时返回 {@code false}）
     */
    boolean updatePassword(
            long userId, String expectedOldHash, String newHash, LocalDateTime now);

    /** 最近 N 条密码历史哈希（新→旧）。 */
    List<String> recentPasswordHashes(long userId, int limit);

    /** 记录一条被替换的旧密码哈希。 */
    void savePasswordHistory(long userId, String passwordHash, LocalDateTime createdAt);

    /** 裁剪历史为最近 keep 条。 */
    void trimPasswordHistory(long userId, int keep);
}
