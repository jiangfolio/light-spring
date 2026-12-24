package io.github.jiangbyte.light.portal.infrastructure.dao.audit.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 登录审计日志（sys_login_log，与 system 服务共用，SM3 链式哈希）。
 */
@Data
@TableName("sys_login_log")
@Schema(description = "登录审计日志（sys_login_log，与 system 服务共用，SM3 链式哈希）")
public class SysLoginLog {

    @TableId(type = IdType.AUTO)
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;

    @Schema(description = "用户 ID；JSON 为数字字符串")
    private Long userId;
    @Schema(description = "用户名")
    private String username;
    @Schema(description = "ip")
    private String ip;
    @Schema(description = "userAgent")
    private String userAgent;
    @Schema(description = "result")
    private String result;
    @Schema(description = "提示信息")
    private String message;
    @Schema(description = "prevHash")
    private String prevHash;
    @Schema(description = "rowHash")
    private String rowHash;

    /**
     * 哈希算法版本：0/1=旧「|」拼接，2=长度前缀。
     */
    @Schema(description = "哈希算法版本：0/1=旧「|」拼接，2=长度前缀；JSON 为数字字符串")
    private Integer hashVersion;

    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    /** 逻辑删除标记：0未删除 1已删除。当前未启用逻辑删除，删除仍为物理删除。 */
    @Schema(description = "逻辑删除标记：0未删除 1已删除；JSON 为数字字符串")
    private Integer deleted;
}
