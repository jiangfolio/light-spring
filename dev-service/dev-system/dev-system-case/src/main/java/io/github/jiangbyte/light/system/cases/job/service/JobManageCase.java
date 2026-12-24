package io.github.jiangbyte.light.system.cases.job.service;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.shared.cache.CacheKeys;
import io.github.jiangbyte.light.shared.core.exception.BizException;
import io.github.jiangbyte.light.system.domain.job.adapter.port.IJobHandlerPort;
import io.github.jiangbyte.light.system.domain.job.adapter.port.IJobSchedulePort;
import io.github.jiangbyte.light.system.domain.job.adapter.repository.IJobRepository;
import io.github.jiangbyte.light.system.domain.job.enums.JobRunStatus;
import io.github.jiangbyte.light.system.domain.job.enums.JobStatus;
import io.github.jiangbyte.light.system.domain.job.enums.JobTriggerType;
import io.github.jiangbyte.light.system.domain.job.model.entity.JobEntity;
import io.github.jiangbyte.light.system.domain.job.model.entity.JobLogEntity;
import io.github.jiangbyte.light.system.domain.shared.adapter.port.ICurrentUserPort;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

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
public class JobManageCase implements IJobManageCase {

    private static final Duration LOCK_TTL = Duration.ofMinutes(10);
    private static final int MAX_CODE = 64;
    private static final int MAX_NAME = 64;
    private static final int MAX_EXT = 2000;
    private static final int MAX_ERROR = 500;

    private final IJobRepository jobRepository;
    private final IJobHandlerPort handlerPort;
    private final IJobSchedulePort schedulePort;
    private final StringRedisTemplate redis;
    private final ICurrentUserPort currentUser;

    public JobManageCase(
            IJobRepository jobRepository,
            IJobHandlerPort handlerPort,
            @Lazy IJobSchedulePort schedulePort,
            StringRedisTemplate redis,
            ICurrentUserPort currentUser) {
        this.jobRepository = jobRepository;
        this.handlerPort = handlerPort;
        this.schedulePort = schedulePort;
        this.redis = redis;
        this.currentUser = currentUser;
    }

    @Override
    public Page<JobEntity> page(Page<?> page, String code, String name, String jobStatus) {
        return jobRepository.page(page, code, name, jobStatus);
    }

    @Override
    public JobEntity detail(Long id) {
        return requireJob(id);
    }

