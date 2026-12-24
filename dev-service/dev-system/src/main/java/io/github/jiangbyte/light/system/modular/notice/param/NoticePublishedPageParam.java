package io.github.jiangbyte.light.system.modular.notice.param;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 已发布公告分页查询（固定 status=1）。
 */
@Data
@Schema(description = "已发布公告分页查询（固定 status=1）")
public class NoticePublishedPageParam {
    @Schema(description = "side")
    private String side;
    @Schema(description = "title")
    private String title;
    @Schema(description = "type；JSON 为数字字符串")
    private Integer type;
}
