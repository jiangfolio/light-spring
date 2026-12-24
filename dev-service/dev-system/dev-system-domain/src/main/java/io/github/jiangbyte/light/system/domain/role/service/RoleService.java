package io.github.jiangbyte.light.system.domain.role.service;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.system.domain.role.adapter.repository.IRoleRepository;
import io.github.jiangbyte.light.system.domain.role.model.entity.RoleEntity;
import io.github.jiangbyte.light.shared.core.exception.BizException;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 角色领域服务实现：编码唯一性、数据范围枚举与保护角色不变量。
 */
@Service
@RequiredArgsConstructor
public class RoleService implements IRoleService {

    private static final String CODE_SUPER_ADMIN = "super_admin";
    private static final int SCOPE_CUSTOM = 4;
    private static final List<Integer> DATA_SCOPES = List.of(1, 2, 3, 4, 5);

    private final IRoleRepository repository;

    @Override
    public void assertCodeFree(String code, Long selfId) {
        if (StrUtil.isBlank(code)) {
            return;
        }
        RoleEntity exist = repository.findByCode(code.trim());
        if (exist != null && (selfId == null || !exist.getId().equals(selfId))) {
            throw BizException.badRequest("角色编码已存在");
        }
    }

    @Override
    public void assertDataScope(int dataScope) {
        if (!DATA_SCOPES.contains(dataScope)) {
            throw BizException.badRequest("data_scope 无效");
        }
    }

    @Override
    public boolean isCustomScope(Integer dataScope) {
        return dataScope != null && dataScope == SCOPE_CUSTOM;
    }

    @Override
    public void assertResourceIdsPresent(List<Long> resourceIds) {
        if (resourceIds == null || resourceIds.isEmpty()) {
            throw BizException.badRequest("resource_ids 不能为空");
        }
    }

    @Override
    public void assertCanMutateRole(RoleEntity role, boolean operatorIsSuper, String newCode) {
        if (role == null) {
            throw BizException.of(404, "角色不存在");
        }
        boolean protectedNow = CODE_SUPER_ADMIN.equals(role.getCode());
        boolean protectedNew = StrUtil.isNotBlank(newCode) && CODE_SUPER_ADMIN.equals(newCode);
        if (!protectedNow && !protectedNew) {
            return;
        }
        if (!operatorIsSuper) {
            throw BizException.forbidden("无权变更保护角色");
        }
        if (StrUtil.isNotBlank(newCode) && !newCode.equals(role.getCode()) && protectedNow) {
            throw BizException.forbidden("保护角色编码不可修改");
        }
    }

    @Override
    public void assertCanMutateRoles(List<RoleEntity> roles, boolean operatorIsSuper) {
        if (roles == null || roles.isEmpty()) {
            return;
        }
        for (RoleEntity role : roles) {
            assertCanMutateRole(role, operatorIsSuper, "");
        }
    }

    @Override
    public void assertCanAssignProtectedRoles(List<RoleEntity> roles, boolean operatorIsSuper) {
        if (roles == null || roles.isEmpty()) {
            return;
        }
        for (RoleEntity role : roles) {
            if (CODE_SUPER_ADMIN.equals(role.getCode()) && !operatorIsSuper) {
                throw BizException.forbidden("无权分配保护角色");
            }
        }
    }
}
