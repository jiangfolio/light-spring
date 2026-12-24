package io.github.jiangbyte.light.system.api.job;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.github.jiangbyte.light.shared.core.response.IdParam;
import io.github.jiangbyte.light.shared.core.response.Result;
import io.github.jiangbyte.light.system.api.job.param.JobCreateParam;
import io.github.jiangbyte.light.system.api.job.param.JobLogPageParam;
import io.github.jiangbyte.light.system.api.job.param.JobPageParam;
import io.github.jiangbyte.light.system.api.job.param.JobUpdateParam;
import io.github.jiangbyte.light.system.api.job.result.JobHandlerOptionResult;
import io.github.jiangbyte.light.system.api.job.result.JobLogResult;
import io.github.jiangbyte.light.system.api.job.result.JobResult;

import java.util.List;

/**
 * 定时任务管理 HTTP 契约。
 */
public interface IJobManageApi {

    Result<Page<JobResult>> page(JobPageParam query, Page<JobResult> page);

    Result<JobResult> detail(IdParam query);

    Result<List<JobHandlerOptionResult>> handlerOptions();

    Result<Void> create(JobCreateParam req);

    Result<Void> update(JobUpdateParam req);

    Result<Void> delete(IdParam req);

    Result<Void> start(IdParam req);

    Result<Void> stop(IdParam req);

    Result<Void> runNow(IdParam req);

    Result<Page<JobLogResult>> logPage(JobLogPageParam query, Page<JobLogResult> page);
}
