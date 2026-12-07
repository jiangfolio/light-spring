package io.github.jiangbyte.light.system.core.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.stp.StpUtil;
import io.github.jiangbyte.light.common.exception.BizException;
import io.github.jiangbyte.light.system.core.support.AdminSessionMetaStore;
import io.github.jiangbyte.light.system.core.support.ApiPaths;
import io.github.jiangbyte.light.system.core.support.SessionRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Sa-Token 登录校验：/api/v1/** 默认要求登录，公开端点走白名单； /api/v1/file/download 与 /api/v1/file/signed 支持签名
 * URL，放行后在服务内裁决。 注解鉴权（@SaCheckPermission 等）由 SaInterceptor 默认开启；登录后校验空闲超时。
 */
@Configuration
@RequiredArgsConstructor
public class SaTokenWebConfig implements WebMvcConfigurer {

  private final AdminSessionMetaStore sessionMetaStore;
  private final SessionRegistry sessionRegistry;

  @Override
  public void addInterceptors(InterceptorRegistry registry) {
    // 1. /api/v1/** 全量要求登录，公开白名单放行；登录后校验空闲超时
    registry
        .addInterceptor(
            new SaInterceptor(
                handle -> {
                  StpUtil.checkLogin();
                  String token = StpUtil.getTokenValue();
                  if (sessionMetaStore.isIdleExpiredAndTouch(token)) {
                    sessionRegistry.removeByToken(SessionRegistry.REALM_ADMIN, token);
                    try {
                      StpUtil.logoutByTokenValue(token);
                    } catch (Exception ignored) {
                      // 已过期
                    }
                    throw BizException.unauthorized("登录已过期，请重新登录");
                  }
                }))
        .addPathPatterns("/api/v1/**")
        .excludePathPatterns(ApiPaths.PUBLIC_PATHS.toArray(String[]::new));
  }
}
