package io.github.jiangbyte.light.system.infrastructure.adapter.repository.org;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.shared.core.util.SafeIn;
import io.github.jiangbyte.light.system.domain.org.adapter.repository.IOrgRepository;
import io.github.jiangbyte.light.system.domain.org.model.entity.OrgEntity;
import io.github.jiangbyte.light.system.infrastructure.dao.org.SysOrgMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.org.po.SysOrg;
import io.github.jiangbyte.light.system.infrastructure.dao.user.SysUserMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.user.po.SysUser;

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
        return SafeIn.query(ids, chunk -> mapper.selectByIds(chunk).stream()
                .map(po -> BeanUtil.toBean(po, OrgEntity.class))
                .toList());
    }

    @Override
    public void deleteByIds(List<Long> ids) {
        SafeIn.forEach(ids, mapper::deleteByIds);
    }

    @Override
    public Set<Long> findDescendantIds(long rootId) {
        Set<Long> result = new HashSet<>();
        List<Long> frontier = List.of(rootId);
        while (!frontier.isEmpty()) {
            List<Long> next = new ArrayList<>();
            SafeIn.query(
                            frontier,
                            chunk ->
                                    mapper.selectList(
                                            new LambdaQueryWrapper<SysOrg>()
                                                    .select(SysOrg::getId)
                                                    .in(SysOrg::getParentId, chunk)))
                    .forEach(
                            row -> {
                                if (result.add(row.getId())) {
                                    next.add(row.getId());
                                }
                            });
            frontier = next;
        }
        return result;
    }

    @Override
    public boolean existsChildrenByParentIds(List<Long> parentIds) {
        return SafeIn.count(
                        parentIds,
                        chunk -> {
                            Long n =
                                    mapper.selectCount(
                                            new LambdaQueryWrapper<SysOrg>()
                                                    .in(SysOrg::getParentId, chunk));
                            return n == null ? 0L : n;
                        })
                > 0;
    }

    @Override
    public boolean existsUsersByOrgIds(List<Long> orgIds) {
        return SafeIn.count(
                        orgIds,
                        chunk -> {
                            Long n =
                                    userMapper.selectCount(
                                            new LambdaQueryWrapper<SysUser>().in(SysUser::getOrgId, chunk));
                            return n == null ? 0L : n;
                        })
                > 0;
    }

    @Override
    public long findUserOrgId(long userId) {
        SysUser user = userMapper.selectById(userId);
        return user == null || user.getOrgId() == null ? 0 : user.getOrgId();
    }

    @Override
    public Page<OrgEntity> page(
            Page<?> page,
            Set<Long> visibleOrgIds,
            String name,
            String code,
            Integer status) {
        LambdaQueryWrapper<SysOrg> wrapper = new LambdaQueryWrapper<>();
        if (visibleOrgIds != null) {
            if (visibleOrgIds.isEmpty()) {
                return new Page<>(page.getCurrent(), page.getSize(), 0);
            }
            SafeIn.apply(wrapper, SysOrg::getId, visibleOrgIds);
        }
        wrapper.like(StrUtil.isNotBlank(name), SysOrg::getName, name)
                .eq(StrUtil.isNotBlank(code), SysOrg::getCode, code)
                .eq(status != null, SysOrg::getStatus, status)
                .orderByAsc(SysOrg::getSort)
                .orderByDesc(SysOrg::getCreatedAt);
        Page<SysOrg> result =
                mapper.selectPage(new Page<>(page.getCurrent(), page.getSize()), wrapper);
        Page target = BeanUtil.toBean(result, Page.class);
        target.setRecords(result.getRecords().stream().map(po -> BeanUtil.toBean(po, OrgEntity.class)).toList());
        return target;
    }

    @Override
    public List<OrgEntity> list(
            Set<Long> visibleOrgIds, String name, String code, Integer status) {
        LambdaQueryWrapper<SysOrg> wrapper = new LambdaQueryWrapper<>();
        if (visibleOrgIds != null) {
            if (visibleOrgIds.isEmpty()) {
                return List.of();
            }
            SafeIn.apply(wrapper, SysOrg::getId, visibleOrgIds);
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
