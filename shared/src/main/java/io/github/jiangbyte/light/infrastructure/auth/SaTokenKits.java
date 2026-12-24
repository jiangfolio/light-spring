package io.github.jiangbyte.light.infrastructure.auth;

import cn.dev33.satoken.SaManager;
import cn.dev33.satoken.stp.StpLogic;
import io.github.jiangbyte.light.types.auth.LoginTypes;

/**
 * Sa-Token 多账号 Kit：system / portal 各自独立 {@link StpLogic}，互不污染默认 StpUtil。
 *
 * <p>各端在启动时调用 {@link CurrentUser#useKit} 指定本端 kit；注解鉴权通过 {@code type} 指向对应类型。 禁止再用 {@code
 * StpUtil.setStpLogic} 覆盖全局默认逻辑。
 */
public final class SaTokenKits {

    /**
     * 管理端（system）登录逻辑。
     */
    public static final StpLogic SYSTEM = new StpLogic(LoginTypes.SYSTEM);

    /**
     * 门户端（portal）登录逻辑。
     */
    public static final StpLogic PORTAL = new StpLogic(LoginTypes.PORTAL);

    static {
        // 注册进 SaManager，供 @SaCheckLogin(type=...) / @SaCheckPermission(type=...) 按类型解析
        SaManager.putStpLogic(SYSTEM);
        SaManager.putStpLogic(PORTAL);
    }

    private SaTokenKits() {
    }
}
