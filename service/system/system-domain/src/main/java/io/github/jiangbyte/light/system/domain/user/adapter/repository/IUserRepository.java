package io.github.jiangbyte.light.system.domain.user.adapter.repository;

import io.github.jiangbyte.light.system.domain.user.model.entity.ResourceEntity;
import io.github.jiangbyte.light.system.domain.user.model.entity.RoleEntity;
import io.github.jiangbyte.light.system.domain.user.model.entity.UserEntity;
import io.github.jiangbyte.light.system.domain.user.model.entity.UserFileMeta;
import io.github.jiangbyte.light.system.domain.user.model.entity.UserRoleRelEntity;
import io.github.jiangbyte.light.types.page.PageResult;

import java.util.Collection;
import java.util.List;
import java.util.Set;

/**
 * 系统用户仓储端口：领域只声明「要存什么/取什么」，实现落在 infrastructure。
 */
public interface IUserRepository {

    /** 新增用户，返回自增主键。 */
    long save(UserEntity user);

    UserEntity findById(long id);

    UserEntity findByUsername(String username);

    /** 按 ID 批量查（分片）。 */
    List<UserEntity> findByIds(List<Long> ids);

    /**
     * 用户分页查询。
     *
     * @param onlyUserId 仅查询该用户（仅本人数据范围）；{@code null} 表示不限制
     * @param visibleOrgIds 可见组织 ID 集合；{@code null} 表示不受数据范围限制，空集合表示无可见组织
     */
    PageResult<UserEntity> page(
            long page,
            long pageSize,
            String username,
            Long orgId,
            Integer status,
            Long onlyUserId,
            Collection<Long> visibleOrgIds);

    /** 按 ID 批量删除（分片）。 */
    void deleteByIds(List<Long> ids);

    /** 更新主体字段；状态启停带清锁/递增认证代际副作用。 */
    void updateProfile(long id, Long orgId, String nickname, Integer status, long operator);

    /** 更新密码列（递增认证代际、强制改密、清锁）。 */
    void updatePassword(long id, String passwordHash, long operator);

    /** 解锁：清失败计数与锁定时间。 */
    void unlock(long id, long operator);

    /** 更新头像 object_key。 */
    void updateAvatar(long id, String avatar, long operator);

    /** 按 object_key 取文件元数据（头像归属/类型校验）。 */
    UserFileMeta findFileMetaByKey(String objectKey);

    /** 删除文件元数据（旧头像清理）。 */
    void deleteFileMetaById(long id);

    /** 按用户 ID 批量清密码历史（分片）。 */
    void deletePasswordHistoryByUserIds(List<Long> userIds);

    /** 最近 N 条密码历史哈希（新→旧）。 */
    List<String> recentPasswordHashes(long userId, int limit);

    /** 记录一条被替换的旧密码哈希。 */
    void savePasswordHistory(long userId, String passwordHash);

    /** 裁剪历史为最近 keep 条。 */
    void trimPasswordHistory(long userId, int keep);

    /** 批量取用户-角色关联（分片）。 */
    List<UserRoleRelEntity> findUserRolesByUserIds(List<Long> userIds);

    /** 用户已绑定角色 ID（去重）。 */
    List<Long> findRoleIdsByUserId(long userId);

    /** 在给定角色集合内，用户已绑定的角色 ID。 */
    Set<Long> findBoundRoleIds(long userId, Collection<Long> roleIds);

    /** 新增一条用户-角色关联（幂等由调用方保证）。 */
    void saveUserRole(long userId, long roleId, long operator);

    /** 按用户与角色集合删除关联（分片）。 */
    void deleteUserRoles(long userId, Collection<Long> roleIds);

    /** 按用户 ID 批量删除角色关联（分片）。 */
    void deleteUserRolesByUserIds(List<Long> userIds);

    /** 按 ID 批量取角色（分片，用于存在性与保护校验）。 */
    List<RoleEntity> findRolesByIds(List<Long> roleIds);

    /** 在给定角色集合内取启用角色 ID（分片）。 */
    List<Long> findEnabledRoleIds(Collection<Long> roleIds);

    /** 组织是否存在。 */
    boolean orgExists(long orgId);

    /** 操作者所属组织 ID（0 表示无组织）。 */
    long findUserOrgId(long userId);

    /** 角色绑定资源 ID（去重，分片）。 */
    Set<Long> findResourceIdsByRoleIds(Collection<Long> roleIds);

    /** 按 ID 批量取启用资源（sort/id 升序，分片）。 */
    List<ResourceEntity> findEnabledResourcesByIds(Collection<Long> ids);

    /** 取绑定资源及其全部启用祖先，按 sort/id 升序。 */
    List<ResourceEntity> findEnabledResourcesWithAncestors(Collection<Long> ids);
}
