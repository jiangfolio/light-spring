package io.github.jiangbyte.light.system.infrastructure.adapter.port.shared;

import io.github.jiangbyte.light.system.domain.shared.adapter.port.IDataScopePort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IProtectPort;
import io.github.jiangbyte.light.system.domain.shared.model.valobj.RoleRef;
import io.github.jiangbyte.light.system.infrastructure.dao.role.po.SysRole;
import io.github.jiangbyte.light.system.infrastructure.support.DataScopeSupport;
import io.github.jiangbyte.light.system.infrastructure.support.ProtectSupport;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 保护账号/角色端口实现：角色领域实体转 PO 后委托支撑实现。
 */
@Component
@RequiredArgsConstructor
public class ProtectPort implements IProtectPort {

    private final ProtectSupport support;

    @Override
    public boolean operatorIsSuper(long operatorUserId) {
        return support.operatorIsSuper(operatorUserId);
    }

    @Override
    public void assertCanMutateUser(long operatorUserId, long targetUserId, boolean allowSelf) {
        support.assertCanMutateUser(operatorUserId, targetUserId, allowSelf);
    }

    @Override
    public void assertCanAssignRoles(long operatorUserId, List<RoleRef> roles) {
        List<SysRole> pos =
                roles == null
                        ? List.of()
                        : roles.stream()
                                .map(
                                        r -> {
                                            SysRole po = new SysRole();
                                            po.setId(r.id());
                                            po.setCode(r.code());
                                            po.setDataScope(r.dataScope());
                                            return po;
                                        })
                                .toList();
        support.assertCanAssignRoles(operatorUserId, pos);
    }

    @Override
    public void assertCanSetPermCode(long operatorUserId, String permCode) {
        support.assertCanSetPermCode(operatorUserId, permCode);
    }

    @Override
    public void assertCanBindResources(long operatorUserId, List<Long> resourceIds) {
        support.assertCanBindResources(operatorUserId, resourceIds);
    }

    @Override
    public void assertCanMutateResources(long operatorUserId, List<Long> resourceIds) {
        support.assertCanMutateResources(operatorUserId, resourceIds);
    }

    @Override
    public void assertCanGrantDataScope(
            IDataScopePort.DataScopeResult opScope, int opMax, int grant) {
        support.assertCanGrantDataScope(toSupport(opScope), opMax, grant);
    }

    @Override
    public void assertCanGrantScopeOrgs(
            IDataScopePort.DataScopeResult opScope, long operatorOrgId, List<Long> orgIds) {
        support.assertCanGrantScopeOrgs(toSupport(opScope), operatorOrgId, orgIds);
    }

    @Override
    public int maxDataScopeOf(long userId) {
        return support.maxDataScopeOf(userId);
    }

    @Override
    public long operatorOrgId(long userId) {
        return support.operatorOrgId(userId);
    }

    private DataScopeSupport.DataScopeResult toSupport(IDataScopePort.DataScopeResult r) {
        if (r == null) {
            return null;
        }
        return switch (r) {
            case IDataScopePort.DataScopeResult.All a -> new DataScopeSupport.DataScopeResult.All();
            case IDataScopePort.DataScopeResult.SelfOnly s ->
                    new DataScopeSupport.DataScopeResult.SelfOnly();
            case IDataScopePort.DataScopeResult.Orgs o ->
                    new DataScopeSupport.DataScopeResult.Orgs(o.orgIds());
        };
    }
}
