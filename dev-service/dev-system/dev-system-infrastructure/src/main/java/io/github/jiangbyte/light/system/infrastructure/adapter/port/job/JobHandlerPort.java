package io.github.jiangbyte.light.system.infrastructure.adapter.port.job;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.shared.core.exception.BizException;
import io.github.jiangbyte.light.shared.job.TimerTaskRunner;
import io.github.jiangbyte.light.system.domain.job.adapter.port.IJobHandlerPort;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

/**
 * 已注册任务执行器白名单：禁止按类名反射。
 */
@Component
public class JobHandlerPort implements IJobHandlerPort {

    private final Map<String, TimerTaskRunner> runners = new LinkedHashMap<>();

    public JobHandlerPort(List<TimerTaskRunner> beans) {
        if (beans == null) {
            return;
        }
        for (TimerTaskRunner bean : beans) {
            if (bean == null) {
                continue;
            }
            String code = StrUtil.trimToEmpty(bean.handlerCode());
            if (code.isEmpty()) {
                continue;
            }
            if (runners.containsKey(code)) {
                throw new IllegalStateException("重复的任务执行器：" + code);
            }
            runners.put(code, bean);
        }
    }

    @Override
    public List<String> codes() {
        return new ArrayList<>(runners.keySet());
    }

    @Override
    public boolean contains(String handlerCode) {
        return runners.containsKey(StrUtil.trimToEmpty(handlerCode));
    }

    @Override
    public void run(String handlerCode, String extJson) {
        TimerTaskRunner runner = runners.get(StrUtil.trimToEmpty(handlerCode));
        if (runner == null) {
            throw BizException.badRequest("未注册的任务执行器");
        }
        runner.run(extJson);
    }
}
