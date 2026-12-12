package io.github.jiangbyte.light.system.infrastructure.dao.role.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

import lombok.Data;

@Data
@TableName("rel_role_resources")
public class RelRoleResource {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long roleId;
    private Long resourceId;
    private String resourceType;
    private Long createdBy;
    private LocalDateTime createdAt;
}
