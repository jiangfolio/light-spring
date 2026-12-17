package io.github.jiangbyte.light.system.infrastructure.adapter.repository;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.system.domain.org.adapter.repository.IOrgRepository;
import io.github.jiangbyte.light.system.domain.org.model.entity.OrgEntity;
import io.github.jiangbyte.light.system.infrastructure.dao.org.SysOrgMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.org.po.SysOrg;
import io.github.jiangbyte.light.system.infrastructure.dao.user.SysUserMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.user.po.SysUser;
import io.github.jiangbyte.light.types.page.PageResult;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 组织仓储实现：MyBatis-Plus 落地 + PO↔Entity 转换。
 */
@Repository
@RequiredArgsConstructor
public class OrgRepository implements IOrgRepository {

    private static final int CHUNK = 500;

    private final SysOrgMapper mapper;
    private final SysUserMapper userMapper;

    @Override
    public long save(OrgEntity org) {
        SysOrg po = BeanUtil.toBean(org, SysOrg.class);
        mapper.insert(po);
        return po.getId();
    }

    @Override
    public OrgEntity findById(long id) {
        SysOrg po = mapper.selectById(id);
        return po == null ? null : BeanUtil.toBean(po, OrgEntity.class);
    }

    @Override
    public OrgEntity findByCode(String code) {
        SysOrg po =
                mapper.selectOne(new LambdaQueryWrapper<SysOrg>().eq(SysOrg::getCode, code));
        return po == null ? null : BeanUtil.toBean(po, OrgEntity.class);
    }

    @Override
    public List<OrgEntity> findByIds(List<Long> ids) {
        List<OrgEntity> result = new ArrayList<>();
        for (int i = 0; i < ids.size(); i += CHUNK) {
            mapper.selectByIds(ids.subList(i, Math.min(i + CHUNK, ids.size())))
                    .forEach(po -> result.add(BeanUtil.toBean(po, OrgEntity.class)));
        }
        return result;
    }

    @Override
    public void deleteByIds(List<Long> ids) {
        for (int i = 0; i < ids.size(); i += CHUNK) {
            mapper.deleteByIds(ids.subList(i, Math.min(i + CHUNK, ids.size())));
        }
    }

    @Override
    public Set<Long> findDescendantIds(long rootId) {
        Set<Long> result = new HashSet<>();
        List<Long> frontier = List.of(rootId);
        while (!frontier.isEmpty()) {
            List<Long> next = new ArrayList<>();
            for (int i = 0; i < frontier.size(); i += CHUNK) {
                List<Long> chunk = frontier.subList(i, Math.min(i + CHUNK, frontier.size()));
                mapper.selectList(
                                new LambdaQueryWrapper<SysOrg>()
                                        .select(SysOrg::getId)
                                        .in(SysOrg::getParentId, chunk))
                        .forEach(
                                row -> {
                                    if (result.add(row.getId())) {
                                        next.add(row.getId());
                                    }
                                });
            }
            frontier = next;
        }
        return result;
    }

    @Override
    public boolean existsChildrenByParentIds(List<Long> parentIds) {
        Long count =
                mapper.selectCount(
                        new LambdaQueryWrapper<SysOrg>().in(SysOrg::getParentId, parentIds));
        return count != null && count > 0;
    }

    @Override
    public boolean existsUsersByOrgIds(List<Long> orgIds) {
        Long count =
                userMapper.selectCount(
                        new LambdaQueryWrapper<SysUser>().in(SysUser::getOrgId, orgIds));
        return count != null && count > 0;
    }

    @Override
    public long findUserOrgId(long userId) {
        SysUser user = userMapper.selectById(userId);
        return user == null || user.getOrgId() == null ? 0 : user.getOrgId();
    }

    @Override
    public PageResult<OrgEntity> page(
            long page,
            long pageSize,
            Set<Long> visibleOrgIds,
            String name,
            String code,
            Integer status) {
        LambdaQueryWrapper<SysOrg> wrapper = new LambdaQueryWrapper<>();
        if (visibleOrgIds != null) {
            if (visibleOrgIds.isEmpty()) {
                return PageResult.of(List.of(), page, pageSize, 0);
            }
            wrapper.in(SysOrg::getId, visibleOrgIds);
        }
        wrapper.like(StrUtil.isNotBlank(name), SysOrg::getName, name)
                .eq(StrUtil.isNotBlank(code), SysOrg::getCode, code)
                .eq(status != null, SysOrg::getStatus, status)
                .orderByAsc(SysOrg::getSort)
                .orderByDesc(SysOrg::getCreatedAt);
        Page<SysOrg> result = mapper.selectPage(new Page<>(page, pageSize), wrapper);
        return PageResult.of(
                result.getRecords().stream().map(po -> BeanUtil.toBean(po, OrgEntity.class)).toList(),
                page,
                pageSize,
                result.getTotal());
    }

    @Override
    public List<OrgEntity> list(
            Set<Long> visibleOrgIds, String name, String code, Integer status) {
        LambdaQueryWrapper<SysOrg> wrapper = new LambdaQueryWrapper<>();
        if (visibleOrgIds != null) {
            if (visibleOrgIds.isEmpty()) {
                return List.of();
            }
            wrapper.in(SysOrg::getId, visibleOrgIds);
        }
        wrapper.like(StrUtil.isNotBlank(name), SysOrg::getName, name)
                .eq(StrUtil.isNotBlank(code), SysOrg::getCode, code)
                .eq(status != null, SysOrg::getStatus, status)
                .orderByAsc(SysOrg::getSort)
                .orderByDesc(SysOrg::getCreatedAt);
        return mapper.selectList(wrapper).stream().map(po -> BeanUtil.toBean(po, OrgEntity.class)).toList();
    }

    @Override
    public void updateById(OrgEntity patch) {
        mapper.updateById(BeanUtil.toBean(patch, SysOrg.class));
    }
}
