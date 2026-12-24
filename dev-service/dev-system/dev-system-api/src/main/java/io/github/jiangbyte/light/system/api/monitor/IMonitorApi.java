package io.github.jiangbyte.light.system.api.monitor;

import io.github.jiangbyte.light.shared.core.response.Result;
import io.github.jiangbyte.light.system.api.monitor.result.MonitorNetworkResult;
import io.github.jiangbyte.light.system.api.monitor.result.MonitorServerResult;

/**
 * 服务监控 HTTP 契约。
 */
public interface IMonitorApi {

    Result<MonitorServerResult> server();

    Result<MonitorNetworkResult> network();
}
