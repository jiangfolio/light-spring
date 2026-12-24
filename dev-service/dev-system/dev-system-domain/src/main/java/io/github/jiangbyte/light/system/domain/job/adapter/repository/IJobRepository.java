package io.github.jiangbyte.light.system.domain.job.adapter.repository;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.system.domain.job.model.entity.JobEntity;
import io.github.jiangbyte.light.system.domain.job.model.entity.JobLogEntity;

import java.util.List;

/**
 * 定时任务仓储端口。
 */
public interface IJobRepository {

    Page<JobEntity> page(Page<?> page, String code, String name, String jobStatus);

    JobEntity findById(long id);

    long insert(JobEntity job);

    /**
     * 按当前状态条件更新任务内容。
     */
    int updateIfStatus(JobEntity job, String expectedStatus);

    /**
     * 条件更新运行状态。
     */
    int updateStatus(long id, String expected, String next, long operator);

    /**
     * 仅停止态可删。
     */
    int deleteIfStopped(long id);

    List<JobEntity> listRunning();

    long insertLog(JobLogEntity log);

    void finishLog(long logId, String runStatus, String errorMsg);

    Page<JobLogEntity> pageLog(Page<?> page, Long jobId, String triggerType, String runStatus);
}
