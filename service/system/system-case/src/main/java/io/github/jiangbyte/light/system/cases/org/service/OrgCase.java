package io.github.jiangbyte.light.system.cases.org.service;

import io.github.jiangbyte.light.system.domain.org.model.entity.OrgEntity;
import io.github.jiangbyte.light.system.domain.org.service.IOrgService;
import io.github.jiangbyte.light.types.page.PageResult;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 组织管理用例：直接委托领域服务。
 */
@Service
@RequiredArgsConstructor
public class OrgCase implements IOrgCase {

    private final IOrgService orgService;

    @Override
    public OrgEntity create(
            Long parentId, String name, String code, Integer sort, Integer status) {
        return orgService.create(parentId, name, code, sort, status);
    }

    @Override
    public void delete(List<Long> ids) {
        orgService.delete(ids);
    }

    @Override
    public OrgEntity detail(Long id) {
        return orgService.detail(id);
    }

    @Override
    public PageResult<OrgEntity> page(
            Long page, Long pageSize, String name, String code, Integer status) {
        return orgService.page(page, pageSize, name, code, status);
    }

    @Override
    public List<OrgEntity> tree(String name, String code, Integer status) {
        return orgService.tree(name, code, status);
    }

    @Override
    public void update(
            Long id,
            Long parentId,
            String name,
            String code,
            Integer sort,
            Integer status) {
        orgService.update(id, parentId, name, code, sort, status);
    }
}