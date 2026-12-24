package io.github.jiangbyte.light.system.domain.session.model.entity;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 会话管理中的用户只读视图（无持久化注解）：用于目标用户存在性与组织归属判定。
 */
@Data
@Schema(description = "会话管理中的用户只读视图（无持久化注解）：用于目标用户存在性与组织归属判定")
public class SessionUserEntity {
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;
    @Schema(description = "组织 ID；JSON 为数字字符串")
    private Long orgId;
    @Schema(description = "用户名")
    private String username;
    @Schema(description = "昵称")
    private String nickname;
}
