package io.github.jiangbyte.light.system.modular.monitor.result;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 服务器监控快照。数字由出站序列化为数字字符串。
 */
@Data
@Schema(description = "服务器监控快照")
public class MonitorServerResult {

    @Schema(description = "CPU 信息")
    private CpuInfo cpu = new CpuInfo();
    @Schema(description = "内存信息")
    private MemInfo mem = new MemInfo();
    @Schema(description = "JVM 信息")
    private JvmInfo jvm = new JvmInfo();
    @Schema(description = "操作系统信息")
    private OsInfo os = new OsInfo();
    @Schema(description = "磁盘列表")
    private List<DiskInfo> disks = new ArrayList<>();

    @Data
    @Schema(description = "CpuInfo")
    public static class CpuInfo {
        @Schema(description = "cpuNum；JSON 为数字字符串")
        private Integer cpuNum;
        @Schema(description = "used；JSON 为数字字符串")
        private Double used;
        @Schema(description = "sys；JSON 为数字字符串")
        private Double sys;
        @Schema(description = "free；JSON 为数字字符串")
        private Double free;
    }

    @Data
    @Schema(description = "MemInfo")
    public static class MemInfo {
        @Schema(description = "total；JSON 为数字字符串")
        private Long total;
        @Schema(description = "used；JSON 为数字字符串")
        private Long used;
        @Schema(description = "free；JSON 为数字字符串")
        private Long free;
        @Schema(description = "usage；JSON 为数字字符串")
        private Double usage;
    }

    @Data
    @Schema(description = "JvmInfo")
    public static class JvmInfo {
        @Schema(description = "total；JSON 为数字字符串")
        private Long total;
        @Schema(description = "used；JSON 为数字字符串")
        private Long used;
        @Schema(description = "free；JSON 为数字字符串")
        private Long free;
        @Schema(description = "usage；JSON 为数字字符串")
        private Double usage;
        @Schema(description = "name")
        private String name;
        @Schema(description = "version")
        private String version;
        @Schema(description = "startTime；JSON 为数字字符串")
        private Long startTime;
        @Schema(description = "runTime；JSON 为数字字符串")
        private Long runTime;
    }

    @Data
    @Schema(description = "OsInfo")
    public static class OsInfo {
        @Schema(description = "name")
        private String name;
        @Schema(description = "arch")
        private String arch;
        @Schema(description = "hostName")
        private String hostName;
    }

    @Data
    @Schema(description = "DiskInfo")
    public static class DiskInfo {
        @Schema(description = "mount")
        private String mount;
        @Schema(description = "type")
        private String type;
        @Schema(description = "total；JSON 为数字字符串")
        private Long total;
        @Schema(description = "used；JSON 为数字字符串")
        private Long used;
        @Schema(description = "free；JSON 为数字字符串")
        private Long free;
        @Schema(description = "usage；JSON 为数字字符串")
        private Double usage;
    }
}
