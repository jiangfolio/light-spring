package io.github.jiangbyte.light.system.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.session.SaSession;
import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.shared.config.AppSecurityProperties;
import io.github.jiangbyte.light.shared.core.CurrentUser;
import io.github.jiangbyte.light.shared.core.SaTokenKits;
import io.github.jiangbyte.light.shared.core.exception.BizException;
import io.github.jiangbyte.light.system.infrastructure.support.AdminSessionMetaStore;
import io.github.jiangbyte.light.system.infrastructure.support.AppConfigSupport;
import io.github.jiangbyte.light.system.infrastructure.support.SessionRegistry;
import io.github.jiangbyte.light.system.infrastructure.dao.user.po.SysUser;
import io.github.jiangbyte.light.system.infrastructure.dao.user.SysUserMapper;
import jakarta.annotation.PostConstruct;

import java.time.LocalDateTime;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import io.github.jiangbyte.light.system.domain.session.enums.SessionRealm;

/**
 * Sa-Token 登录校验：/api/v1/** 默认要求登录，公开端点走白名单； /api/v1/file/download 与 /api/v1/file/signed 支持签名
 * URL，放行后在服务内裁决。 注解鉴权（@SaCheckPermission 等）由 SaInterceptor 默认开启；登录后校验空闲超时、 账号状态/锁定、会话 IP/UA
 * 绑定与强制改密放行白名单。
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class SaTokenWebConfig implements WebMvcConfigurer {

    /**
     * 强制改密状态下仍放行的路径后缀。
     */
    private static final String[] MUST_CHANGE_ALLOWED_SUFFIXES = {
            "/auth/password/change", "/auth/logout"
    };

    private final AdminSessionMetaStore sessionMetaStore;
    private final SessionRegistry sessionRegistry;
    private final SysUserMapper userMapper;
    private final AppConfigSupport appConfig;
    private final AppSecurityProperties securityProperties;
    private final io.github.jiangbyte.light.system.trigger.interceptor.RateLimitInterceptor
            rateLimitInterceptor;

    /**
     * 启动时绑定管理端 Sa-Token kit（注解经 type=system 指向该逻辑，不依赖默认 StpUtil）。
     */
    @PostConstruct
    void bindSystemKit() {
        CurrentUser.useKit(SaTokenKits.SYSTEM);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 0. 限流优先于鉴权（登录/发码/找回/二次确认/改密/验证码/公钥）
        registry.addInterceptor(rateLimitInterceptor).addPathPatterns("/api/v1/**").order(0);
        // 1. /api/v1/** 全量要求登录，公开白名单放行；登录后逐请求复检
        registry
                .addInterceptor(
                        new SaInterceptor(
                                handle -> {
                                    SaTokenKits.SYSTEM.checkLogin();
                                    String token = SaTokenKits.SYSTEM.getTokenValue();
                                    // 1.1 空闲超时
                                    if (sessionMetaStore.isIdleExpiredAndTouch(token)) {
                                        revoke(token);
                                        throw BizException.unauthorized("登录已过期，请重新登录");
                                    }
                                    // 1.2 账号状态 / 锁定 / 强制改密逐请求复检
                                    long userId = SaTokenKits.SYSTEM.getLoginIdAsLong();
                                    SysUser user = userMapper.selectById(userId);
                                    if (user == null
                                            || user.getStatus() == null
                                            || user.getStatus() != 1
                                            || (user.getLockedUntil() != null
                                            && user.getLockedUntil().isAfter(LocalDateTime.now()))) {
                                        revoke(token);
                                        throw BizException.unauthorized("登录已失效，请重新登录");
                                    }
                                    // 1.2.1 认证代际校验：改密/停用后旧 token 失效（含跨服务）
                                    checkAuthVersion(token, user);
                                    // 1.3 会话 IP/UA 绑定（默认绑定 IP，不绑定 UA）
                                    checkBinding(token);
                                    // 1.4 强制改密：仅允许改密与登出
                                    if (user.getMustChangePassword() != null
                                            && user.getMustChangePassword() == 1
                                            && !allowWhenMustChange()) {
                                        throw BizException.forbidden("请先修改密码");
                                    }
                                }))
                .addPathPatterns("/api/v1/**")
                .excludePathPatterns(securityProperties.publicPathArray())
                .order(1);
    }

    /**
     * 认证代际校验：会话快照与账号当前代际不一致则吊销（改密/停用/跨服务变更后旧 token 立即失效）。
     */
    private void checkAuthVersion(String token, SysUser user) {
        long snapshot;
        try {
            SaSession ts = SaTokenKits.SYSTEM.getTokenSession();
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
            ts = SaTokenKits.SYSTEM.getTokenSession();
        } catch (Exception ex) {
            return;
        }
        if (appConfig.getBool("auth.session_bind_ip", true)) {
            String loginIp = str(ts.get("ip"));
            String reqIp = CurrentUser.clientIp();
            if (!loginIp.isEmpty() && !reqIp.isEmpty() && !loginIp.equals(reqIp)) {
                revoke(token);
                throw BizException.unauthorized("会话环境变更，请重新登录");
            }
        }
        if (appConfig.getBool("auth.session_bind_ua", false)) {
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
     * 吊销当前 token（登记簿 + 旁路元数据 + Sa-Token）。
     */
    private void revoke(String token) {
        sessionRegistry.removeByToken(SessionRealm.ADMIN.code(), token);
        sessionMetaStore.delete(token);
        try {
            SaTokenKits.SYSTEM.logoutByTokenValue(token);
        } catch (Exception ex) {
            log.debug("吊销会话失败（可能已过期）: {}", ex.getMessage());
        }
    }

    private static String str(Object value) {
        return value == null ? "" : StrUtil.blankToDefault(String.valueOf(value), "").trim();
    }
}
