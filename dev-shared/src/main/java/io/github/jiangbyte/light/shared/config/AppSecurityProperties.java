package io.github.jiangbyte.light.shared.config;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 应用路径白名单：登录放行、拦截器排除、免操作审计，均由 yaml 的 app.security 配置。
 */
@Data
@ConfigurationProperties(prefix = "app.security")
public class AppSecurityProperties {

    /**
     * 登录校验白名单；OpenAPI 公开接口也按此判断是否挂 Authorization。
     */
    private List<String> publicPaths = new ArrayList<>();

    /**
     * Sa-Token 拦截器排除路径（portal 拦 /** 时使用，含文档与 actuator）。
     */
    private List<String> interceptorExcludePaths = new ArrayList<>();

    /**
     * 免操作审计路径。
     */
    private List<String> operLogSkipPaths = new ArrayList<>();

    /**
     * 登录白名单数组；空配置视为无额外公开路径。
     */
    public String[] publicPathArray() {
        return toArray(publicPaths);
    }

    /**
     * 拦截器排除路径数组；空配置视为不排除。
     */
    public String[] interceptorExcludePathArray() {
        return toArray(interceptorExcludePaths);
    }

    /**
     * 判断请求路径是否在登录白名单中。
     */
    public boolean isPublicPath(String path) {
        return contains(publicPaths, path);
    }

    /**
     * 判断请求路径是否跳过操作审计。
     */
    public boolean isOperLogSkipPath(String path) {
        return contains(operLogSkipPaths, path);
    }

    private static String[] toArray(List<String> paths) {
        // 1. 空配置按空白名单处理，不回退到代码常量
        if (paths == null || paths.isEmpty()) {
            return new String[0];
        }
        // 2. 去掉空白项后转数组，供拦截器 excludePathPatterns 使用
        return paths.stream().filter(p -> p != null && !p.isBlank()).toArray(String[]::new);
    }

    private static boolean contains(List<String> paths, String path) {
        // 1. 列表或路径为空则视为未命中
        if (paths == null || paths.isEmpty() || path == null || path.isBlank()) {
            return false;
        }
        // 2. 精确匹配配置中的路径
        return paths.contains(path);
    }
}
