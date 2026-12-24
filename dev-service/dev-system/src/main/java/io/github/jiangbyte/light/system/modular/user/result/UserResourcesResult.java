package io.github.jiangbyte.light.system.modular.user.result;

import io.github.jiangbyte.light.system.modular.resource.result.ResourceNodeResult;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 用户资源树响应。
 */
@Data
@Schema(description = "用户资源树响应")
public class UserResourcesResult {
    @Schema(description = "resources")
    private List<ResourceNodeResult> resources;
    @Schema(description = "perms")
    private List<String> perms;
}
