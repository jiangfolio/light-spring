package io.github.jiangbyte.light.portal.domain.profile.service;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.portal.domain.profile.adapter.repository.IProfileRepository;
import io.github.jiangbyte.light.portal.domain.profile.model.entity.ProfileAvatarFileEntity;
import io.github.jiangbyte.light.portal.domain.profile.model.entity.ProfileEntity;
import io.github.jiangbyte.light.portal.domain.shared.adapter.port.IAuditPort;
import io.github.jiangbyte.light.portal.domain.shared.adapter.port.ICurrentUserPort;
import io.github.jiangbyte.light.types.exception.BizException;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 个人中心领域服务实现：昵称规则、当前用户资料用例与头像规则校验。
 */
@Service
@RequiredArgsConstructor
public class ProfileService implements IProfileService {

    /**
     * 昵称长度上限（码点，对齐 gozero 64 runes）
     */
    private static final int NICKNAME_MAX = 64;

    /**
     * 门户头像对象键前缀
     */
    private static final String BIZ_PREFIX = "biz/";

    private final IProfileRepository repository;
    private final ICurrentUserPort currentUser;
    private final IAuditPort audit;

    @Override
    public ProfileEntity me() {
        return repository
                .findById(currentUser.userId())
                .orElseThrow(() -> BizException.of(404, "用户不存在"));
    }

    @Override
    public void update(String nicknameRaw) {
        // 1. 昵称必填、去空白并按码点校验长度
        String nickname = requireNickname(nicknameRaw);
        long uid = currentUser.userId();
        // 2. 当前用户必须存在
        ProfileEntity user =
                repository.findById(uid).orElseThrow(() -> BizException.of(404, "用户不存在"));
        // 3. 未变化短路
        if (nickname.equals(StrUtil.trimToEmpty(user.getNickname()))) {
            return;
        }
        // 4. 主键条件更新昵称（写 updated_by，避免留旧操作人）
        repository.updateNickname(uid, nickname);
        // 5. 审计摘要
        audit.setSummary("更新昵称");
    }

    @Override
    public String requireNickname(String nickname) {
        String value = StrUtil.trimToEmpty(nickname);
        if (StrUtil.isBlank(value)) {
            throw BizException.badRequest("昵称不能为空");
        }
        if (value.codePointCount(0, value.length()) > NICKNAME_MAX) {
            throw BizException.badRequest("昵称长度不能超过 " + NICKNAME_MAX);
        }
        return value;
    }

    @Override
    public String requireAvatarObjectKey(String normalizedKey) {
        if (!isAvatarObjectKey(normalizedKey)) {
            throw BizException.badRequest("头像 object_key 无效");
        }
        return normalizedKey;
    }

    @Override
    public boolean isAvatarObjectKey(String avatarKey) {
        return StrUtil.isNotBlank(avatarKey) && avatarKey.startsWith(BIZ_PREFIX);
    }

    @Override
    public boolean isAvatarFile(ProfileAvatarFileEntity file) {
        return file != null && "avatar".equals(StrUtil.trimToEmpty(file.getBizType()));
    }

    @Override
    public void checkAvatarOwnership(ProfileAvatarFileEntity file, long userId) {
        if (file == null) {
            throw BizException.badRequest("头像文件不存在，请先上传");
        }
        if (file.getCreatedBy() == null || file.getCreatedBy() != userId) {
            throw BizException.forbidden("无权使用该文件作为头像");
        }
        if (!isAvatarFile(file)) {
            throw BizException.badRequest("请上传 biz_type=avatar 的文件");
        }
    }
}
