package io.github.jiangbyte.light.system.domain.shared.adapter.port;

/**
 * 密码能力端口：传输解密、加盐哈希、比对与复杂度策略校验。
 */
public interface IPasswordPort {

    /** 解密前端密文（非密文形态按明文返回）。 */
    String decrypt(String cipherOrPlain);

    /** 明文加盐哈希。 */
    String hash(String plain);

    /** 校验明文与哈希是否匹配。 */
    boolean matches(String passwordHash, String plain);

    /** 按当前配置校验密码复杂度策略。 */
    void validatePolicy(String plain);
}
