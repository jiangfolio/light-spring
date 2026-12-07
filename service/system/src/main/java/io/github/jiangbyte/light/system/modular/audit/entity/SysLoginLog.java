package io.github.jiangbyte.light.system.modular.audit.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("sys_login_log")
public class SysLoginLog {
  @TableId(type = IdType.AUTO)
  private Long id;

  private Long userId;
  private String username;
  private String ip;
  private String userAgent;
  private String result;
  private String message;
  private String prevHash;
  private String rowHash;
  private LocalDateTime createdAt;
}
