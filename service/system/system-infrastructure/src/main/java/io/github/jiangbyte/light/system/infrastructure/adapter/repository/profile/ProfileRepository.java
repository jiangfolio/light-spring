package io.github.jiangbyte.light.system.infrastructure.adapter.repository.profile;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.system.domain.profile.adapter.repository.IProfileRepository;
import io.github.jiangbyte.light.system.domain.profile.model.entity.ProfileEntity;
import io.github.jiangbyte.light.system.infrastructure.dao.org.SysOrgMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.org.po.SysOrg;
import io.github.jiangbyte.light.system.infrastructure.dao.user.SysUserMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.user.po.SysUser;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 个人中心仓储实现：查询用户表并补齐组织名；昵称列级更新。
 */
@Repository
@RequiredArgsConstructor
public class ProfileRepository implements IProfileRepository {

    private final SysUserMapper userMapper;
    private final SysOrgMapper orgMapper;

    @Override
    public ProfileEntity findById(long id) {
        SysUser po = userMapper.selectById(id);
        if (po == null) {
            return null;
        }
        ProfileEntity entity = BeanUtil.toBean(po, ProfileEntity.class);
        entity.setOrgName(resolveOrgName(entity.getOrgId()));
        return entity;
    }

    @Override
    public void updateNickname(long id, String nickname, long operator) {
        SysUser patch = new SysUser();
        patch.setId(id);
        patch.setNickname(nickname);
        patch.setUpdatedBy(operator);
        userMapper.updateById(patch);
    }

    /**
     * 组织名兜底空串（组织可能已被清理）。
     */
    private String resolveOrgName(Long orgId) {
        if (orgId == null || orgId <= 0) {
            return "";
        }
        SysOrg org = orgMapper.selectById(orgId);
        return org == null ? "" : StrUtil.blankToDefault(org.getName(), "");
    }
}
