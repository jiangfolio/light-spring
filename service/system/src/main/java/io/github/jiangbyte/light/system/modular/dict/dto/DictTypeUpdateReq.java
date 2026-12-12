package io.github.jiangbyte.light.system.modular.dict.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 字典类型更新入参（编码不可改）。
 */
@Data
public class DictTypeUpdateReq {
    @NotBlank(message = "id 不能为空")
    private String id;

    private String label;
    private String sort;
    private String status;
    private String remark;
}
