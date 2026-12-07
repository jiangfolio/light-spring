package io.github.jiangbyte.light.portal.modular.auth.service;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.portal.modular.config.model.SysConfigReader;
import java.util.regex.Pattern;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** 密码策略校验：长度、复杂度、禁用中文；策略值来自 sys_config 公开键。 注册、改密、找回重置共用同一套规则。 */
@Service
@RequiredArgsConstructor
public class PasswordPolicyService {

  /** 汉字检测（密码禁止包含中文） */
  private static final Pattern HAN_RE = Pattern.compile("\\p{IsHan}");

  /** 密码长度上限（BCrypt 有效输入 72 字节，取 64 字符防御超长口令） */
  private static final int MAX_LEN = 64;

  /** 密码最小长度配置键 */
  private static final String KEY_MIN_LEN = "auth.password_min_len";

  /** 复杂度开关配置键 */
  private static final String KEY_COMPLEXITY = "auth.password_complexity_enabled";

  private final SysConfigReader sysConfigReader;

  /** 校验明文新密码，不合法直接抛业务异常。 */
  public void validate(String plain) {
    // 1. 非空与最小长度（auth.password_min_len，默认 8）
    if (StrUtil.isBlank(plain)) {
      throw BizException.badRequest("密码不能为空");
    }
    int minLen = sysConfigReader.intValue(KEY_MIN_LEN, 8);
    if (minLen <= 0) {
      minLen = 8;
    }
    if (plain.length() < minLen) {
      throw BizException.badRequest("密码长度至少 " + minLen + " 位");
    }
    // 2. 长度上限，避免 BCrypt 截断与超长请求体
    if (plain.length() > MAX_LEN) {
      throw BizException.badRequest("密码长度不能超过 " + MAX_LEN + " 位");
    }
    // 3. 禁止中文
    if (HAN_RE.matcher(plain).find()) {
      throw BizException.badRequest("密码不能包含中文");
    }
    // 4. 复杂度（auth.password_complexity_enabled，默认开启）：须同时含大小写字母、数字和特殊字符
    if (sysConfigReader.boolValue(KEY_COMPLEXITY, true) && !isComplex(plain)) {
      throw BizException.badRequest("密码须包含大小写字母、数字和特殊字符");
    }
  }

  /** 是否满足大小写 + 数字 + 特殊字符四类字符要求。 */
  private boolean isComplex(String plain) {
    boolean upper = false;
    boolean lower = false;
    boolean digit = false;
    boolean special = false;
    for (int i = 0; i < plain.length(); i++) {
      char ch = plain.charAt(i);
      if (ch >= 'A' && ch <= 'Z') {
        upper = true;
      } else if (ch >= 'a' && ch <= 'z') {
        lower = true;
      } else if (ch >= '0' && ch <= '9') {
        digit = true;
      } else {
        special = true;
      }
    }
    return upper && lower && digit && special;
  }
}
