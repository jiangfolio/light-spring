package io.github.jiangbyte.light.system.infrastructure.dao.user.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@TableName("sys_user")
@Schema(description = "SysUser")
public class SysUser {
    @TableId(type = IdType.AUTO)
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;

    @Schema(description = "组织 ID；JSON 为数字字符串")
    private Long orgId;
    @Schema(description = "用户名")
    private String username;
    @Schema(description = "密码哈希", hidden = true)
    private String passwordHash;
    @Schema(description = "昵称")
    private String nickname;
    @Schema(description = "头像")
    private String avatar;
    @Schema(description = "邮箱")
    private String email;
    @Schema(description = "状态；JSON 为数字字符串")
    private Integer status;
    @Schema(description = "failCount；JSON 为数字字符串")
    private Integer failCount;
    @Schema(description = "lockedUntil")
    private LocalDateTime lockedUntil;
    @Schema(description = "passwordChangedAt")
    private LocalDateTime passwordChangedAt;
    @Schema(description = "mustChangePassword；JSON 为数字字符串")
    private Integer mustChangePassword;

    /**
     * 认证代际：改密/停用递增，中间件比对会话快照吊销旧 token。
     */
    @Schema(description = "认证代际：改密/停用递增，中间件比对会话快照吊销旧 token；JSON 为数字字符串")
    private Long authVersion;

    @Schema(description = "创建人；JSON 为数字字符串")
    private Long createdBy;
    @Schema(description = "更新人；JSON 为数字字符串")
    private Long updatedBy;
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;

    /** 逻辑删除标记：0未删除 1已删除。当前未启用逻辑删除，删除仍为物理删除。 */
    @Schema(description = "逻辑删除标记：0未删除 1已删除；JSON 为数字字符串")
    private Integer deleted;
}
