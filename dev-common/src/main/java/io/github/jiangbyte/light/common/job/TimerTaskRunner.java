package io.github.jiangbyte.light.common.job;

/**
 * 定时任务执行器：实现类须注册为 Spring Bean，管理端只能选择已注册的 handler_code。
 */
public interface TimerTaskRunner {

    /**
     * 稳定任务编码，与 sys_job.handler_code 对应。
     */
    String handlerCode();

    /**
     * 执行任务；extJson 为库中扩展参数，可为空。
     */
    void run(String extJson);
}
