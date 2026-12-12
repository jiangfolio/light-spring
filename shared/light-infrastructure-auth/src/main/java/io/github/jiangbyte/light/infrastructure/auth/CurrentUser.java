package io.github.jiangbyte.light.infrastructure.auth;

import cn.dev33.satoken.session.SaSession;
import cn.dev33.satoken.stp.StpLogic;
import jakarta.servlet.http.HttpServletRequest;

import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;

import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * 当前登录人与请求元信息：登录时把用户名等快照写入 token 会话，避免高频回查 DB。
 */
public final class CurrentUser {

    /**
     * 可信代理 CIDR 配置（逗号分隔，如 10.0.0.0/8,192.168.0.0/16）；未配置时兼容旧行为（信任 XFF）。
     */
    private static final String TRUSTED_PROXIES_PROP = "light.web.trusted-proxies";

    private static final String TRUSTED_PROXIES_ENV = "LIGHT_TRUSTED_PROXIES";

    /**
     * 当前端生效的 Sa-Token 逻辑（system/portal 各自独立 kit）；默认 system，各端启动覆盖。
     */
    private static volatile StpLogic kit = SaTokenKits.SYSTEM;

    private CurrentUser() {
    }

    /**
     * 绑定本端 Sa-Token kit（system/portal 启动时各调用一次）。
     */
    public static void useKit(StpLogic stpLogic) {
        if (stpLogic != null) {
            kit = stpLogic;
        }
    }

    private static StpLogic kit() {
        return kit;
    }

    /**
     * 当前登录用户 ID。
     */
    public static long userId() {
        return kit().getLoginIdAsLong();
    }

    /**
     * 当前登录用户名（登录时写入 token 会话）。
     */
    public static String username() {
        SaSession session = kit().getTokenSession();
        Object value = session.get("username");
        return value == null ? "" : String.valueOf(value);
    }

    /**
     * 当前登录用户昵称。
     */
    public static String nickname() {
        SaSession session = kit().getTokenSession();
        Object value = session.get("nickname");
        return value == null ? "" : String.valueOf(value);
    }

    /**
     * 当前请求；非 Web 上下文返回 null。
     */
    public static HttpServletRequest request() {
        ServletRequestAttributes attrs =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attrs == null ? null : attrs.getRequest();
    }

    /**
     * 客户端 IP：可信代理场景下从右向左解析转发链，否则兼容旧行为取首个 XFF。
     */
    public static String clientIp() {
        return clientIp(request());
    }

    /**
     * 从给定请求解析客户端 IP（拦截器等非 RequestContext 场景）。
     */
    public static String clientIp(HttpServletRequest request) {
        if (request == null) {
            return "";
        }
        String peer = request.getRemoteAddr() == null ? "" : request.getRemoteAddr().trim();
        List<Cidr> trusted = trustedCidrs();
        // 未配置可信代理：兼容旧行为，直接信任 XFF / X-Real-IP
        if (trusted.isEmpty()) {
            return legacyClientIp(request, peer);
        }
        // 直接对端不在可信 CIDR 内：不采纳任何转发头
        if (!isTrusted(peer, trusted)) {
            return peer;
        }
        String xff = request.getHeader("X-Forwarded-For");
        if (xff == null || xff.isBlank()) {
            String real = request.getHeader("X-Real-IP");
            return real != null && !real.isBlank() ? real.trim() : peer;
        }
        // 从右向左解析，逐跳仅在当前节点可信时采纳左侧地址
        String[] parts = xff.split(",");
        String client = peer;
        for (int i = parts.length - 1; i >= 0; i--) {
            String candidate = parts[i].trim();
            if (candidate.isEmpty()) {
                continue;
            }
            if (!isTrusted(client, trusted)) {
                break;
            }
            client = candidate;
        }
        return client;
    }

    /**
     * User-Agent。
     */
    public static String userAgent() {
        HttpServletRequest request = request();
        if (request == null) {
            return "";
        }
        String ua = request.getHeader("User-Agent");
        return ua == null ? "" : ua;
    }

    private static String legacyClientIp(HttpServletRequest request, String peer) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            int comma = forwarded.indexOf(',');
            return comma > 0 ? forwarded.substring(0, comma).trim() : forwarded.trim();
        }
        String real = request.getHeader("X-Real-IP");
        return real != null && !real.isBlank() ? real.trim() : peer;
    }

    /**
     * 可信代理 CIDR 列表（按配置串缓存）。
     */
    private static List<Cidr> trustedCidrs() {
        String raw = System.getProperty(TRUSTED_PROXIES_PROP);
        if (raw == null || raw.isBlank()) {
            raw = System.getenv(TRUSTED_PROXIES_ENV);
        }
        raw = raw == null ? "" : raw.trim();
        List<Cidr> cached = Cached.CIDRS;
        if (raw.equals(Cached.RAW) && cached != null) {
            return cached;
        }
        List<Cidr> list = new ArrayList<>();
        for (String part : raw.split(",")) {
            Cidr cidr = Cidr.parse(part.trim());
            if (cidr != null) {
                list.add(cidr);
            }
        }
        Cached.RAW = raw;
        Cached.CIDRS = list;
        return list;
    }

    private static boolean isTrusted(String ip, List<Cidr> list) {
        if (ip == null || ip.isBlank()) {
            return false;
        }
        try {
            byte[] bytes = InetAddress.getByName(ip).getAddress();
            for (Cidr cidr : list) {
                if (cidr.contains(bytes)) {
                    return true;
                }
            }
        } catch (Exception ignored) {
            // 非法地址视为不可信
        }
        return false;
    }

    /**
     * CIDR 前缀匹配（支持 IPv4/IPv6）。
     */
    private record Cidr(byte[] network, int prefixLen) {
        static Cidr parse(String raw) {
            if (raw == null || raw.isEmpty()) {
                return null;
            }
            try {
                String[] parts = raw.split("/");
                byte[] bytes = InetAddress.getByName(parts[0]).getAddress();
                int len = bytes.length * 8;
                if (parts.length > 1) {
                    len = Integer.parseInt(parts[1]);
                }
                if (len < 0 || len > bytes.length * 8) {
                    return null;
                }
                return new Cidr(bytes, len);
            } catch (Exception ex) {
                return null;
            }
        }

        boolean contains(byte[] ip) {
            if (ip == null || ip.length != network.length) {
                return false;
            }
            int full = prefixLen / 8;
            int rem = prefixLen % 8;
            for (int i = 0; i < full; i++) {
                if (ip[i] != network[i]) {
                    return false;
                }
            }
            if (rem > 0) {
                int mask = (0xFF << (8 - rem)) & 0xFF;
                return (ip[full] & mask) == (network[full] & mask);
            }
            return true;
        }
    }

    /**
     * 可信代理配置缓存。
     */
    private static final class Cached {
        static volatile String RAW = null;
        static volatile List<Cidr> CIDRS = null;
    }
}
