package io.github.jiangbyte.light.system.modular.notice.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 公告创建入参。
 */
@Data
@Schema(description = "公告创建入参")
public class NoticeCreateParam {
    @NotBlank(message = "标题不能为空")
    @Schema(description = "title")
    private String title;

    @NotBlank(message = "正文不能为空")
    @Schema(description = "content")
    private String content;

    /**
     * 1通知 2公告
     */
    @NotNull(message = "类型不能为空")
    @Schema(description = "1通知 2公告；JSON 为数字字符串")
    private Integer type;

    /**
     * admin|portal
     */
    @NotBlank(message = "端侧不能为空")
    @Schema(description = "admin|portal")
    private String side;

    @Schema(description = "sort；JSON 为数字字符串")
    private Integer sort;
    @Schema(description = "remark")
    private String remark;
}
