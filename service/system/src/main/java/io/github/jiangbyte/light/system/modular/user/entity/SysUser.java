package io.github.jiangbyte.light.system.modular.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("sys_user")
public class SysUser {
  @TableId(type = IdType.AUTO)
  private Long id;

  private Long orgId;
  private String username;
  private String passwordHash;
  private String nickname;
  private String avatar;
  private String email;
  private Integer status;
  private Integer failCount;
  private LocalDateTime lockedUntil;
  private LocalDateTime passwordChangedAt;
  private Integer mustChangePassword;
  private Long createdBy;
  private Long updatedBy;
  private LocalDateTime createdAt;
  private LocalDateTime updatedAt;
}
