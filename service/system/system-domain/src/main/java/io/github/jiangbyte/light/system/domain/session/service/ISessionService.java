package io.github.jiangbyte.light.system.domain.session.service;

import io.github.jiangbyte.light.system.domain.session.model.entity.SessionUserEntity;

/**
 * 会话管理领域服务：端侧（realm）规则、目标访问规则与强退保护。
 *
 * <p>数据范围与在线会话状态属于跨切面能力，由应用层通过 DataScopeSupport / SessionRegistry 校验。
 */
public interface ISessionService {

    /** 管理端会话端侧。 */
    String REALM_ADMIN = "admin";

    /** 门户端会话端侧。 */
    String REALM_BIZ = "biz";

    /** 端侧校验：仅 admin/biz，返回去空白后的值。 */
    String requireRealm(String raw);

    /** 是否管理端端侧。 */
    boolean isAdminRealm(String realm);

    /** 是否门户端端侧。 */
    boolean isBizRealm(String realm);

    /** 该端侧是否需要门户用户分页权限（biz 需要，admin 不需要）。 */
    boolean requiresPortalPermission(String realm);

    /** 强退保护：内置账号与操作者本人不可踢。 */
    void assertKickable(long operatorUserId, long targetUserId);

    /** 目标用户必须存在（不存在抛 404），返回只读用户视图。 */
    SessionUserEntity requireTargetUser(long userId);
}
