package io.github.jiangbyte.light.system.domain.biz.user.service;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.system.domain.biz.user.adapter.repository.IBizUserRepository;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IAppConfigPort;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.IPasswordPort;
import io.github.jiangbyte.light.types.exception.BizException;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 门户用户领域服务实现：用户名规则、密码策略、密码历史防复用。
 */
@Service
@RequiredArgsConstructor
public class BizUserService implements IBizUserService {

    /**
     * 用户名规则：3~32 位字母数字下划线（对齐 gozero ValidateUsername）。
     */
    private static final Pattern USERNAME_RE = Pattern.compile("^[a-zA-Z0-9_]{3,32}$");

    private final IBizUserRepository repository;
    private final IPasswordPort passwordPort;
    private final IAppConfigPort appConfig;

    @Override
    public void validateUsername(String username) {
        if (StrUtil.isBlank(username) || !USERNAME_RE.matcher(username).matches()) {
            throw BizException.badRequest("用户名仅支持字母、数字和下划线，长度 3～32");
        }
    }

    @Override
    public void assertUsernameFree(String username) {
        if (repository.findByUsername(username) != null) {
            throw BizException.badRequest("用户名已存在");
        }
    }

    @Override
    public void validatePolicy(String plain) {
        passwordPort.validatePolicy(plain);
    }

    @Override
    public void checkAndRecordPasswordHistory(long userId, String oldHash, String plain) {
        // 1. 候选哈希：当前密码 + 最近 N 条历史
        List<String> candidates = new ArrayList<>();
        if (StrUtil.isNotBlank(oldHash)) {
            candidates.add(oldHash);
        }
        int historyCount = Math.max(appConfig.getInt("auth.password_history_count", 5), 0);
        if (historyCount > 0) {
            candidates.addAll(repository.recentPasswordHashes(userId, historyCount));
        }
        // 2. 逐条比对，命中即拒绝
        for (String candidate : candidates) {
            if (passwordPort.matches(candidate, plain)) {
                throw BizException.badRequest("不能复用近期使用过的密码");
            }
        }
        // 3. 落一条历史：记录被替换的「旧」哈希，无旧密码时不写
        if (historyCount > 0 && StrUtil.isNotBlank(oldHash)) {
            repository.savePasswordHistory(userId, oldHash);
            repository.trimPasswordHistory(userId, historyCount);
        }
    }
}
