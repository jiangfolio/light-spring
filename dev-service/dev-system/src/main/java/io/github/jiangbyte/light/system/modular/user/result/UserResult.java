package io.github.jiangbyte.light.system.modular.user.result;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 用户行。
 */
@Data
@Schema(description = "用户行")
public class UserResult {
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;
    @Schema(description = "组织 ID；JSON 为数字字符串")
    private Long orgId;
    @Schema(description = "用户名")
    private String username;
    @Schema(description = "昵称")
    private String nickname;
    @Schema(description = "头像")
    private String avatar;
    @Schema(description = "状态；JSON 为数字字符串")
    private Integer status;
    @Schema(description = "failCount；JSON 为数字字符串")
    private Integer failCount;
    @Schema(description = "lockedUntil")
    private LocalDateTime lockedUntil;
    @Schema(description = "roleIds；JSON 为数字字符串")
    private List<Long> roleIds;
    @Schema(description = "创建人；JSON 为数字字符串")
    private Long createdBy;
    @Schema(description = "更新人；JSON 为数字字符串")
    private Long updatedBy;
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}
