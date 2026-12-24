package io.github.jiangbyte.light.system.modular.biz.user.result;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 门户用户行。
 */
@Data
@Schema(description = "门户用户行")
public class BizUserResult {
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;
    @Schema(description = "用户名")
    private String username;
    @Schema(description = "昵称")
    private String nickname;
    @Schema(description = "状态；JSON 为数字字符串")
    private Integer status;
    @Schema(description = "failCount；JSON 为数字字符串")
    private Integer failCount;
    @Schema(description = "lockedUntil")
    private LocalDateTime lockedUntil;
    @Schema(description = "创建人；JSON 为数字字符串")
    private Long createdBy;
    @Schema(description = "更新人；JSON 为数字字符串")
    private Long updatedBy;
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}
