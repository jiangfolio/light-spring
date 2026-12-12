package io.github.jiangbyte.light.system.domain.profile.service;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.system.domain.profile.adapter.repository.IProfileRepository;
import io.github.jiangbyte.light.system.domain.profile.model.entity.ProfileEntity;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IAuditPort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.ICurrentUserPort;
import io.github.jiangbyte.light.types.exception.BizException;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 个人中心领域服务实现：昵称归一化、长度校验与当前用户资料用例。
 */
@Service
@RequiredArgsConstructor
public class ProfileService implements IProfileService {

    /**
     * 昵称长度上限（码点，避免 emoji 被按 UTF-16 误判）。
     */
    private static final int NICKNAME_MAX = 64;

    private final IProfileRepository repository;
    private final ICurrentUserPort currentUser;
    private final IAuditPort audit;

    @Override
    public String normalizeNickname(String raw) {
        String nickname = StrUtil.trimToEmpty(raw);
        if (nickname.isEmpty()) {
            throw BizException.badRequest("昵称不能为空");
        }
        if (nickname.codePointCount(0, nickname.length()) > NICKNAME_MAX) {
            throw BizException.badRequest("昵称长度不能超过 " + NICKNAME_MAX);
        }
        return nickname;
    }

    @Override
    public ProfileEntity me() {
        ProfileEntity user = repository.findById(currentUser.userId());
        if (user == null) {
            throw BizException.of(404, "用户不存在");
        }
        return user;
    }

    @Override
    public void update(String nicknameRaw) {
        // 1. 归一化与校验
        String nickname = normalizeNickname(nicknameRaw);
        long uid = currentUser.userId();
        // 2. 当前用户必须存在
        ProfileEntity user = repository.findById(uid);
        if (user == null) {
            throw BizException.of(404, "用户不存在");
        }
        // 3. 未变化短路
        if (nickname.equals(StrUtil.trimToEmpty(user.getNickname()))) {
            return;
        }
        // 4. 列级更新昵称
        repository.updateNickname(uid, nickname, uid);
        audit.setSummary("更新昵称");
    }
}
