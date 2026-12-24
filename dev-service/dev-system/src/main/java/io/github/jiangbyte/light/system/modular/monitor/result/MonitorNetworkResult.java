package io.github.jiangbyte.light.system.modular.monitor.result;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * 网卡监控快照。
 */
@Data
@Schema(description = "网卡监控快照")
public class MonitorNetworkResult {

    @Schema(description = "网卡列表")
    private List<NicInfo> nics = new ArrayList<>();

    @Data
    @Schema(description = "NicInfo")
    public static class NicInfo {
        @Schema(description = "name")
        private String name;
        @Schema(description = "displayName")
        private String displayName;
        @Schema(description = "mac")
        private String mac;
        @Schema(description = "IPv4 地址")
        private List<String> ipv4 = new ArrayList<>();
        @Schema(description = "bytesRecv；JSON 为数字字符串")
        private Long bytesRecv;
        @Schema(description = "bytesSent；JSON 为数字字符串")
        private Long bytesSent;
        @Schema(description = "packetsRecv；JSON 为数字字符串")
        private Long packetsRecv;
        @Schema(description = "packetsSent；JSON 为数字字符串")
        private Long packetsSent;
        @Schema(description = "speed；JSON 为数字字符串")
        private Long speed;
    }
}
