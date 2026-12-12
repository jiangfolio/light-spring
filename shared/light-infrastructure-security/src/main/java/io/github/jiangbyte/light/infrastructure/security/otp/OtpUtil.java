package io.github.jiangbyte.light.infrastructure.security.otp;

import java.security.SecureRandom;
import java.util.Locale;

/**
 * OTP 纯工具（对齐 gozero common/otp 的 NormalizeEmail/ValidEmail/NormalizeChannel/randomDigits）。
 */
public final class OtpUtil {

    private static final SecureRandom RANDOM = new SecureRandom();

    private OtpUtil() {
    }

    /**
     * 生成 n 位纯数字验证码（SecureRandom）。
     */
    public static String randomDigits(int n) {
        StringBuilder sb = new StringBuilder(Math.max(n, 0));
        for (int i = 0; i < n; i++) {
            sb.append((char) ('0' + RANDOM.nextInt(10)));
        }
        return sb.toString();
    }

    /**
     * 规范化邮箱：去空白、转小写。
     */
    public static String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * 规范化通道：空串默认 email。
     */
    public static String normalizeChannel(String channel) {
        String ch = channel == null ? "" : channel.trim().toLowerCase(Locale.ROOT);
        return ch.isEmpty() ? "email" : ch;
    }

    /**
     * 简易邮箱格式校验（对齐 gozero ValidEmail）。
     */
    public static boolean validEmail(String email) {
        String e = normalizeEmail(email);
        if (e.isEmpty() || e.length() > 128) {
            return false;
        }
        int at = e.lastIndexOf('@');
        if (at <= 0 || at == e.length() - 1) {
            return false;
        }
        return !e.substring(0, at).contains(" ") && e.substring(at + 1).contains(".");
    }
}
