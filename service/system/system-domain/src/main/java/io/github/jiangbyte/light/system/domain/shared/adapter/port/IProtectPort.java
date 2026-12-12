package io.github.jiangbyte.light.system.domain.shared.adapter.port;

import io.github.jiangbyte.light.system.domain.shared.model.valobj.RoleRef;

import java.util.List;

/**
 * 保护账号/保护角色/权限天花板端口。
 */
public interface IProtectPort {

    String CODE_SUPER_ADMIN = "super_admin";
    long PROTECTED_USER_ID = 1L;

    boolean operatorIsSuper(long operatorUserId);

    void assertCanMutateUser(long operatorUserId, long targetUserId, boolean allowSelf);

    void assertCanAssignRoles(long operatorUserId, List<RoleRef> roles);

    void assertCanSetPermCode(long operatorUserId, String permCode);

    void assertCanBindResources(long operatorUserId, List<Long> resourceIds);

    void assertCanMutateResources(long operatorUserId, List<Long> resourceIds);

    void assertCanGrantDataScope(IDataScopePort.DataScopeResult opScope, int opMax, int grant);

    void assertCanGrantScopeOrgs(
            IDataScopePort.DataScopeResult opScope, long operatorOrgId, List<Long> orgIds);

    int maxDataScopeOf(long userId);

    long operatorOrgId(long userId);
}
