package io.github.jiangbyte.light.system.domain.role.service;

import io.github.jiangbyte.light.system.domain.role.model.entity.RoleEntity;

import java.util.List;

/**
 * 角色领域服务：编码唯一、数据范围枚举、保护角色与绑定不变量。
 */
public interface IRoleService {

    /** 角色编码唯一性校验（排除自身）。 */
    void assertCodeFree(String code, Long selfId);

    /** 数据范围枚举校验。 */
    void assertDataScope(int dataScope);

    /** 是否为「指定部门」数据范围。 */
    boolean isCustomScope(Integer dataScope);

    /** 绑定资源时资源 ID 不能为空。 */
    void assertResourceIdsPresent(List<Long> resourceIds);

    /** 保护角色约束：非超管不可变更，保护角色编码不可修改。 */
    void assertCanMutateRole(RoleEntity role, boolean operatorIsSuper, String newCode);

    /** 批量保护角色约束。 */
    void assertCanMutateRoles(List<RoleEntity> roles, boolean operatorIsSuper);

    /** 保护角色仅超管可分配。 */
    void assertCanAssignProtectedRoles(List<RoleEntity> roles, boolean operatorIsSuper);
}
