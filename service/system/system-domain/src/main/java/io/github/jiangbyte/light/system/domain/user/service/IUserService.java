package io.github.jiangbyte.light.system.domain.user.service;

import io.github.jiangbyte.light.system.domain.user.model.entity.RoleEntity;

import java.util.Collection;
import java.util.List;

/**
 * 系统用户领域服务：用户名/密码规则、历史防复用、用户状态副作用与角色/资源不变量。
 */
public interface IUserService {

    /** 用户名格式校验。 */
    void validateUsername(String username);

    /** 用户名唯一性校验。 */
    void assertUsernameFree(String username);

    /** 密码复杂度策略校验。 */
    void validatePolicy(String plain);

    /** 密码历史防复用：校验并记录被替换的旧哈希。 */
    void checkAndRecordPasswordHistory(long userId, String oldHash, String plain);

    /** 主体更新（含启停副作用：启用清锁、停用递增认证代际）。 */
    void updateProfile(long userId, Long orgId, String nickname, Integer status, long operator);

    /** 密码列更新（含清锁、强制改密、认证代际递增副作用）。 */
    void updatePassword(long userId, String passwordHash, long operator);

    /** 解锁：清失败计数与锁定时间。 */
    void unlock(long userId, long operator);

    /** 角色集合不能为空。 */
    void assertRoleIdsNotEmpty(Collection<Long> roleIds);

    /** 请求的角色必须全部存在。 */
    void assertRolesExist(Collection<Long> roleIds, List<RoleEntity> roles);

    /** 资源树仅允许查询本人。 */
    void assertSelfOnlyResourceQuery(long currentUserId, long targetUserId);
}
