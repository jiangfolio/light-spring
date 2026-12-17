package io.github.jiangbyte.light.portal.modular.config.result;

import java.util.List;

import lombok.Data;

/**
 * 公开配置响应。
 */
@Data
public class ConfigPublicResult {

    /**
     * 配置条目列表
     */
    private List<ConfigPublicItemResult> items;
}
