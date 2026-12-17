package io.github.jiangbyte.light.system.modular.user.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 用户分页查询。
 */
@Data
public class UserPageParam {
    private Long page;
    private Long page_size;
    private String username;
    private Long org_id;
    private Integer status;
}