    @Override
    public List<String> handlerCodes() {
        return handlerPort.codes();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(String code, String name, String handlerCode, String cronExpression, String extJson) {
        // 1. 校验编码、名称、cron 与白名单执行器
        String c = requireText(code, MAX_CODE, "任务编码");
        String n = requireText(name, MAX_NAME, "任务名称");
        String handler = requireText(handlerCode, MAX_CODE, "执行器编码");
        String cron = requireCron(cronExpression);
        requireHandler(handler);
        String ext = normalizeExt(extJson);
        // 2. 落库，默认 stopped；编码唯一由约束兜底
        long operator = currentUser.userId();
        JobEntity row = new JobEntity();
        row.setCode(c);
        row.setName(n);
        row.setHandlerCode(handler);
        row.setCronExpression(cron);
        row.setJobStatus(JobStatus.STOPPED.code());
        row.setExtJson(ext);
        row.setCreatedBy(operator);
        row.setUpdatedBy(operator);
        try {
            jobRepository.insert(row);
        } catch (DuplicateKeyException ex) {
            throw BizException.badRequest("任务编码已存在");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, String name, String handlerCode, String cronExpression, String extJson) {
        // 1. 加载任务并校验入参
        JobEntity row = requireJob(id);
        String n = requireText(name, MAX_NAME, "任务名称");
        String handler = requireText(handlerCode, MAX_CODE, "执行器编码");
        String cron = requireCron(cronExpression);
        requireHandler(handler);
        String ext = normalizeExt(extJson);
        // 2. 运行中不可改执行器与 cron
        if (JobStatus.RUNNING.code().equals(row.getJobStatus())
                && (!handler.equals(row.getHandlerCode()) || !cron.equals(row.getCronExpression()))) {
            throw BizException.badRequest("运行中不可修改执行器或 Cron");
        }
        // 3. 条件更新
        row.setName(n);
        row.setHandlerCode(handler);
        row.setCronExpression(cron);
        row.setExtJson(ext);
        row.setUpdatedBy(currentUser.userId());
        int updated = jobRepository.updateIfStatus(row, row.getJobStatus());
        if (updated == 0) {
            throw BizException.badRequest("任务状态已变更，请刷新后重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        JobEntity row = requireJob(id);
        if (!JobStatus.STOPPED.code().equals(row.getJobStatus())) {
            throw BizException.badRequest("仅停止状态的任务可删除");
        }
        int n = jobRepository.deleteIfStopped(row.getId());
        if (n == 0) {
            throw BizException.badRequest("任务状态已变更，请刷新后重试");
        }
        schedulePort.cancel(row.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void start(Long id) {
        JobEntity row = requireJob(id);
        requireHandler(row.getHandlerCode());
        requireCron(row.getCronExpression());
        int n = jobRepository.updateStatus(row.getId(), JobStatus.STOPPED.code(), JobStatus.RUNNING.code(), currentUser.userId());
        if (n == 0) {
            throw BizException.badRequest("任务不是停止状态");
        }
        row.setJobStatus(JobStatus.RUNNING.code());
        schedulePort.schedule(row);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void stop(Long id) {
        JobEntity row = requireJob(id);
        int n = jobRepository.updateStatus(row.getId(), JobStatus.RUNNING.code(), JobStatus.STOPPED.code(), currentUser.userId());
        if (n == 0) {
            throw BizException.badRequest("任务不是运行状态");
        }
        schedulePort.cancel(row.getId());
    }

    @Override
    public void runNow(Long id) {
        requireJob(id);
        execute(id, JobTriggerType.MANUAL.code());
    }

    @Override
    public Page<JobLogEntity> logPage(Page<?> page, Long jobId, String triggerType, String runStatus) {
        return jobRepository.pageLog(page, jobId, triggerType, runStatus);
    }

    @Override
    public List<JobEntity> listRunning() {
        return jobRepository.listRunning();
    }

    /**
     * 带 Redis 锁执行任务并写日志。cron 抢锁失败则跳过。
     */
    @Override
    public void execute(Long jobId, String triggerType) {
        // 1. 加载任务
        JobEntity job = jobId == null ? null : jobRepository.findById(jobId);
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
        JobLogEntity logRow = new JobLogEntity();
        logRow.setJobId(job.getId());
        logRow.setJobCode(StrUtil.blankToDefault(job.getCode(), ""));
        logRow.setTriggerType(triggerType);
        logRow.setStartAt(LocalDateTime.now());
        logRow.setRunStatus("");
        logRow.setErrorMsg("");
        long logId = jobRepository.insertLog(logRow);
        try {
            // 3. 白名单执行器跑任务
            handlerPort.run(job.getHandlerCode(), job.getExtJson());
            jobRepository.finishLog(logId, JobRunStatus.SUCCESS.code(), "");
        } catch (Exception ex) {
            log.error("定时任务执行失败 job_id={} reason={}", job.getId(), ex.getMessage(), ex);
            String msg = StrUtil.blankToDefault(ex.getMessage(), "执行失败");
            if (msg.length() > MAX_ERROR) {
                msg = msg.substring(0, MAX_ERROR);
            }
            jobRepository.finishLog(logId, JobRunStatus.FAIL.code(), msg);
            if (JobTriggerType.MANUAL.code().equals(triggerType)) {
                throw BizException.system("任务执行失败");
            }
        } finally {
            redis.delete(lockKey);
        }
    }

    private JobEntity requireJob(Long id) {
        if (id == null) {
            throw BizException.badRequest("主键不能为空");
        }
        JobEntity row = jobRepository.findById(id);
        if (row == null) {
            throw BizException.badRequest("任务不存在");
        }
        return row;
    }

    private void requireHandler(String handlerCode) {
        if (!handlerPort.contains(handlerCode)) {
            throw BizException.badRequest("未注册的任务执行器");
        }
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
