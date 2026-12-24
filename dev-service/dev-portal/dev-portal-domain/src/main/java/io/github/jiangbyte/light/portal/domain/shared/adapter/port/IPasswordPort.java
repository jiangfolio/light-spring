package io.github.jiangbyte.light.portal.domain.shared.adapter.port;

/**
 * 密码能力端口：传输解密、加盐哈希、比对与复杂度策略校验。
 */
public interface IPasswordPort {

    String decrypt(String cipherOrPlain);

    String hash(String plain);

    boolean matches(String passwordHash, String plain);

    void validatePolicy(String plain);
}
