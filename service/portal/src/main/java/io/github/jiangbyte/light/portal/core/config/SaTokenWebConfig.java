package io.github.jiangbyte.light.portal.core.config;

import cn.dev33.satoken.interceptor.SaInterceptor;
import cn.dev33.satoken.stp.StpLogic;
import cn.dev33.satoken.stp.StpUtil;
import io.github.jiangbyte.light.common.auth.LoginTypes;
import io.github.jiangbyte.light.portal.core.support.RateLimitInterceptor;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Sa-Token 门面配置： 1. 将默认登录类型切换为 portal（LoginTypes.PORTAL），会话键与 system 端天然隔离； 2. 注册 SaInterceptor
 * 激活 @SaCheckLogin / @SaIgnore 注解鉴权（默认仅注解模式，不拦截公开路径）； 3. 注册公开接口 IP 周期限流。
 */
@Configuration
@RequiredArgsConstructor
public class SaTokenWebConfig implements WebMvcConfigurer {

  private final RateLimitInterceptor rateLimitInterceptor;

  /** 启动时把 StpUtil 门面指向 portal 登录类型。 该调用会同步注册进 SaManager：注解鉴权（type 为空）也统一走 portal 逻辑。 */
  @PostConstruct
  void usePortalLoginType() {
    StpUtil.setStpLogic(new StpLogic(LoginTypes.PORTAL));
  }

  /** 限流优先于鉴权；注解鉴权只处理 @SaCheckLogin / @SaIgnore。 */
  @Override
  public void addInterceptors(InterceptorRegistry registry) {
    registry.addInterceptor(rateLimitInterceptor).addPathPatterns("/api/v1/**").order(0);
    registry.addInterceptor(new SaInterceptor()).addPathPatterns("/**").order(1);
  }
}
