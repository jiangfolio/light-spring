package io.github.jiangbyte.light.system.domain.auth.service;

import io.github.jiangbyte.light.system.domain.auth.model.entity.AuthUserEntity;
import io.github.jiangbyte.light.system.domain.auth.model.valobj.LoginStatus;

/**
 * 认证领域服务：纯业务规则与不变量（登录准入、密码校验、强制改密/认证代际）。
 */
public interface IAuthService {

    /** 登录准入：停用/锁定状态判定。 */
    LoginStatus checkLoginStatus(AuthUserEntity user);

    /** 是否需强制改密（标记位或密码过期）。 */
    boolean mustChangePassword(AuthUserEntity user);

    /** 认证代际快照（空值按 0 处理）。 */
    long authVersion(AuthUserEntity user);

    /** 校验明文密码与用户哈希是否匹配。 */
    boolean passwordMatches(AuthUserEntity user, String plain);

    /** 密码复杂度策略校验。 */
    void validatePolicy(String plain);

    /** 密码历史防复用：校验并记录被替换的旧哈希。 */
    void checkAndRecordPasswordHistory(long userId, String oldHash, String plain);
}
