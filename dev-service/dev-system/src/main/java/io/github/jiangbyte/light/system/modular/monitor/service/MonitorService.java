package io.github.jiangbyte.light.system.modular.monitor.service;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.system.modular.monitor.result.MonitorNetworkResult;
import io.github.jiangbyte.light.system.modular.monitor.result.MonitorServerResult;

import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import oshi.SystemInfo;
import oshi.hardware.CentralProcessor;
import oshi.hardware.GlobalMemory;
import oshi.hardware.HardwareAbstractionLayer;
import oshi.hardware.NetworkIF;
import oshi.software.os.FileSystem;
import oshi.software.os.OSFileStore;
import oshi.software.os.OperatingSystem;

/**
 * 本机监控：OSHI 采集 CPU/内存/磁盘/网卡，JVM 走 MXBean。
 */
@Slf4j
@Service
public class MonitorService {

    /**
     * 服务器快照。
     */
    public MonitorServerResult server() {
        // 1. 采集硬件与操作系统
        SystemInfo si = new SystemInfo();
        HardwareAbstractionLayer hal = si.getHardware();
        OperatingSystem os = si.getOperatingSystem();
        MonitorServerResult result = new MonitorServerResult();
        result.setCpu(cpu(hal.getProcessor()));
        result.setMem(mem(hal.getMemory()));
        result.setJvm(jvm());
        result.setOs(osInfo(os));
        result.setDisks(disks(os.getFileSystem()));
        return result;
    }

    /**
     * 网卡快照。
     */
    public MonitorNetworkResult network() {
        SystemInfo si = new SystemInfo();
        List<NetworkIF> nics = si.getHardware().getNetworkIFs();
        MonitorNetworkResult result = new MonitorNetworkResult();
        if (nics == null) {
            return result;
        }
        for (NetworkIF nic : nics) {
            if (nic == null) {
                continue;
            }
            nic.updateAttributes();
            MonitorNetworkResult.NicInfo info = new MonitorNetworkResult.NicInfo();
            info.setName(StrUtil.blankToDefault(nic.getName(), ""));
            info.setDisplayName(StrUtil.blankToDefault(nic.getDisplayName(), ""));
            info.setMac(StrUtil.blankToDefault(nic.getMacaddr(), ""));
            List<String> ipv4 = new ArrayList<>();
            String[] addrs = nic.getIPv4addr();
            if (addrs != null) {
                for (String addr : addrs) {
                    if (StrUtil.isNotBlank(addr)) {
                        ipv4.add(addr);
                    }
                }
            }
            info.setIpv4(ipv4);
            info.setBytesRecv(nic.getBytesRecv());
            info.setBytesSent(nic.getBytesSent());
            info.setPacketsRecv(nic.getPacketsRecv());
            info.setPacketsSent(nic.getPacketsSent());
            info.setSpeed(nic.getSpeed());
            result.getNics().add(info);
        }
        return result;
    }

    private MonitorServerResult.CpuInfo cpu(CentralProcessor processor) {
        MonitorServerResult.CpuInfo info = new MonitorServerResult.CpuInfo();
        info.setCpuNum(processor.getLogicalProcessorCount());
        long[] prev = processor.getSystemCpuLoadTicks();
        double used = processor.getSystemCpuLoadBetweenTicks(prev);
        try {
            Thread.sleep(200);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
        used = processor.getSystemCpuLoadBetweenTicks(prev);
        if (used < 0) {
            used = 0;
        }
        info.setUsed(round2(used * 100));
        info.setSys(round2(used * 100));
        info.setFree(round2(Math.max(0, 100 - used * 100)));
        return info;
    }

    private MonitorServerResult.MemInfo mem(GlobalMemory memory) {
        MonitorServerResult.MemInfo info = new MonitorServerResult.MemInfo();
        long total = memory.getTotal();
        long available = memory.getAvailable();
        long used = Math.max(0, total - available);
        info.setTotal(total);
        info.setUsed(used);
        info.setFree(available);
        info.setUsage(total <= 0 ? 0D : round2(used * 100.0 / total));
        return info;
    }

    private MonitorServerResult.JvmInfo jvm() {
        Runtime rt = Runtime.getRuntime();
        RuntimeMXBean mx = ManagementFactory.getRuntimeMXBean();
        long total = rt.totalMemory();
        long free = rt.freeMemory();
        long used = Math.max(0, total - free);
        MonitorServerResult.JvmInfo info = new MonitorServerResult.JvmInfo();
        info.setTotal(total);
        info.setUsed(used);
        info.setFree(free);
        info.setUsage(total <= 0 ? 0D : round2(used * 100.0 / total));
        info.setName(mx.getVmName());
        info.setVersion(System.getProperty("java.version"));
        info.setStartTime(mx.getStartTime());
        info.setRunTime(mx.getUptime());
        return info;
    }

    private MonitorServerResult.OsInfo osInfo(OperatingSystem os) {
        MonitorServerResult.OsInfo info = new MonitorServerResult.OsInfo();
        info.setName(os.toString());
        info.setArch(System.getProperty("os.arch"));
        try {
            info.setHostName(InetAddress.getLocalHost().getHostName());
        } catch (Exception ex) {
            log.debug("读取主机名失败: {}", ex.getMessage());
            info.setHostName("");
        }
        return info;
    }

    private List<MonitorServerResult.DiskInfo> disks(FileSystem fs) {
        List<MonitorServerResult.DiskInfo> list = new ArrayList<>();
        List<OSFileStore> stores = fs.getFileStores();
        if (stores == null) {
            return list;
        }
        for (OSFileStore store : stores) {
            if (store == null) {
                continue;
            }
            long total = store.getTotalSpace();
            long free = store.getUsableSpace();
            long used = Math.max(0, total - free);
            MonitorServerResult.DiskInfo info = new MonitorServerResult.DiskInfo();
            info.setMount(StrUtil.blankToDefault(store.getMount(), ""));
            info.setType(StrUtil.blankToDefault(store.getType(), ""));
            info.setTotal(total);
            info.setUsed(used);
            info.setFree(free);
            info.setUsage(total <= 0 ? 0D : round2(used * 100.0 / total));
            list.add(info);
        }
        return list;
    }

    private static double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }
}
