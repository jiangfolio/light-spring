package io.github.jiangbyte.light.system.modular.user.result;

import io.github.jiangbyte.light.system.modular.resource.result.ResourceNodeResult;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 用户资源树响应。
 */
@Data
public class UserResourcesResult {
    private List<ResourceNodeResult> resources;
    private List<String> perms;
}
