package io.github.jiangbyte.light.system.modular.file.controller;

import io.github.jiangbyte.light.common.audit.AuditLog;

import io.github.jiangbyte.light.common.response.ApiResponse;
import io.github.jiangbyte.light.system.modular.file.result.FileHeadResult;
import io.github.jiangbyte.light.system.modular.file.service.FileHeadService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 文件元信息接口。
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@AuditLog(module = "文件")
public class FileHeadController {

    private final FileHeadService fileHeadService;

    /**
     * GET /api/v1/file/head：查询文件元信息。
     */
    @AuditLog(
            module = "文件",
            name = "head",
            query = true,
            category = AuditLog.Category.OPERATION,
            summary = "文件：head",
            failSummary = "文件：head失败：#{#safeError}")
    @GetMapping("/file/head")
    public ApiResponse<FileHeadResult> head(@RequestParam(name = "key") String key) {
        return ApiResponse.ok(fileHeadService.head(key));
    }
}
