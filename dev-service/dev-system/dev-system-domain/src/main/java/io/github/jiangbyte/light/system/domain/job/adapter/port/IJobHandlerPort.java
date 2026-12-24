package io.github.jiangbyte.light.system.domain.job.adapter.port;

import java.util.List;

/**
 * 已注册任务执行器白名单。
 */
public interface IJobHandlerPort {

    List<String> codes();

    boolean contains(String handlerCode);

    /**
     * 执行指定执行器；不在白名单则拒绝。
     */
    void run(String handlerCode, String extJson);
}
