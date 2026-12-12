package io.github.jiangbyte.light.portal.domain.auth.service;

import io.github.jiangbyte.light.portal.domain.auth.model.entity.AuthUserEntity;
import io.github.jiangbyte.light.portal.domain.auth.model.valobj.LoginStatus;

/**
 * 认证领域服务：纯业务规则与不变量（登录准入、密码校验、注册校验、历史防复用）。
 */
public interface IAuthService {

    /** 连续失败锁定阈值。 */
    int MAX_FAIL_ATTEMPTS = 5;

    /** 锁定时长（分钟）。 */
    int LOCK_MINUTES = 30;

    /** 登录准入：停用/锁定状态判定。 */
    LoginStatus checkLoginStatus(AuthUserEntity user);

    /** 是否需强制改密（仅标记位）。 */
    boolean mustChangePassword(AuthUserEntity user);

    /** 认证代际快照（空值按 0 处理）。 */
    long authVersion(AuthUserEntity user);

    /** 校验明文密码与用户哈希是否匹配。 */
    boolean passwordMatches(AuthUserEntity user, String plain);

    /** 密码复杂度策略校验。 */
    void validatePolicy(String plain);

    /** 新密码不得与近期历史密码重复。 */
    void rejectReusedPassword(long userId, String plain);

    /** 记录被替换的旧密码哈希并裁剪历史。 */
    void recordPasswordHistory(long userId, String oldHash);

    /** 注册用户名校验：3~32 位字母数字下划线，返回去空白后的值。 */
    String requireUsername(String rawUsername);

    /** 注册昵称校验：去空白、上限 64 字符，缺省回落用户名。 */
    String requireNickname(String rawNickname, String username);

    /** 注册可选邮箱规范化与格式校验；空值返回 {@code null}。 */
    String normalizeRegistrationEmail(String rawEmail);

    /** 用户名占用校验。 */
    void requireUsernameFree(String username);

    /** 邮箱占用校验；excludeUserId 用于换绑时排除自己。 */
    void rejectEmailOccupied(String email, Long excludeUserId);
}
