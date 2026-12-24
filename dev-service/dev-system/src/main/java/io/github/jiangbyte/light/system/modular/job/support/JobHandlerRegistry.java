package io.github.jiangbyte.light.system.modular.job.support;

import cn.hutool.core.util.StrUtil;
import io.github.jiangbyte.light.common.core.exception.BizException;
import io.github.jiangbyte.light.common.job.TimerTaskRunner;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

/**
 * 已注册任务执行器白名单：按 handler_code 查找，禁止按类名反射。
 */
@Component
public class JobHandlerRegistry {

    private final Map<String, TimerTaskRunner> runners = new LinkedHashMap<>();

    public JobHandlerRegistry(List<TimerTaskRunner> beans) {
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

    /**
     * 已注册编码列表。
     */
    public List<String> codes() {
        return new ArrayList<>(runners.keySet());
    }

    /**
     * 执行器必须在白名单内。
     */
    public TimerTaskRunner require(String handlerCode) {
        String code = StrUtil.trimToEmpty(handlerCode);
        TimerTaskRunner runner = runners.get(code);
        if (runner == null) {
            throw BizException.badRequest("未注册的任务执行器");
        }
        return runner;
    }

    public boolean contains(String handlerCode) {
        return runners.containsKey(StrUtil.trimToEmpty(handlerCode));
    }
}
