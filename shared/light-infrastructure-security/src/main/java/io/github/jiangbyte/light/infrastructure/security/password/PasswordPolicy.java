package io.github.jiangbyte.light.infrastructure.security.password;

import io.github.jiangbyte.light.types.exception.BizException;

import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * 密码复杂度策略（纯算法，供 system/portal 共用；对齐 gozero common/password.ValidateComplexity）。
 *
 * <p>规则：禁中文、禁高频弱口令、最小长度（配置 &lt;=0 回退 8）、可选复杂度（大小写+数字+特殊字符）。
 */
public final class PasswordPolicy {

    /**
     * 高频弱口令（小写比对），命中即拒绝。
     */
    private static final Set<String> WEAK_PASSWORDS =
            Set.of(
                    "123456",
                    "12345678",
                    "123456789",
                    "password",
                    "password1",
                    "admin123",
                    "admin@123",
                    "qwerty",
                    "abc123",
                    "111111",
                    "000000",
                    "666666",
                    "888888",
                    "1qaz2wsx",
                    "admin",
                    "passw0rd",
                    "p@ssw0rd",
                    "letmein",
                    "welcome",
                    "iloveyou");

    /**
     * 汉字检测（密码禁止包含中文）。
     */
    private static final Pattern HAN_RE = Pattern.compile("\\p{IsHan}");

    private PasswordPolicy() {
    }

    /**
     * 校验明文密码。
     *
     * @param plain             明文
     * @param minLen            最小长度（&lt;=0 回退 8）
     * @param complexityEnabled 是否要求复杂度
     */
    public static void validate(String plain, int minLen, boolean complexityEnabled) {
        // 1. 禁止中文
        if (plain != null && HAN_RE.matcher(plain).find()) {
            throw BizException.badRequest("密码不能包含中文");
        }
        // 2. 弱口令字典
        if (plain != null && WEAK_PASSWORDS.contains(plain.trim().toLowerCase(Locale.ROOT))) {
            throw BizException.badRequest("密码过于简单，请更换");
        }
        // 3. 最小长度（配置 <=0 回退 8）
        if (minLen <= 0) {
            minLen = 8;
        }
        if (plain == null || plain.length() < minLen) {
            throw BizException.badRequest("密码长度不能少于 " + minLen + " 位");
        }
        // 4. 复杂度：大小写 + 数字 + 特殊字符
        if (complexityEnabled && !isComplex(plain)) {
            throw BizException.badRequest("密码须包含大小写字母、数字和特殊字符");
        }
    }

    /**
     * 是否满足大小写 + 数字 + 特殊字符四类字符要求。
     */
    private static boolean isComplex(String plain) {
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
