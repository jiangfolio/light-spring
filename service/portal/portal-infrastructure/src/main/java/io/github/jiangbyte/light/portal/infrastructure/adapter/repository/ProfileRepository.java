package io.github.jiangbyte.light.portal.infrastructure.adapter.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.github.jiangbyte.light.portal.domain.profile.adapter.repository.IProfileRepository;
import io.github.jiangbyte.light.portal.domain.profile.model.entity.ProfileAvatarFileEntity;
import io.github.jiangbyte.light.portal.domain.profile.model.entity.ProfileEntity;
import io.github.jiangbyte.light.portal.infrastructure.convert.ProfilePoConvert;
import io.github.jiangbyte.light.portal.infrastructure.dao.biz.user.BizUserMapper;
import io.github.jiangbyte.light.portal.infrastructure.dao.biz.user.po.BizUser;
import io.github.jiangbyte.light.portal.infrastructure.dao.file.BizFileMapper;
import io.github.jiangbyte.light.portal.infrastructure.dao.file.po.BizFile;

import java.time.LocalDateTime;
import java.util.Optional;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 个人中心仓储实现。
 */
@Repository
@RequiredArgsConstructor
public class ProfileRepository implements IProfileRepository {

    private final BizUserMapper bizUserMapper;
    private final BizFileMapper bizFileMapper;
    private final ProfilePoConvert convert;

    @Override
    public Optional<ProfileEntity> findById(long userId) {
        return Optional.ofNullable(bizUserMapper.selectById(userId)).map(convert::toEntity);
    }

    @Override
    public Optional<ProfileAvatarFileEntity> findAvatarFileByObjectKey(String objectKey) {
        BizFile row =
                bizFileMapper.selectOne(
                        new LambdaQueryWrapper<BizFile>()
                                .eq(BizFile::getObjectKey, objectKey)
                                .last("LIMIT 1"));
        return Optional.ofNullable(row).map(convert::toAvatarFileEntity);
    }

    @Override
    public void updateNickname(long userId, String nickname) {
        BizUser upd = new BizUser();
        upd.setId(userId);
        upd.setNickname(nickname);
        upd.setUpdatedBy(userId);
        upd.setUpdatedAt(LocalDateTime.now());
        bizUserMapper.updateById(upd);
    }

    @Override
    public void updateAvatar(long userId, String avatar) {
        BizUser upd = new BizUser();
        upd.setId(userId);
        upd.setAvatar(avatar);
        upd.setUpdatedBy(userId);
        upd.setUpdatedAt(LocalDateTime.now());
        bizUserMapper.updateById(upd);
    }

    @Override
    public void deleteAvatarFile(long fileId) {
        bizFileMapper.deleteById(fileId);
    }
}
