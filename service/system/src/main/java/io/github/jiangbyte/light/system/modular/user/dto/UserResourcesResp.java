package io.github.jiangbyte.light.system.modular.user.dto;

import io.github.jiangbyte.light.system.modular.resource.dto.ResourceNode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.time.LocalDateTime;
import java.util.List;

import lombok.Data;

/**
 * 用户资源树响应。
 */
@Data
public class UserResourcesResp {
    private List<ResourceNode> resources;
    private List<String> perms;
}
