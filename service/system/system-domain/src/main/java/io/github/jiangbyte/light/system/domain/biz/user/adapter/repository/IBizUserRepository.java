package io.github.jiangbyte.light.system.domain.biz.user.adapter.repository;

import io.github.jiangbyte.light.system.domain.biz.user.model.entity.BizUserEntity;
import io.github.jiangbyte.light.types.page.PageResult;

import java.util.List;

/**
 * 门户用户仓储端口：领域只声明「要存什么/取什么」，实现落在 infrastructure。
 */
public interface IBizUserRepository {

    /** 新增用户，返回自增主键。 */
    long save(BizUserEntity user);

    BizUserEntity findById(long id);

    BizUserEntity findByUsername(String username);

    /** 按 ID 批量查（分片）。 */
    List<BizUserEntity> findByIds(List<Long> ids);

    /** 分页查询。 */
    PageResult<BizUserEntity> page(long page, long pageSize, String username, Integer status);

    /** 按 ID 批量删除。 */
    void deleteByIds(List<Long> ids);

    /** 更新昵称/状态（状态启停带清锁/递增认证代际副作用）。 */
    void updateProfile(long id, String nickname, Integer status, long operator);

    /** 更新密码列（递增认证代际、强制改密、清锁）。 */
    void updatePassword(long id, String passwordHash, long operator);

    /** 解锁：清失败计数与锁定时间。 */
    void unlock(long id, long operator);

    /** 按用户 ID 批量清密码历史。 */
    void deletePasswordHistoryByUserIds(List<Long> userIds);

    /** 最近 N 条密码历史哈希（新→旧）。 */
    List<String> recentPasswordHashes(long userId, int limit);

    /** 记录一条被替换的旧密码哈希。 */
    void savePasswordHistory(long userId, String passwordHash);

    /** 裁剪历史为最近 keep 条。 */
    void trimPasswordHistory(long userId, int keep);
}
