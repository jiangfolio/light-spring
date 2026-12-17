package io.github.jiangbyte.light.system.cases.resource.service;

import io.github.jiangbyte.light.system.domain.resource.model.entity.ResourceEntity;
import io.github.jiangbyte.light.system.domain.resource.service.IResourceService;
import io.github.jiangbyte.light.types.page.PageResult;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 资源管理用例：直接委托领域服务。
 */
@Service
@RequiredArgsConstructor
public class ResourceCase implements IResourceCase {

    private final IResourceService resourceService;

    @Override
    public long create(ResourceEntity resource) {
        return resourceService.create(resource);
    }

    @Override
    public void update(ResourceEntity patch) {
        resourceService.update(patch);
    }

    @Override
    public void delete(List<Long> ids) {
        resourceService.delete(ids);
    }

    @Override
    public ResourceEntity detail(long id) {
        return resourceService.detail(id);
    }

    @Override
    public List<ResourceEntity> list(Long parentId, String type, String name, Integer status) {
        return resourceService.list(parentId, type, name, status);
    }

    @Override
    public PageResult<ResourceEntity> page(
            long page, long pageSize, String name, String type, Long parentId, Integer status) {
        return resourceService.page(page, pageSize, name, type, parentId, status);
    }

    @Override
    public List<ResourceEntity> tree(String name, String type, Integer status) {
        return resourceService.tree(name, type, status);
    }
}
