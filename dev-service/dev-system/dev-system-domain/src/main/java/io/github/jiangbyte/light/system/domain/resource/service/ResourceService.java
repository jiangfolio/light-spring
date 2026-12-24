package io.github.jiangbyte.light.system.domain.resource.service;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.system.domain.resource.adapter.repository.IResourceRepository;
import io.github.jiangbyte.light.system.domain.resource.model.entity.ResourceEntity;
import io.github.jiangbyte.light.system.domain.resource.enums.ResourceType;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.ICurrentUserPort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IProtectPort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IRbacCachePort;
import io.github.jiangbyte.light.shared.core.exception.BizException;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;
import java.util.regex.Pattern;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 资源领域服务实现：类型枚举、按钮权限码、权限码格式/唯一、父子树形不变量与资源管理用例。
 */
@Service
@RequiredArgsConstructor
public class ResourceService implements IResourceService {

    /** 权限码格式：三段小写，段内多单词用 _。 */
    private static final Pattern PERM_CODE_PATTERN =
            Pattern.compile("^[a-z]+(_[a-z]+)*:[a-z]+(_[a-z]+)*:[a-z]+(_[a-z]+)*$");

    private final IResourceRepository repository;
    private final ICurrentUserPort currentUser;
    private final IProtectPort protectSupport;
    private final IRbacCachePort rbacCache;

    @Override
    public void assertType(String type) {
        if (ResourceType.of(type) == null) {
            throw BizException.badRequest("资源类型仅支持 directory/menu/button");
        }
    }

    @Override
    public void assertButtonPermCode(String type, String permCode) {
        if (ResourceType.BUTTON.code().equals(type) && StrUtil.isBlank(permCode)) {
            throw BizException.badRequest("按钮资源必须指定权限码");
        }
    }

    @Override
    public void assertPermCodeFree(String permCode, Long selfId) {
        if (StrUtil.isBlank(permCode)) {
            return;
        }
        String code = permCode.trim();
        // 1. 三段式格式：{模块}:{资源}:{动作}，段内多单词用 _
        if (!validPermCode(code)) {
            throw BizException.badRequest("权限码格式须为 module:resource:action");
        }
        // 2. 全局唯一（排除自身）
        ResourceEntity exist = repository.findByPermCode(code);
        if (exist != null && (selfId == null || !exist.getId().equals(selfId))) {
            throw BizException.badRequest("权限码已存在");
        }
    }

    @Override
    public void assertParentExists(long parentId) {
        if (parentId > 0 && repository.findById(parentId) == null) {
            throw BizException.badRequest("父资源不存在");
        }
    }

    @Override
    public void assertParentMutable(long id, long parentId) {
        if (parentId == id) {
            throw BizException.badRequest("父资源不能是自身");
        }
        if (parentId <= 0) {
            return;
        }
        if (repository.findDescendantIds(id).contains(parentId)) {
            throw BizException.badRequest("父资源不能是自身的子节点");
        }
        assertParentExists(parentId);
    }

    @Override
    public void assertDeletable(List<Long> ids) {
        if (repository.existsChildrenByParentIds(ids)) {
            throw BizException.badRequest("资源存在子节点，无法删除");
        }
    }

