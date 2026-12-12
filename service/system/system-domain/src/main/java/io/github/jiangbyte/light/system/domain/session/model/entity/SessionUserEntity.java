package io.github.jiangbyte.light.system.domain.session.model.entity;

import lombok.Data;

/**
 * 会话管理中的用户只读视图（无持久化注解）：用于目标用户存在性与组织归属判定。
 */
@Data
public class SessionUserEntity {
    private Long id;
    private Long orgId;
    private String username;
    private String nickname;
}
