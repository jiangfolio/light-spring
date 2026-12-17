package io.github.jiangbyte.light.system.modular.config.result;

import java.util.List;

import lombok.Data;

/**
 * 公开配置响应。
 */
@Data
public class ConfigPublicResult {
    private List<ConfigPublicItemResult> items;
}
