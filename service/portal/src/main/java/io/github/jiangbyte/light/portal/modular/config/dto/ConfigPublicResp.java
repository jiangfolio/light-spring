package io.github.jiangbyte.light.portal.modular.config.dto;

import java.util.List;

import lombok.Data;

/**
 * 公开配置响应。
 */
@Data
public class ConfigPublicResp {

    /**
     * 配置条目列表
     */
    private List<ConfigPublicItem> items;
}
