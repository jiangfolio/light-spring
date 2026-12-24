package io.github.jiangbyte.light.system.infrastructure.adapter.repository.job;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.system.domain.job.adapter.repository.IJobRepository;
import io.github.jiangbyte.light.system.domain.job.enums.JobStatus;
import io.github.jiangbyte.light.system.domain.job.model.entity.JobEntity;
import io.github.jiangbyte.light.system.domain.job.model.entity.JobLogEntity;
import io.github.jiangbyte.light.system.infrastructure.dao.job.SysJobLogMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.job.SysJobMapper;
import io.github.jiangbyte.light.system.infrastructure.dao.job.po.SysJob;
import io.github.jiangbyte.light.system.infrastructure.dao.job.po.SysJobLog;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

/**
 * 定时任务仓储实现。
 */
@Repository
@RequiredArgsConstructor
public class JobRepository implements IJobRepository {

    private final SysJobMapper jobMapper;
    private final SysJobLogMapper jobLogMapper;

    @Override
    public Page<JobEntity> page(Page<?> page, String code, String name, String jobStatus) {
        LambdaQueryWrapper<SysJob> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(code), SysJob::getCode, StrUtil.trim(code))
                .like(StrUtil.isNotBlank(name), SysJob::getName, StrUtil.trim(name))
                .eq(StrUtil.isNotBlank(jobStatus), SysJob::getJobStatus, StrUtil.trim(jobStatus))
                .orderByDesc(SysJob::getId);
        Page<SysJob> result = jobMapper.selectPage(new Page<>(page.getCurrent(), page.getSize()), wrapper);
        Page<JobEntity> target = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        target.setRecords(result.getRecords().stream().map(r -> BeanUtil.toBean(r, JobEntity.class)).toList());
        return target;
    }

    @Override
    public JobEntity findById(long id) {
        SysJob po = jobMapper.selectById(id);
        return po == null ? null : BeanUtil.toBean(po, JobEntity.class);
    }

    @Override
    public long insert(JobEntity job) {
        SysJob po = BeanUtil.toBean(job, SysJob.class);
        jobMapper.insert(po);
        return po.getId();
    }

    @Override
    public int updateIfStatus(JobEntity job, String expectedStatus) {
        return jobMapper.update(
                null,
                new LambdaUpdateWrapper<SysJob>()
                        .eq(SysJob::getId, job.getId())
                        .eq(SysJob::getJobStatus, expectedStatus)
                        .set(SysJob::getName, job.getName())
                        .set(SysJob::getHandlerCode, job.getHandlerCode())
                        .set(SysJob::getCronExpression, job.getCronExpression())
                        .set(SysJob::getExtJson, job.getExtJson())
                        .set(SysJob::getUpdatedBy, job.getUpdatedBy()));
    }

    @Override
    public int updateStatus(long id, String expected, String next, long operator) {
        return jobMapper.update(
                null,
                new LambdaUpdateWrapper<SysJob>()
                        .eq(SysJob::getId, id)
                        .eq(SysJob::getJobStatus, expected)
                        .set(SysJob::getJobStatus, next)
                        .set(SysJob::getUpdatedBy, operator));
    }

    @Override
    public int deleteIfStopped(long id) {
        return jobMapper.delete(
                new LambdaQueryWrapper<SysJob>()
                        .eq(SysJob::getId, id)
                        .eq(SysJob::getJobStatus, JobStatus.STOPPED.code()));
    }

    @Override
    public List<JobEntity> listRunning() {
        List<SysJob> rows =
                jobMapper.selectList(new LambdaQueryWrapper<SysJob>().eq(SysJob::getJobStatus, JobStatus.RUNNING.code()));
        if (rows == null) {
            return new ArrayList<>();
        }
        return rows.stream().map(r -> BeanUtil.toBean(r, JobEntity.class)).toList();
    }

    @Override
    public long insertLog(JobLogEntity log) {
        SysJobLog po = BeanUtil.toBean(log, SysJobLog.class);
        jobLogMapper.insert(po);
        return po.getId();
    }

    @Override
    public void finishLog(long logId, String runStatus, String errorMsg) {
        SysJobLog patch = new SysJobLog();
        patch.setId(logId);
        patch.setEndAt(LocalDateTime.now());
        patch.setRunStatus(runStatus);
        patch.setErrorMsg(StrUtil.blankToDefault(errorMsg, ""));
        jobLogMapper.updateById(patch);
    }

    @Override
    public Page<JobLogEntity> pageLog(Page<?> page, Long jobId, String triggerType, String runStatus) {
        LambdaQueryWrapper<SysJobLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(jobId != null, SysJobLog::getJobId, jobId)
                .eq(StrUtil.isNotBlank(triggerType), SysJobLog::getTriggerType, StrUtil.trim(triggerType))
                .eq(StrUtil.isNotBlank(runStatus), SysJobLog::getRunStatus, StrUtil.trim(runStatus))
                .orderByDesc(SysJobLog::getId);
        Page<SysJobLog> result =
                jobLogMapper.selectPage(new Page<>(page.getCurrent(), page.getSize()), wrapper);
        Page<JobLogEntity> target = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        target.setRecords(result.getRecords().stream().map(r -> BeanUtil.toBean(r, JobLogEntity.class)).toList());
        return target;
    }
}
