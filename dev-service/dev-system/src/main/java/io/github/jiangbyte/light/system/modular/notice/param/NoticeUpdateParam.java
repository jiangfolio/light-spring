package io.github.jiangbyte.light.system.modular.notice.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 公告更新入参（仅更新传入字段）。
 */
@Data
@Schema(description = "公告更新入参（仅更新传入字段）")
public class NoticeUpdateParam {
    @NotNull(message = "id 不能为空")
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;

    @Schema(description = "title")
    private String title;
    @Schema(description = "content")
    private String content;
    @Schema(description = "type；JSON 为数字字符串")
    private Integer type;

    /**
     * 0草稿 1已发布；发布时记录发布时间
     */
    @Schema(description = "0草稿 1已发布；发布时记录发布时间；JSON 为数字字符串")
    private Integer status;

    @Schema(description = "side")
    private String side;
    @Schema(description = "sort；JSON 为数字字符串")
    private Integer sort;
    @Schema(description = "remark")
    private String remark;
}
