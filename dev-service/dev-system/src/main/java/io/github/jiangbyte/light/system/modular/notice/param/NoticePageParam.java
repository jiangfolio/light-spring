package io.github.jiangbyte.light.system.modular.notice.param;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 公告分页查询。
 */
@Data
@Schema(description = "公告分页查询")
public class NoticePageParam {
    @Schema(description = "side")
    private String side;
    @Schema(description = "title")
    private String title;
    @Schema(description = "type；JSON 为数字字符串")
    private Integer type;
    @Schema(description = "状态；JSON 为数字字符串")
    private Integer status;
}
