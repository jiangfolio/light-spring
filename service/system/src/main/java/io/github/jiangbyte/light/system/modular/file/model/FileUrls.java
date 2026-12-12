package io.github.jiangbyte.light.system.modular.file.model;

import cn.hutool.core.util.StrUtil;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 文件访问 URL 拼装工具（demoservice 文件域内复用）。
 */
public final class FileUrls {

    private FileUrls() {
    }

    /**
     * 拼接对象公开访问 URL。
     */
    public static String publicUrl(String publicBaseUrl, String objectKey) {
        // 公开访问统一走 /api/v1/file/public，key 作为 query 传输需 URL 编码
        String base = StrUtil.removeSuffix(StrUtil.blankToDefault(publicBaseUrl, ""), "/");
        return base
                + "/api/v1/file/public?key="
                + URLEncoder.encode(StrUtil.blankToDefault(objectKey, ""), StandardCharsets.UTF_8);
    }
}
