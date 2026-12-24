package io.github.jiangbyte.light.system.cases.job.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.system.domain.job.model.entity.JobEntity;
import io.github.jiangbyte.light.system.domain.job.model.entity.JobLogEntity;

import java.util.List;

/**
 * 定时任务管理用例。
 */
public interface IJobManageCase {

    Page<JobEntity> page(Page<?> page, String code, String name, String jobStatus);

    JobEntity detail(Long id);

    List<String> handlerCodes();

    void create(String code, String name, String handlerCode, String cronExpression, String extJson);

    void update(Long id, String name, String handlerCode, String cronExpression, String extJson);

    void delete(Long id);

    void start(Long id);

    void stop(Long id);

    void runNow(Long id);

    void execute(Long jobId, String triggerType);

    Page<JobLogEntity> logPage(Page<?> page, Long jobId, String triggerType, String runStatus);

    List<JobEntity> listRunning();
}
