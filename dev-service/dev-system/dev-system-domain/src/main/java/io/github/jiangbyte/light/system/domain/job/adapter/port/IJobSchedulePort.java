package io.github.jiangbyte.light.system.domain.job.adapter.port;

import io.github.jiangbyte.light.system.domain.job.model.entity.JobEntity;

/**
 * 进程内 cron 调度端口。
 */
public interface IJobSchedulePort {

    void schedule(JobEntity job);

    void cancel(long jobId);
}