    @Override
    public long create(ResourceEntity resource) {
        // 1. 校验类型；按钮必须带权限码
        String type = StrUtil.trim(resource.getType());
        assertType(type);
        assertButtonPermCode(type, resource.getPermCode());
        // 2. 校验父资源存在（0 为根）
        long parentId = resource.getParentId() == null ? 0 : resource.getParentId();
        assertParentExists(parentId);
        // 3. 校验权限码格式与唯一（空码跳过，DB 允许多 NULL）
        assertPermCodeFree(resource.getPermCode(), null);
        // 3.1 非超管只能写入自己已持有的权限码
        long operator = currentUser.userId();
        protectSupport.assertCanSetPermCode(operator, resource.getPermCode());
        // 4. 归一化并落库
        resource.setParentId(parentId);
        resource.setName(StrUtil.trim(resource.getName()));
        resource.setType(type);
        resource.setPermCode(StrUtil.blankToDefault(resource.getPermCode(), null));
        resource.setCreatedBy(operator);
        resource.setUpdatedBy(operator);
        return repository.save(resource);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(List<Long> ids) {
        // 1. 校验存在性
        if (ids.isEmpty()) {
            throw BizException.badRequest("缺少 ids");
        }
        List<ResourceEntity> resources = repository.findByIds(ids);
        if (resources.size() != ids.size()) {
            throw BizException.badRequest("资源不存在");
        }
        // 1.1 非超管只能删改自己角色资源树内的资源
        protectSupport.assertCanMutateResources(currentUser.userId(), ids);
        // 2. 存在子节点则拒绝
        assertDeletable(ids);
        // 3. 级联清理角色绑定后删除资源；删除前失效受影响用户的 RBAC 缓存
        for (Long rid : ids) {
            rbacCache.invalidateUsersOfResource(rid);
        }
        repository.deleteRoleBindingsByResourceIds(ids);
        repository.deleteByIds(ids);
    }

    @Override
    public ResourceEntity detail(long id) {
        // 1. 取资源
        ResourceEntity res = repository.findById(id);
        if (res == null) {
            throw BizException.badRequest("资源不存在");
        }
        return res;
    }

    @Override
    public List<ResourceEntity> list(
            Long parentId, String type, String name, Integer status) {
        return repository.list(parentId, type, name, status);
    }

    @Override
    public Page<ResourceEntity> page(
            Page<?> page, String name, String type, Long parentId, Integer status) {
        return repository.page(page, name, type, parentId, status);
    }

    @Override
    public List<ResourceEntity> tree(String name, String type, Integer status) {
        // 1. 一次性拉取过滤后的目录/菜单/按钮（树形组装由入站适配层完成）
        return repository.findTree(name, StrUtil.trim(type), status);
    }

    @Override
    public void update(ResourceEntity patch) {
        // 1. 存在性校验
        long id = patch.getId();
        ResourceEntity exist = repository.findById(id);
        if (exist == null) {
            throw BizException.badRequest("资源不存在");
        }
        // 2. 类型与权限码校验
        if (StrUtil.isNotBlank(patch.getType())) {
            assertType(patch.getType().trim());
        }
        if (StrUtil.isNotBlank(patch.getPermCode())) {
            assertPermCodeFree(patch.getPermCode(), id);
        }
        // 2.0 更新后若为按钮，必须有权限码
        String finalType =
                StrUtil.isNotBlank(patch.getType()) ? patch.getType().trim() : exist.getType();
        String finalPerm =
                StrUtil.isNotBlank(patch.getPermCode())
                        ? patch.getPermCode().trim()
                        : exist.getPermCode();
        assertButtonPermCode(finalType, finalPerm);
        // 2.1 非超管只能删改自有资源、只能写入自己已持有的权限码
        long operator = currentUser.userId();
        protectSupport.assertCanMutateResources(operator, List.of(id));
        protectSupport.assertCanSetPermCode(operator, patch.getPermCode());
        // 3. 父级调整：不能为自身，且不能落入自己的子树
        if (patch.getParentId() != null) {
            assertParentMutable(id, patch.getParentId());
        }
        // 4. 按需更新
        patch.setPermCode(
                StrUtil.isBlank(patch.getPermCode()) ? null : patch.getPermCode().trim());
        patch.setUpdatedBy(operator);
        repository.updateById(patch);
        // 资源权限码变更后失效绑定角色持有的用户缓存
        rbacCache.invalidateUsersOfResource(id);
    }

    /**
     * 校验权限码是否符合三段式格式。
     */
    private static boolean validPermCode(String code) {
        return code != null && PERM_CODE_PATTERN.matcher(code.trim()).matches();
    }
}
