package io.github.jiangbyte.light.system.domain.shared.adapter.port;

import java.util.List;
import java.util.Set;

/**
 * 数据范围端口。
 */
public interface IDataScopePort {

    int SCOPE_SELF = 1;
    int SCOPE_DEPT = 2;
    int SCOPE_DEPT_BELOW = 3;
    int SCOPE_CUSTOM = 4;
    int SCOPE_ALL = 5;

    DataScopeResult resolve(long userId);

    void assertAllowUser(DataScopeResult scope, long selfUserId, long targetUserId, long targetOrgId);

    void assertAllowOrg(DataScopeResult scope, long selfOrgId, long targetOrgId);

    void assertAllowSysFile(long createdBy);

    void assertRoleHoldersInScope(long operatorId, long roleId);

    Set<Long> listDescendantIds(List<Long> rootIds);

    sealed interface DataScopeResult {

        record All() implements DataScopeResult {}

        record SelfOnly() implements DataScopeResult {}

        record Orgs(Set<Long> orgIds) implements DataScopeResult {}
    }
}
