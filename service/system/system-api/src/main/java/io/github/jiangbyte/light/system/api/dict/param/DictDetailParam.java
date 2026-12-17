package io.github.jiangbyte.light.system.api.dict.param;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 字典详情查询。
 */
@Data
public class DictDetailParam {
    private Long id;
}
