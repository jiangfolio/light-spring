package io.github.jiangbyte.light.system.modular.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 用户分页查询。
 */
@Data
public class UserPageQuery {
    private String page;
    private String page_size;
    private String username;
    private String org_id;
    private String status;
}
