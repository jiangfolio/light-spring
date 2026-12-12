package io.github.jiangbyte.light.system.domain.biz.user.service;

/**
 * 门户用户领域服务：纯业务规则与不变量。
 */
public interface IBizUserService {

    /** 用户名格式校验。 */
    void validateUsername(String username);

    /** 用户名唯一性校验。 */
    void assertUsernameFree(String username);

    /** 密码复杂度策略校验。 */
    void validatePolicy(String plain);

    /** 密码历史防复用：校验并记录被替换的旧哈希。 */
    void checkAndRecordPasswordHistory(long userId, String oldHash, String plain);
}
