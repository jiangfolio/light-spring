package io.github.jiangbyte.light.portal.config;

import io.github.jiangbyte.light.shared.core.LoginTypes;
import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.session.SaSession;
import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.shared.config.AppSecurityProperties;
import io.github.jiangbyte.light.shared.core.CurrentUser;
import io.github.jiangbyte.light.shared.core.SaTokenKits;
import io.github.jiangbyte.light.shared.core.exception.BizException;
import io.github.jiangbyte.light.portal.trigger.interceptor.RateLimitInterceptor;
import io.github.jiangbyte.light.portal.infrastructure.dao.biz.user.po.BizUser;
import io.github.jiangbyte.light.portal.infrastructure.dao.biz.user.BizUserMapper;
import io.github.jiangbyte.light.portal.infrastructure.support.SysConfigReader;
import jakarta.annotation.PostConstruct;

import java.time.LocalDateTime;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Sa-Token 门面配置： 1. 将默认登录类型切换为 portal（LoginTypes.PORTAL），会话键与 system 端天然隔离； 2. 注册 SaInterceptor
 * 激活 @SaCheckLogin(type = LoginTypes.PORTAL) / @SaIgnore 注解鉴权，并对已登录请求逐请求复检状态/锁定/强制改密/IP-UA 绑定； 3. 注册公开接口 IP
 * 周期限流。
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class SaTokenWebConfig implements WebMvcConfigurer {

    /**
     * 强制改密状态下仍放行的路径后缀（改密与登出）。
     */
    private static final String[] MUST_CHANGE_ALLOWED_SUFFIXES = {
            "/auth/password/change", "/auth/logout"
    };

    private final RateLimitInterceptor rateLimitInterceptor;
    private final BizUserMapper bizUserMapper;
    private final SysConfigReader sysConfigReader;
    private final AppSecurityProperties securityProperties;

    /**
     * 启动时绑定门户端 Sa-Token kit（不覆盖默认 StpUtil；注解经 type=portal 指向该逻辑）。
     */
    @PostConstruct
    void bindPortalKit() {
        CurrentUser.useKit(SaTokenKits.PORTAL);
    }

    /**
     * 限流优先于鉴权；已登录请求逐请求复检。
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(rateLimitInterceptor).addPathPatterns("/api/v1/**").order(0);
        registry
                .addInterceptor(
                        new SaInterceptor(
                                handle -> {
                                    // 未登录交由注解鉴权处理
                                    if (!SaTokenKits.PORTAL.isLogin()) {
                                        return;
                                    }
                                    String token = SaTokenKits.PORTAL.getTokenValue();
                                    long userId = SaTokenKits.PORTAL.getLoginIdAsLong();
                                    BizUser user = bizUserMapper.selectById(userId);
                                    if (user == null
                                            || user.getStatus() == null
                                            || user.getStatus() != 1
                                            || (user.getLockedUntil() != null
                                            && user.getLockedUntil().isAfter(LocalDateTime.now()))) {
                                        revoke(token);
                                        throw BizException.unauthorized("登录已失效，请重新登录");
                                    }
                                    checkAuthVersion(token, user);
                                    checkBinding(token);
                                    if (user.getMustChangePassword() != null
                                            && user.getMustChangePassword() == 1
                                            && !allowWhenMustChange()) {
                                        throw BizException.forbidden("请先修改密码");
                                    }
                                }))
                .addPathPatterns("/**")
                .excludePathPatterns(securityProperties.interceptorExcludePathArray())
                .order(1);
    }

    /**
     * 认证代际校验：会话快照与账号当前代际不一致则吊销（改密/停用/管理端变更后旧 token 立即失效）。
     */
    private void checkAuthVersion(String token, BizUser user) {
        long snapshot;
        try {
            SaSession ts = SaTokenKits.PORTAL.getTokenSession();
            Object v = ts.get("authVersion");
            snapshot = v == null ? 0L : Long.parseLong(String.valueOf(v));
        } catch (Exception ex) {
            return;
        }
        long current = user.getAuthVersion() == null ? 0L : user.getAuthVersion();
        if (snapshot != current) {
            revoke(token);
            throw BizException.unauthorized("登录已失效，请重新登录");
        }
    }

    /**
     * 会话 IP/UA 绑定校验：与登录态不一致则吊销当前 token。
     */
    private void checkBinding(String token) {
        SaSession ts;
        try {
            ts = SaTokenKits.PORTAL.getTokenSession();
        } catch (Exception ex) {
            return;
        }
        if (sysConfigReader.boolValue("auth.session_bind_ip", true)) {
            String loginIp = str(ts.get("ip"));
            String reqIp = CurrentUser.clientIp();
            if (!loginIp.isEmpty() && !reqIp.isEmpty() && !loginIp.equals(reqIp)) {
                revoke(token);
                throw BizException.unauthorized("会话环境变更，请重新登录");
            }
        }
        if (sysConfigReader.boolValue("auth.session_bind_ua", false)) {
            String loginUa = str(ts.get("userAgent"));
            String reqUa = CurrentUser.userAgent();
            if (!loginUa.isEmpty() && !reqUa.isEmpty() && !loginUa.equals(reqUa)) {
                revoke(token);
                throw BizException.unauthorized("会话环境变更，请重新登录");
            }
        }
    }

    /**
     * 强制改密放行：路径后缀匹配改密或登出。
     */
    private boolean allowWhenMustChange() {
        var request = CurrentUser.request();
        if (request == null) {
            return false;
        }
        String path = request.getRequestURI();
        for (String suffix : MUST_CHANGE_ALLOWED_SUFFIXES) {
            if (path != null && path.endsWith(suffix)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 吊销当前 token。
     */
    private void revoke(String token) {
        try {
            SaTokenKits.PORTAL.logoutByTokenValue(token);
        } catch (Exception ex) {
            log.debug("吊销会话失败（可能已过期）: {}", ex.getMessage());
        }
    }

    private static String str(Object value) {
        return value == null ? "" : StrUtil.blankToDefault(String.valueOf(value), "").trim();
    }
}
