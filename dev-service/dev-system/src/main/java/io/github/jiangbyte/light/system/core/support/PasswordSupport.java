package io.github.jiangbyte.light.system.core.support;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.core.exception.BizException;
import io.github.jiangbyte.light.common.core.util.SafeIn;
import io.github.jiangbyte.light.system.modular.user.entity.SysPasswordHistory;
import io.github.jiangbyte.light.system.modular.user.entity.SysUser;
import io.github.jiangbyte.light.system.modular.user.mapper.SysPasswordHistoryMapper;
import io.github.jiangbyte.light.system.modular.user.mapper.SysUserMapper;

import java.util.ArrayList;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class PasswordSupport {
    private final SysUserMapper userMapper;
    private final SysPasswordHistoryMapper sysHistoryMapper;
    private final AppConfigSupport appConfig;

    public String hash(String plain) {
        return BCrypt.hashpw(plain, BCrypt.gensalt());
    }

    public boolean matches(String passwordHash, String plain) {
        return StrUtil.isNotBlank(passwordHash) && BCrypt.checkpw(plain, passwordHash);
    }

    /**
     * 密码策略校验：委托 common 纯算法（禁止中文/弱口令/最小长度/复杂度），配置在此读取。
     */
    public void validatePolicy(String plain) {
        int minLen = appConfig.getInt("auth.password_min_len", 8);
        boolean complexityEnabled = appConfig.getBool("auth.password_complexity_enabled", true);
        io.github.jiangbyte.light.common.core.password.PasswordPolicy.validate(
                plain, minLen, complexityEnabled);
    }

    public void checkSysHistoryAndSave(long userId, String oldHash, String newPlain) {
        List<String> candidates = new ArrayList<>();
        if (StrUtil.isNotBlank(oldHash)) candidates.add(oldHash);
        int historyCount = Math.max(appConfig.getInt("auth.password_history_count", 5), 0);
        if (historyCount > 0) {
            List<SysPasswordHistory> rows =
                    sysHistoryMapper
                            .selectPage(
                                    new Page<>(1, historyCount, false),
                                    new LambdaQueryWrapper<SysPasswordHistory>()
                                            .eq(SysPasswordHistory::getUserId, userId)
                                            .orderByDesc(SysPasswordHistory::getId))
                            .getRecords();
            rows.forEach(r -> candidates.add(r.getPasswordHash()));
        }
        for (String hash : candidates) {
            if (matches(hash, newPlain)) throw BizException.badRequest("不能复用近期使用过的密码");
        }
        // 记录被替换的「旧」密码哈希；
        // 新建用户无旧密码时（oldHash 为空）不写历史。
        if (historyCount > 0 && StrUtil.isNotBlank(oldHash)) {
            SysPasswordHistory history = new SysPasswordHistory();
            history.setUserId(userId);
            history.setPasswordHash(oldHash);
            sysHistoryMapper.insert(history);
            // 只保留最近 historyCount 条
            trimHistory(userId, historyCount);
        }
    }

    /**
     * 裁剪历史到最近 keep 条，删除更旧记录。
     */
    private void trimHistory(long userId, int keep) {
        List<SysPasswordHistory> newest =
                sysHistoryMapper
                        .selectPage(
                                new Page<>(1, keep, false),
                                new LambdaQueryWrapper<SysPasswordHistory>()
                                        .select(SysPasswordHistory::getId)
                                        .eq(SysPasswordHistory::getUserId, userId)
                                        .orderByDesc(SysPasswordHistory::getId))
                        .getRecords();
        if (newest.isEmpty()) {
            return;
        }
        List<Long> keepIds = newest.stream().map(SysPasswordHistory::getId).toList();
        LambdaQueryWrapper<SysPasswordHistory> wrapper =
                new LambdaQueryWrapper<SysPasswordHistory>().eq(SysPasswordHistory::getUserId, userId);
        SafeIn.applyNotIn(wrapper, SysPasswordHistory::getId, keepIds);
        sysHistoryMapper.delete(wrapper);
    }

    public SysUser loadSysUser(long userId) {
        return userMapper.selectById(userId);
    }
}
