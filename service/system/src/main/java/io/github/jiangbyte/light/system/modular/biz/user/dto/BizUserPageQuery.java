package io.github.jiangbyte.light.system.modular.biz.user.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 门户用户分页查询。
 */
@Data
public class BizUserPageQuery {
    private String page;
    private String page_size;
    private String username;
    private String status;
}
