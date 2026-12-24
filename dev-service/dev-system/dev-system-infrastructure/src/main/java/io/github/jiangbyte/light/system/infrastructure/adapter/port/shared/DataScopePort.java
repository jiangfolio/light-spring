package io.github.jiangbyte.light.system.infrastructure.adapter.port.shared;

import io.github.jiangbyte.light.system.domain.shared.adapter.port.IDataScopePort;
import io.github.jiangbyte.light.system.infrastructure.support.DataScopeSupport;

import java.util.List;
import java.util.Set;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 数据范围端口实现：在领域范围类型与支撑实现类型间转换。
 */
@Component
@RequiredArgsConstructor
public class DataScopePort implements IDataScopePort {

    private final DataScopeSupport support;

    @Override
    public DataScopeResult resolve(long userId) {
        return toDomain(support.resolve(userId));
    }

    @Override
    public void assertAllowUser(DataScopeResult scope, long selfUserId, long targetUserId, long targetOrgId) {
        support.assertAllowUser(toSupport(scope), selfUserId, targetUserId, targetOrgId);
    }

    @Override
    public void assertAllowOrg(DataScopeResult scope, long selfOrgId, long targetOrgId) {
        support.assertAllowOrg(toSupport(scope), selfOrgId, targetOrgId);
    }

    @Override
    public void assertAllowSysFile(long createdBy) {
        support.assertAllowSysFile(createdBy);
    }

    @Override
    public void assertRoleHoldersInScope(long operatorId, long roleId) {
        support.assertRoleHoldersInScope(operatorId, roleId);
    }

    @Override
    public Set<Long> listDescendantIds(List<Long> rootIds) {
        return support.listDescendantIds(rootIds);
    }

    private DataScopeResult toDomain(DataScopeSupport.DataScopeResult r) {
        return switch (r) {
            case DataScopeSupport.DataScopeResult.All a -> new DataScopeResult.All();
            case DataScopeSupport.DataScopeResult.SelfOnly s -> new DataScopeResult.SelfOnly();
            case DataScopeSupport.DataScopeResult.Orgs o -> new DataScopeResult.Orgs(o.orgIds());
        };
    }

    private DataScopeSupport.DataScopeResult toSupport(DataScopeResult r) {
        return switch (r) {
            case DataScopeResult.All a -> new DataScopeSupport.DataScopeResult.All();
            case DataScopeResult.SelfOnly s -> new DataScopeSupport.DataScopeResult.SelfOnly();
            case DataScopeResult.Orgs o -> new DataScopeSupport.DataScopeResult.Orgs(o.orgIds());
        };
    }
}
