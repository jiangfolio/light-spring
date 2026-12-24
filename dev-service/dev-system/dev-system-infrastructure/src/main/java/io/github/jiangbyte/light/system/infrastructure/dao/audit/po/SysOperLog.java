package io.github.jiangbyte.light.system.infrastructure.dao.audit.po;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import java.time.LocalDateTime;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

@Data
@TableName("sys_oper_log")
@Schema(description = "SysOperLog")
public class SysOperLog {
    @TableId(type = IdType.AUTO)
    @Schema(description = "主键；JSON 为数字字符串")
    private Long id;

    @Schema(description = "用户 ID；JSON 为数字字符串")
    private Long userId;
    @Schema(description = "用户名")
    private String username;
    @Schema(description = "module")
    private String module;
    @Schema(description = "action")
    private String action;
    @Schema(description = "method")
    private String method;
    @Schema(description = "path")
    private String path;
    @Schema(description = "reqBody")
    private String reqBody;
    @Schema(description = "ip")
    private String ip;
    @Schema(description = "latencyMs；JSON 为数字字符串")
    private Integer latencyMs;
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
