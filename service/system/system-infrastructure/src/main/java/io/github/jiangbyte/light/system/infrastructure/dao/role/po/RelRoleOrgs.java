package io.github.jiangbyte.light.system.infrastructure.dao.role.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

import lombok.Data;

/**
 * 角色指定部门关联表 rel_role_orgs（数据范围=4 时使用）。
 */
@Data
@TableName("rel_role_orgs")
public class RelRoleOrgs {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long roleId;
    private Long orgId;
    private Long createdBy;
    private LocalDateTime createdAt;
}
