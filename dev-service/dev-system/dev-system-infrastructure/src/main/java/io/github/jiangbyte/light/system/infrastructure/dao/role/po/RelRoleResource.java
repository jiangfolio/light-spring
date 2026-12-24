package io.github.jiangbyte.light.system.infrastructure.dao.role.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@TableName("rel_role_resources")
@Schema(description = "RelRoleResource")
public class RelRoleResource {
    @TableId(type = IdType.AUTO)
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;

    @Schema(description = "角色 ID；JSON 为数字字符串")
    private Long roleId;
    @Schema(description = "resourceId；JSON 为数字字符串")
    private Long resourceId;
    @Schema(description = "resourceType")
    private String resourceType;
    @Schema(description = "创建人；JSON 为数字字符串")
    private Long createdBy;
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
}
