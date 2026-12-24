package io.github.jiangbyte.light.system.modular.file.support;

import io.github.jiangbyte.light.common.job.TimerTaskRunner;
import io.github.jiangbyte.light.system.modular.file.service.FileUploadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 上传会话过期 GC：实现白名单执行器，由任务表调度。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UploadExpiredGcJob implements TimerTaskRunner {

    /**
     * 与 sys_job.handler_code 种子一致。
     */
    public static final String HANDLER_CODE = "upload_expired_gc";

    private final FileUploadService fileUploadService;

    @Override
    public String handlerCode() {
        return HANDLER_CODE;
    }

    /**
     * 委托业务层：DB CAS 中止过期会话 + 磁盘孤儿清理。
     */
    @Override
    public void run(String extJson) {
        // 1. 执行过期会话 GC；失败向上抛给调度写日志
        fileUploadService.gcExpired();
    }
}
