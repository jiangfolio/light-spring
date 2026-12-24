package io.github.jiangbyte.light.system.modular.job.support;

import io.github.jiangbyte.light.system.modular.job.entity.SysJob;
import io.github.jiangbyte.light.system.modular.job.enums.JobStatus;
import io.github.jiangbyte.light.system.modular.job.enums.JobTriggerType;
import io.github.jiangbyte.light.system.modular.job.mapper.SysJobMapper;
import io.github.jiangbyte.light.system.modular.job.service.JobManageService;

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

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

/**
 * 进程内调度器：启动加载 running 任务；真正执行仍走 Redis 锁。
 */
@Slf4j
@Component
public class JobScheduler {

    private final SysJobMapper jobMapper;
    private final JobManageService jobManageService;
    private final ThreadPoolTaskScheduler taskScheduler;
    private final Map<Long, ScheduledFuture<?>> futures = new ConcurrentHashMap<>();

    public JobScheduler(
            SysJobMapper jobMapper,
            @Lazy JobManageService jobManageService,
            ThreadPoolTaskScheduler jobTaskScheduler) {
        this.jobMapper = jobMapper;
        this.jobManageService = jobManageService;
        this.taskScheduler = jobTaskScheduler;
    }

    /**
     * 应用就绪后加载 running 任务。
     */
    @EventListener(ApplicationReadyEvent.class)
    public void onReady() {
        // 1. 查出当前 running 任务并逐条注册 cron
        List<SysJob> running =
                jobMapper.selectList(
                        new LambdaQueryWrapper<SysJob>().eq(SysJob::getJobStatus, JobStatus.RUNNING.code()));
        if (running == null) {
            return;
        }
        for (SysJob job : running) {
            if (job != null && job.getId() != null) {
                schedule(job);
            }
        }
        log.info("定时任务调度已加载 running={} 条", running.size());
    }

    /**
     * 注册或重注册 cron。
     */
    public void schedule(SysJob job) {
        if (job == null || job.getId() == null) {
            return;
        }
        cancel(job.getId());
        try {
            ScheduledFuture<?> future =
                    taskScheduler.schedule(
                            () -> jobManageService.execute(job.getId(), JobTriggerType.CRON.code()),
                            new CronTrigger(job.getCronExpression()));
            if (future != null) {
                futures.put(job.getId(), future);
            }
        } catch (Exception ex) {
            log.error("注册定时任务失败 job_id={} reason={}", job.getId(), ex.getMessage(), ex);
        }
    }

    /**
     * 取消进程内调度。
     */
    public void cancel(Long jobId) {
        if (jobId == null) {
            return;
        }
        ScheduledFuture<?> future = futures.remove(jobId);
        if (future != null) {
            future.cancel(false);
        }
    }
}
