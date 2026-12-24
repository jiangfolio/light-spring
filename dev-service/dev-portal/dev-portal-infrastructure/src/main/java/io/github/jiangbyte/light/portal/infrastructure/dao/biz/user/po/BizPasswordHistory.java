package io.github.jiangbyte.light.portal.infrastructure.dao.biz.user.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 表 biz_password_history：门户用户密码历史（用于禁止复用近期密码）。
 */
@Data
@TableName("biz_password_history")
@Schema(description = "表 biz_password_history：门户用户密码历史（用于禁止复用近期密码）")
public class BizPasswordHistory {

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;

    @Schema(description = "用户 ID；JSON 为数字字符串")
    private Long userId;
    @Schema(description = "密码哈希", hidden = true)
    private String passwordHash;
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    /** 逻辑删除标记：0未删除 1已删除。当前未启用逻辑删除，删除仍为物理删除。 */
    @Schema(description = "逻辑删除标记：0未删除 1已删除；JSON 为数字字符串")
    private Integer deleted;
}
