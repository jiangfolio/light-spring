package io.github.jiangbyte.light.system.modular.config.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 公开配置响应。
 */
@Data
public class ConfigPublicResp {
    private List<ConfigPublicItem> items;
}
