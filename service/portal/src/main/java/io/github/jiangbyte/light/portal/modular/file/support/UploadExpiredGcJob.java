package io.github.jiangbyte.light.portal.modular.file.support;

import io.github.jiangbyte.light.portal.modular.file.service.FileUploadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 上传会话过期 GC 定时任务（对齐 gozero Manager.StartExpiredGC，默认 15 分钟）。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UploadExpiredGcJob {

    private final FileUploadService fileUploadService;

    /**
     * 固定延迟触发：上一轮结束后再等 interval；启动后先延迟一轮避免抢启动。
     */
    @Scheduled(
            initialDelayString = "${light.storage.upload-gc-interval-ms:900000}",
            fixedDelayString = "${light.storage.upload-gc-interval-ms:900000}")
    public void run() {
        // 1. 委托业务层：DB CAS 中止过期会话 + 磁盘孤儿清理
        try {
            fileUploadService.gcExpired();
        } catch (Exception ex) {
            log.error("上传会话过期 GC 异常: {}", ex.getMessage(), ex);
        }
    }
}
