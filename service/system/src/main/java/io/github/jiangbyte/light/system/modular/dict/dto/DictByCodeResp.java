package io.github.jiangbyte.light.system.modular.dict.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 按编码查询响应。
 */
@Data
public class DictByCodeResp {
    private List<DictByCodeItem> items;
}
