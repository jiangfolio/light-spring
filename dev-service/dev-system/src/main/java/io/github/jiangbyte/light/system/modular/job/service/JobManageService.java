package io.github.jiangbyte.light.system.modular.job.service;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.common.cache.CacheKeys;
import io.github.jiangbyte.light.common.core.CurrentUser;
import io.github.jiangbyte.light.common.core.exception.BizException;
import io.github.jiangbyte.light.common.core.response.IdParam;
import io.github.jiangbyte.light.common.job.TimerTaskRunner;
import io.github.jiangbyte.light.system.modular.job.entity.SysJob;
import io.github.jiangbyte.light.system.modular.job.entity.SysJobLog;
import io.github.jiangbyte.light.system.modular.job.mapper.SysJobLogMapper;
import io.github.jiangbyte.light.system.modular.job.mapper.SysJobMapper;
import io.github.jiangbyte.light.system.modular.job.param.JobCreateParam;
import io.github.jiangbyte.light.system.modular.job.param.JobLogPageParam;
import io.github.jiangbyte.light.system.modular.job.param.JobPageParam;
import io.github.jiangbyte.light.system.modular.job.param.JobUpdateParam;
import io.github.jiangbyte.light.system.modular.job.enums.JobRunStatus;
import io.github.jiangbyte.light.system.modular.job.enums.JobStatus;
import io.github.jiangbyte.light.system.modular.job.enums.JobTriggerType;
import io.github.jiangbyte.light.system.modular.job.result.JobHandlerOptionResult;
import io.github.jiangbyte.light.system.modular.job.result.JobLogResult;
import io.github.jiangbyte.light.system.modular.job.result.JobResult;
import io.github.jiangbyte.light.system.modular.job.support.JobHandlerRegistry;
import io.github.jiangbyte.light.system.modular.job.support.JobScheduler;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.support.CronExpression;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 定时任务管理：白名单执行器、状态机与 Redis 执行锁。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class JobManageService {

    private static final Duration LOCK_TTL = Duration.ofMinutes(10);
    private static final int MAX_CODE = 64;
    private static final int MAX_NAME = 64;
    private static final int MAX_EXT = 2000;
    private static final int MAX_ERROR = 500;

    private final SysJobMapper jobMapper;
    private final SysJobLogMapper jobLogMapper;
    private final JobHandlerRegistry handlerRegistry;
    private final StringRedisTemplate redis;
    private final @Lazy JobScheduler jobScheduler;

    /**
     * 分页查询任务。
     */
    public Page<JobResult> page(Page<?> page, JobPageParam query) {
        // 1. 组装过滤条件
        JobPageParam q = query == null ? new JobPageParam() : query;
        LambdaQueryWrapper<SysJob> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StrUtil.isNotBlank(q.getCode()), SysJob::getCode, StrUtil.trim(q.getCode()))
                .like(StrUtil.isNotBlank(q.getName()), SysJob::getName, StrUtil.trim(q.getName()))
                .eq(StrUtil.isNotBlank(q.getJobStatus()), SysJob::getJobStatus, StrUtil.trim(q.getJobStatus()))
                .orderByDesc(SysJob::getId);
        // 2. 数据库分页
        Page<SysJob> result =
                jobMapper.selectPage(new Page<>(page.getCurrent(), page.getSize()), wrapper);
        Page<JobResult> target = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        target.setRecords(result.getRecords().stream().map(this::toJob).toList());
        return target;
    }

    /**
     * 任务详情。
     */
    public JobResult detail(IdParam query) {
        return toJob(requireJob(query == null ? null : query.getId()));
    }

    /**
     * 已注册执行器选项。
     */
    public List<JobHandlerOptionResult> handlerOptions() {
        List<JobHandlerOptionResult> items = new ArrayList<>();
        for (String code : handlerRegistry.codes()) {
            JobHandlerOptionResult item = new JobHandlerOptionResult();
            item.setHandlerCode(code);
            items.add(item);
        }
        return items;
    }

    /**
     * 创建任务：默认 stopped。
     */
    @Transactional(rollbackFor = Exception.class)
    public void create(JobCreateParam req) {
        // 1. 校验编码、名称、cron 与白名单执行器
        String code = requireText(req.getCode(), MAX_CODE, "任务编码");
        String name = requireText(req.getName(), MAX_NAME, "任务名称");
        String handler = requireText(req.getHandlerCode(), MAX_CODE, "执行器编码");
        String cron = requireCron(req.getCronExpression());
        handlerRegistry.require(handler);
        String ext = normalizeExt(req.getExtJson());
        // 2. 落库，编码唯一由约束兜底
        long operator = CurrentUser.userId();
        SysJob row = new SysJob();
        row.setCode(code);
        row.setName(name);
        row.setHandlerCode(handler);
        row.setCronExpression(cron);
        row.setJobStatus(JobStatus.STOPPED.code());
        row.setExtJson(ext);
        row.setCreatedBy(operator);
        row.setUpdatedBy(operator);
        try {
            jobMapper.insert(row);
        } catch (DuplicateKeyException ex) {
            throw BizException.badRequest("任务编码已存在");
        }
    }

    /**
     * 更新任务：运行中禁止改 cron / handler。
     */
    @Transactional(rollbackFor = Exception.class)
    public void update(JobUpdateParam req) {
        // 1. 加载任务并校验入参
        SysJob row = requireJob(req.getId());
        String name = requireText(req.getName(), MAX_NAME, "任务名称");
        String handler = requireText(req.getHandlerCode(), MAX_CODE, "执行器编码");
        String cron = requireCron(req.getCronExpression());
        handlerRegistry.require(handler);
        String ext = normalizeExt(req.getExtJson());
        // 2. 运行中不可改执行器与 cron
        if (JobStatus.RUNNING.code().equals(row.getJobStatus())
                && (!handler.equals(row.getHandlerCode()) || !cron.equals(row.getCronExpression()))) {
            throw BizException.badRequest("运行中不可修改执行器或 Cron");
        }
        // 3. 条件更新
        int n =
                jobMapper.update(
                        null,
                        new LambdaUpdateWrapper<SysJob>()
                                .eq(SysJob::getId, row.getId())
                                .eq(SysJob::getJobStatus, row.getJobStatus())
                                .set(SysJob::getName, name)
                                .set(SysJob::getHandlerCode, handler)
                                .set(SysJob::getCronExpression, cron)
                                .set(SysJob::getExtJson, ext)
                                .set(SysJob::getUpdatedBy, CurrentUser.userId()));
        if (n == 0) {
            throw BizException.badRequest("任务状态已变更，请刷新后重试");
        }
    }

    /**
     * 删除任务：仅允许 stopped。
     */
    @Transactional(rollbackFor = Exception.class)
    public void delete(IdParam req) {
        SysJob row = requireJob(req.getId());
        if (!JobStatus.STOPPED.code().equals(row.getJobStatus())) {
            throw BizException.badRequest("仅停止状态的任务可删除");
        }
        int n =
                jobMapper.delete(
                        new LambdaQueryWrapper<SysJob>()
                                .eq(SysJob::getId, row.getId())
                                .eq(SysJob::getJobStatus, JobStatus.STOPPED.code()));
        if (n == 0) {
            throw BizException.badRequest("任务状态已变更，请刷新后重试");
        }
        jobScheduler.cancel(row.getId());
    }

    /**
     * 启动任务：stopped → running，并注册调度。
     */
    @Transactional(rollbackFor = Exception.class)
    public void start(IdParam req) {
        SysJob row = requireJob(req.getId());
        handlerRegistry.require(row.getHandlerCode());
        requireCron(row.getCronExpression());
        int n =
                jobMapper.update(
                        null,
                        new LambdaUpdateWrapper<SysJob>()
                                .eq(SysJob::getId, row.getId())
                                .eq(SysJob::getJobStatus, JobStatus.STOPPED.code())
                                .set(SysJob::getJobStatus, JobStatus.RUNNING.code())
                                .set(SysJob::getUpdatedBy, CurrentUser.userId()));
        if (n == 0) {
            throw BizException.badRequest("任务不是停止状态");
        }
        row.setJobStatus(JobStatus.RUNNING.code());
        jobScheduler.schedule(row);
    }

    /**
     * 停止任务：running → stopped，并取消调度。
     */
    @Transactional(rollbackFor = Exception.class)
    public void stop(IdParam req) {
        SysJob row = requireJob(req.getId());
        int n =
                jobMapper.update(
                        null,
                        new LambdaUpdateWrapper<SysJob>()
                                .eq(SysJob::getId, row.getId())
                                .eq(SysJob::getJobStatus, JobStatus.RUNNING.code())
                                .set(SysJob::getJobStatus, JobStatus.STOPPED.code())
                                .set(SysJob::getUpdatedBy, CurrentUser.userId()));
        if (n == 0) {
            throw BizException.badRequest("任务不是运行状态");
        }
        jobScheduler.cancel(row.getId());
    }

    /**
     * 立即执行：同步跑并写日志。
     */
    public void runNow(IdParam req) {
        SysJob row = requireJob(req.getId());
        execute(row.getId(), JobTriggerType.MANUAL.code());
    }

    /**
     * 执行记录分页。
     */
    public Page<JobLogResult> logPage(Page<?> page, JobLogPageParam query) {
        JobLogPageParam q = query == null ? new JobLogPageParam() : query;
        LambdaQueryWrapper<SysJobLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(q.getJobId() != null, SysJobLog::getJobId, q.getJobId())
                .eq(StrUtil.isNotBlank(q.getTriggerType()), SysJobLog::getTriggerType, StrUtil.trim(q.getTriggerType()))
                .eq(StrUtil.isNotBlank(q.getRunStatus()), SysJobLog::getRunStatus, StrUtil.trim(q.getRunStatus()))
                .orderByDesc(SysJobLog::getId);
        Page<SysJobLog> result =
                jobLogMapper.selectPage(new Page<>(page.getCurrent(), page.getSize()), wrapper);
        Page<JobLogResult> target = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        target.setRecords(result.getRecords().stream().map(r -> BeanUtil.toBean(r, JobLogResult.class)).toList());
        return target;
    }

    /**
     * 带 Redis 锁执行任务并写日志。cron 抢锁失败则跳过。
     */
    public void execute(Long jobId, String triggerType) {
        // 1. 加载任务
        SysJob job = jobMapper.selectById(jobId);
        if (job == null) {
            if (JobTriggerType.MANUAL.code().equals(triggerType)) {
                throw BizException.badRequest("任务不存在");
            }
            return;
        }
        // 2. SET NX 抢执行锁
        String lockKey = CacheKeys.jobLock(job.getId());
        Boolean locked = redis.opsForValue().setIfAbsent(lockKey, "1", LOCK_TTL);
        if (locked == null || !locked) {
            if (JobTriggerType.MANUAL.code().equals(triggerType)) {
                throw BizException.badRequest("任务正在执行，请稍后重试");
            }
            return;
        }
        LocalDateTime start = LocalDateTime.now();
        SysJobLog logRow = new SysJobLog();
        logRow.setJobId(job.getId());
        logRow.setJobCode(StrUtil.blankToDefault(job.getCode(), ""));
        logRow.setTriggerType(triggerType);
        logRow.setStartAt(start);
        logRow.setRunStatus("");
        logRow.setErrorMsg("");
        jobLogMapper.insert(logRow);
        try {
            // 3. 白名单执行器跑任务
            TimerTaskRunner runner = handlerRegistry.require(job.getHandlerCode());
            runner.run(job.getExtJson());
            finishLog(logRow.getId(), JobRunStatus.SUCCESS.code(), "");
        } catch (Exception ex) {
            log.error("定时任务执行失败 job_id={} reason={}", job.getId(), ex.getMessage(), ex);
            finishLog(logRow.getId(), JobRunStatus.FAIL.code(), StrUtil.maxLength(StrUtil.blankToDefault(ex.getMessage(), "执行失败"), MAX_ERROR));
            if (JobTriggerType.MANUAL.code().equals(triggerType)) {
                throw BizException.system("任务执行失败");
            }
        } finally {
            redis.delete(lockKey);
        }
    }

    private void finishLog(Long logId, String status, String error) {
        if (logId == null) {
            return;
        }
        SysJobLog patch = new SysJobLog();
        patch.setId(logId);
        patch.setEndAt(LocalDateTime.now());
        patch.setRunStatus(status);
        patch.setErrorMsg(StrUtil.blankToDefault(error, ""));
        jobLogMapper.updateById(patch);
    }

    private SysJob requireJob(Long id) {
        if (id == null) {
            throw BizException.badRequest("主键不能为空");
        }
        SysJob row = jobMapper.selectById(id);
        if (row == null) {
            throw BizException.badRequest("任务不存在");
        }
        return row;
    }

    private JobResult toJob(SysJob row) {
        return BeanUtil.toBean(row, JobResult.class);
    }

    private static String requireText(String raw, int max, String label) {
        String v = StrUtil.trimToEmpty(raw);
        if (v.isEmpty()) {
            throw BizException.badRequest(label + "不能为空");
        }
        if (v.length() > max) {
            throw BizException.badRequest(label + "过长");
        }
        return v;
    }

    private static String requireCron(String raw) {
        String cron = StrUtil.trimToEmpty(raw);
        if (cron.isEmpty() || !CronExpression.isValidExpression(cron)) {
            throw BizException.badRequest("Cron 表达式不合法");
        }
        return cron;
    }

    private static String normalizeExt(String raw) {
        String ext = StrUtil.trimToEmpty(raw);
        if (ext.length() > MAX_EXT) {
            throw BizException.badRequest("扩展参数过长");
        }
        return ext;
    }
}
