package io.github.jiangbyte.light.system.core.support;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.github.jiangbyte.light.common.exception.BizException;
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

  public void validatePolicy(String plain) {
    int minLen = Math.max(appConfig.getInt("auth.password_min_len", 8), 6);
    if (plain == null || plain.length() < minLen) {
      throw BizException.badRequest("密码长度不能少于 " + minLen + " 位");
    }
    if (appConfig.getBool("auth.password_complexity_enabled", true)) {
      boolean lower = plain.matches(".*[a-z].*");
      boolean upper = plain.matches(".*[A-Z].*");
      boolean digit = plain.matches(".*\\d.*");
      boolean special = plain.matches(".*[^A-Za-z0-9].*");
      if (!(lower && upper && digit && special)) {
        throw BizException.badRequest("密码需包含大小写字母、数字与特殊字符");
      }
    }
  }

  public void checkSysHistoryAndSave(long userId, String oldHash, String newPlain) {
    List<String> candidates = new ArrayList<>();
    if (StrUtil.isNotBlank(oldHash)) candidates.add(oldHash);
    int historyCount = Math.max(appConfig.getInt("auth.password_history_count", 5), 0);
    if (historyCount > 0) {
      List<SysPasswordHistory> rows =
          sysHistoryMapper.selectList(
              new LambdaQueryWrapper<SysPasswordHistory>()
                  .eq(SysPasswordHistory::getUserId, userId)
                  .orderByDesc(SysPasswordHistory::getId)
                  .last("LIMIT " + historyCount));
      rows.forEach(r -> candidates.add(r.getPasswordHash()));
    }
    for (String hash : candidates) {
      if (matches(hash, newPlain)) throw BizException.badRequest("不能复用近期使用过的密码");
    }
    if (historyCount > 0) {
      SysPasswordHistory history = new SysPasswordHistory();
      history.setUserId(userId);
      history.setPasswordHash(hash(newPlain));
      sysHistoryMapper.insert(history);
    }
  }

  public SysUser loadSysUser(long userId) {
    return userMapper.selectById(userId);
  }
}
