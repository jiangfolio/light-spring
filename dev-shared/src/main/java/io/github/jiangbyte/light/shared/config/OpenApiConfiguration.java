package io.github.jiangbyte.light.shared.config;

import cn.dev33.satoken.annotation.SaIgnore;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.core.jackson.ModelResolver;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import jakarta.annotation.PostConstruct;
import org.springdoc.core.customizers.GlobalOpenApiCustomizer;
import org.springdoc.core.customizers.GlobalOperationCustomizer;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.web.method.HandlerMethod;
import tools.jackson.databind.ObjectMapper;

/**
 * OpenAPI 文档：声明 Authorization 请求头，并按白名单决定调试是否带 token。
 */
@Configuration
@ConditionalOnClass(OpenAPI.class)
public class OpenApiConfiguration {

    /**
     * Sa-Token 读取的请求头名，与 sa-token.token-name 保持一致。
     */
    public static final String AUTHORIZATION_SCHEME = "Authorization";

    private final AppSecurityProperties securityProperties;
    private final ObjectMapper objectMapper;

    public OpenApiConfiguration(
            AppSecurityProperties securityProperties, ObjectMapper objectMapper) {
        this.securityProperties = securityProperties;
        this.objectMapper = objectMapper;
    }

    /**
     * 文档字段名跟随 Spring Jackson（含 yaml 的 property-naming-strategy）。
     */
    @PostConstruct
    void syncJacksonNaming() {
        // 1. 用业务 ObjectMapper 替换默认 ModelResolver，避免文档仍按 Java 驼峰出字段
        replaceModelResolver(ModelConverters.getInstance(true), true);
        replaceModelResolver(ModelConverters.getInstance(false), false);
    }

    /**
     * 替换指定 OpenAPI 版本转换器链里的默认 ModelResolver。
     */
    private void replaceModelResolver(ModelConverters converters, boolean openapi31) {
        ModelResolver resolver = new ModelResolver(objectMapper);
        if (openapi31) {
            resolver.openapi31(true);
        }
        converters.getConverters().stream()
                .filter(ModelResolver.class::isInstance)
                .toList()
                .forEach(converters::removeConverter);
        converters.addConverter(resolver);
    }

    /**
     * 文档基本信息与 Header API Key 方案（token-prefix 为空，不用 Bearer）。
     */
    @Bean
    public OpenAPI lightOpenApi() {
        return new OpenAPI()
                .info(new Info().title("light-spring API").version("1.0.0"))
                .components(
                        new Components()
                                .addSecuritySchemes(
                                        AUTHORIZATION_SCHEME,
                                        new SecurityScheme()
                                                .type(SecurityScheme.Type.APIKEY)
                                                .in(SecurityScheme.In.HEADER)
                                                .name(AUTHORIZATION_SCHEME)
                                                .description("登录后返回的 token，直接填入 Authorization 头")));
    }

    /**
     * 需登录接口挂上 Authorization；@SaIgnore 视为公开，不挂鉴权。
     */
    @Bean
    public GlobalOperationCustomizer authorizationOperationCustomizer() {
        return (operation, handlerMethod) -> {
            // 1. 方法或类声明免登录时，调试不带 token
            if (isSaIgnore(handlerMethod)) {
                operation.setSecurity(null);
                return operation;
            }
            // 2. 其余接口声明使用 Authorization，Knife4j 调试才会带上头
            operation.addSecurityItem(new SecurityRequirement().addList(AUTHORIZATION_SCHEME));
            return operation;
        };
    }

    /**
     * 按 yaml 公开路径去掉鉴权；system 白名单接口通常没有 @SaIgnore。
     */
    @Bean
    public GlobalOpenApiCustomizer authorizationOpenApiCustomizer() {
        return openApi -> {
            if (openApi.getPaths() == null) {
                return;
            }
            openApi.getPaths()
                    .forEach(
                            (path, pathItem) ->
                                    pathItem.readOperations()
                                            .forEach(
                                                    operation -> {
                                                        if (securityProperties.isPublicPath(path)) {
                                                            operation.setSecurity(null);
                                                        }
                                                    }));
        };
    }

    /**
     * 方法或类上有 @SaIgnore 视为公开接口。
     */
    private boolean isSaIgnore(HandlerMethod handlerMethod) {
        if (handlerMethod == null) {
            return false;
        }
        return AnnotatedElementUtils.hasAnnotation(handlerMethod.getMethod(), SaIgnore.class)
                || AnnotatedElementUtils.hasAnnotation(handlerMethod.getBeanType(), SaIgnore.class);
    }
}
