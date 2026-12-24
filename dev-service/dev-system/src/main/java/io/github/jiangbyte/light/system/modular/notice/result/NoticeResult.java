package io.github.jiangbyte.light.system.modular.notice.result;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 公告行。
 */
@Data
@Schema(description = "公告行")
public class NoticeResult {
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;
    @Schema(description = "title")
    private String title;
    @Schema(description = "content")
    private String content;
    @Schema(description = "type；JSON 为数字字符串")
    private Integer type;
    @Schema(description = "状态；JSON 为数字字符串")
    private Integer status;
    @Schema(description = "side")
    private String side;
    @Schema(description = "sort；JSON 为数字字符串")
    private Integer sort;
    @Schema(description = "publishAt")
    private LocalDateTime publishAt;
    @Schema(description = "remark")
    private String remark;
    @Schema(description = "创建人；JSON 为数字字符串")
    private Long createdBy;
    @Schema(description = "更新人；JSON 为数字字符串")
    private Long updatedBy;
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}
