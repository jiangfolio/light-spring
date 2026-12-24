package io.github.jiangbyte.light.system.trigger.job;

import io.github.jiangbyte.light.system.cases.job.service.IJobManageCase;
import io.github.jiangbyte.light.system.domain.job.adapter.port.IJobSchedulePort;
import io.github.jiangbyte.light.system.domain.job.enums.JobTriggerType;
import io.github.jiangbyte.light.system.domain.job.model.entity.JobEntity;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ScheduledFuture;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.stereotype.Component;

/**
 * 进程内调度器：启动加载 running 任务；真正执行仍走 Redis 锁。
 */
@Slf4j
@Component
public class JobScheduler implements IJobSchedulePort {

    private final IJobManageCase jobManageCase;
    private final ThreadPoolTaskScheduler taskScheduler;
    private final Map<Long, ScheduledFuture<?>> futures = new ConcurrentHashMap<>();

    public JobScheduler(
            @Lazy IJobManageCase jobManageCase, ThreadPoolTaskScheduler jobTaskScheduler) {
        this.jobManageCase = jobManageCase;
        this.taskScheduler = jobTaskScheduler;
    }

    /**
     * 应用就绪后加载 running 任务。
     */
    @EventListener(ApplicationReadyEvent.class)
    public void onReady() {
        // 1. 查出当前 running 任务并逐条注册 cron
        List<JobEntity> running = jobManageCase.listRunning();
        if (running == null) {
            return;
        }
        for (JobEntity job : running) {
            if (job != null && job.getId() != null) {
                schedule(job);
            }
        }
        log.info("定时任务调度已加载 running={} 条", running.size());
    }

    @Override
    public void schedule(JobEntity job) {
        if (job == null || job.getId() == null) {
            return;
        }
        cancel(job.getId());
        try {
            ScheduledFuture<?> future =
                    taskScheduler.schedule(
                            () -> jobManageCase.execute(job.getId(), JobTriggerType.CRON.code()),
                            new CronTrigger(job.getCronExpression()));
            if (future != null) {
                futures.put(job.getId(), future);
            }
        } catch (Exception ex) {
            log.error("注册定时任务失败 job_id={} reason={}", job.getId(), ex.getMessage(), ex);
        }
    }

    @Override
    public void cancel(long jobId) {
        ScheduledFuture<?> future = futures.remove(jobId);
        if (future != null) {
            future.cancel(false);
        }
    }
}
