package io.github.jiangbyte.light.system.modular.biz.user.param;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 门户用户分页查询。
 */
@Data
public class BizUserPageParam {
    private Long page;
    private Long page_size;
    private String username;
    private Integer status;
}
